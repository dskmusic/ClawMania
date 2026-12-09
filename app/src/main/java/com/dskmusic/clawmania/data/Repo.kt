package com.dskmusic.clawmania.data

import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.room.withTransaction
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.MachineDef
import com.dskmusic.clawmania.content.Prize
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate
import kotlin.math.min
import kotlin.math.sqrt
import kotlin.random.Random

/** Numeros de la economia, todos en un sitio para poder ajustarlos. */
object Econ {
    val winCoins = intArrayOf(10, 25, 60, 150, 400)
    val sellValue = intArrayOf(5, 15, 40, 120, 300)
    val xpWin = intArrayOf(10, 25, 60, 150, 300)
    const val SHINY_CHANCE = 0.06f
    const val FUSE_COST = 5
    val powerCost = mapOf("time" to 40, "super" to 80, "magnet" to 60, "shake" to 50)
    val clawCost = mapOf(2 to 150, 3 to 0, 4 to 600)
    const val MAX_UP = 5

    fun levelFor(xp: Long): Int = sqrt(xp / 60.0).toInt() + 1
    fun xpFor(level: Int): Long = 60L * (level - 1) * (level - 1)
    fun upgradeCost(clawType: Int, level: Int): Int = (80 + 70 * level) * (if (clawType == 4) 2 else 1)
    fun levelReward(level: Int): Int = 50 * level
}

class Reward(val coins: Int, val xp: Int, val isNew: Boolean, val shiny: Boolean, val levelUps: Int, val newLevel: Int)

class DailyResult(val coins: Int, val streak: Int, val power: String?)

class Mission(val period: Char, val idx: Int, val type: String, val target: Int, val reward: Int, val progress: Int, val claimed: Boolean) {
    val done get() = progress >= target
}

class AchTier(val metric: String, val tier: Int, val target: Int, val reward: Int, val value: Long, val claimed: Boolean) {
    val id get() = "$metric:$tier"
    val done get() = value >= target
}

object Ach {
    val tiers: Map<String, List<Int>> = linkedMapOf(
        "wins" to listOf(1, 10, 50, 200, 1000),
        "plays" to listOf(10, 50, 200, 1000),
        "rareplus" to listOf(1, 10, 50),
        "epicplus" to listOf(1, 5, 20),
        "legend" to listOf(1, 3, 10),
        "secret" to listOf(1, 3, 6),
        "shiny" to listOf(1, 5, 20),
        "unique" to listOf(10, 60, 200, 400),
        "colcomplete" to listOf(1, 5, 10, 20),
        "level" to listOf(5, 10, 20, 30),
        "streak" to listOf(3, 7, 14, 30),
        "fused" to listOf(1, 5, 15),
        "sold" to listOf(10, 50, 200),
        "earned" to listOf(500, 5000, 50000),
        "machines" to listOf(2, 5, 8, 12),
        "power" to listOf(1, 10, 50),
    )
    fun reward(tier: Int) = 40 * (tier + 1) * (tier + 1)
}

val AppJson = Json { ignoreUnknownKeys = true; encodeDefaults = true; isLenient = true }

fun CustomMachine.toDef(): MachineDef? = runCatching { AppJson.decodeFromString<MachineDef>(json).copy(id = id, custom = true) }.getOrNull()

fun CustomPrize.toPrize() = Prize(
    id = id, collection = "custom", rarity = 0, shape = shape,
    colors = listOf(Color(color), Color(color).copy(alpha = 1f), Color.White),
    feats = emptySet(), size = size, weight = weight, px = "",
    nameEs = name, nameEn = name, descEs = message, descEn = message,
    custom = true, photo = photo, frame = frame, message = message,
)

class Repo(val db: AppDb, val settings: Settings, private val ctx: Context) {
    val photosDir: File get() = File(ctx.filesDir, "photos").also { it.mkdirs() }

    // ---------------------------------------------------------------- Estadisticas
    suspend fun stat(k: String): Long = db.stats().get(k) ?: 0L
    suspend fun setStat(k: String, v: Long) = db.stats().put(Stat(k, v))
    suspend fun addStat(k: String, d: Long): Long = db.withTransaction { val v = stat(k) + d; setStat(k, v); v }
    fun observeStat(k: String): Flow<Long> = db.stats().observe(k).map { it ?: 0L }
    fun observeStats(): Flow<Map<String, Long>> = db.stats().observeAll().map { l -> l.associate { it.key to it.value } }

    val coins: Flow<Long> get() = observeStat("coins")
    val xp: Flow<Long> get() = observeStat("xp")

    /** Primer arranque: algunos potenciadores de regalo. */
    suspend fun ensureInit() {
        if (stat("init") == 0L) {
            db.withTransaction {
                setStat("init", 1)
                setStat("coins", 100)
                setStat("claw_have_3", 1)
                setStat("claw_have_2", 0)
                Econ.powerCost.keys.forEach { setStat("pu_$it", 2) }
            }
        }
    }

    suspend fun spend(n: Int): Boolean = db.withTransaction {
        if (stat("cheat_inf") != 0L) return@withTransaction true   // modo trampa: dinero infinito
        val c = stat("coins")
        if (c < n) false else { setStat("coins", c - n); true }
    }

    suspend fun addCoins(n: Int, earned: Boolean = true) {
        db.withTransaction {
            addStat("coins", n.toLong())
            if (earned && n > 0) { addStat("earned", n.toLong()); bump("coins", n) }
        }
    }

    /** Suma XP; devuelve cuantos niveles sube (y da monedas por cada uno). */
    private suspend fun addXp(n: Int): Pair<Int, Int> {
        val before = stat("xp")
        val after = before + n
        setStat("xp", after)
        val l0 = Econ.levelFor(before)
        val l1 = Econ.levelFor(after)
        for (l in l0 + 1..l1) addStat("coins", Econ.levelReward(l).toLong())
        return (l1 - l0) to l1
    }

    // ---------------------------------------------------------------- Misiones
    private fun epochDay() = LocalDate.now().toEpochDay()
    private fun weekKey() = (epochDay() + 3) / 7

    private suspend fun bump(type: String, n: Int = 1) {
        addStat("d:${epochDay()}:$type", n.toLong())
        addStat("w:${weekKey()}:$type", n.toLong())
    }

    suspend fun recordPlay(machine: MachineDef, usedPower: Boolean = false) {
        if (machine.custom) return
        db.withTransaction {
            addStat("plays", 1)
            bump("play")
            if (usedPower) { addStat("power", 1); bump("power") }
        }
    }

    suspend fun recordPower() {
        db.withTransaction { addStat("power", 1); bump("power") }
    }

    /** Un premio ganado. Las maquinas propias no dan monedas, XP ni logros. */
    suspend fun awardPrize(prize: Prize, machine: MachineDef, mode: String, shiny: Boolean): Reward = db.withTransaction {
        val now = System.currentTimeMillis()
        var isNew = false
        if (!machine.custom || prize.custom) {
            val o = db.owned().get(prize.id)
            isNew = o == null
            db.owned().put(OwnedPrize(prize.id, (o?.count ?: 0) + 1, (o?.shiny ?: 0) + (if (shiny) 1 else 0), o?.firstAt ?: now, now, o?.favorite ?: false))
        }
        var coins = 0
        var xp = 0
        var ups = 0
        var lvl = 0
        if (!machine.custom) {
            val r = prize.rarity.coerceIn(0, 4)
            coins = if (mode == "zen") 0 else (Econ.winCoins[r] * machine.coinMul * (if (shiny) 3 else 1)).toInt()
            xp = (Econ.xpWin[r] * (if (shiny) 2 else 1)) / (if (mode == "zen") 2 else 1)
            if (coins > 0) { addStat("coins", coins.toLong()); addStat("earned", coins.toLong()); bump("coins", coins) }
            val (u, l) = addXp(xp)
            ups = u; lvl = l
            addStat("wins", 1); bump("win")
            addStat("wins_r$r", 1)
            if (r >= 1) bump("rare")
            if (r >= 2) bump("epic")
            if (shiny) { addStat("shiny", 1); bump("shiny") }
        }
        db.history().add(HistoryEntry(ts = now, machineId = machine.id, mode = mode, prizeId = prize.id, shiny = shiny, coins = coins, custom = machine.custom))
        Reward(coins, xp, isNew, shiny, ups, lvl)
    }

    suspend fun recordFail(machine: MachineDef, mode: String) {
        db.history().add(HistoryEntry(ts = System.currentTimeMillis(), machineId = machine.id, mode = mode, prizeId = null, shiny = false, coins = 0, custom = machine.custom))
    }

    suspend fun loadMissions(): List<Mission> {
        val out = ArrayList<Mission>()
        val ed = epochDay()
        val rd = Random(ed * 31 + 7)
        val dailyPool = listOf("win" to (3..6), "play" to (8..15), "rare" to (1..2), "power" to (1..2), "coins" to (150..400), "shiny" to (1..1))
        val picks = dailyPool.shuffled(rd).take(3)
        picks.forEachIndexed { i, (type, range) ->
            val target = if (type == "coins") (rd.nextInt(range.first, range.last + 1) / 50) * 50 else rd.nextInt(range.first, range.last + 1)
            val reward = when (type) { "win" -> 12 * target; "play" -> 5 * target; "rare" -> 40 * target; "power" -> 30 * target; "coins" -> target / 2; else -> 150 }
            out += Mission('d', i, type, target, reward, stat("d:$ed:$type").toInt(), stat("mc:d:$ed:$i") != 0L)
        }
        val wk = weekKey()
        val weekly = listOf(Triple("win", 25, 400), Triple("play", 60, 300), Triple("epic", 3, 500), Triple("coins", 1500, 600), Triple("rare", 10, 450), Triple("power", 8, 250))
        weekly.shuffled(Random(wk * 17 + 3)).take(3).forEachIndexed { i, (type, target, reward) ->
            out += Mission('w', i, type, target, reward, stat("w:$wk:$type").toInt(), stat("mc:w:$wk:$i") != 0L)
        }
        return out
    }

    suspend fun claimMission(m: Mission): Boolean = db.withTransaction {
        val key = if (m.period == 'd') "mc:d:${epochDay()}:${m.idx}" else "mc:w:${weekKey()}:${m.idx}"
        if (!m.done || stat(key) != 0L) false else { setStat(key, 1); addStat("coins", m.reward.toLong()); addStat("earned", m.reward.toLong()); true }
    }

    // ---------------------------------------------------------------- Logros
    suspend fun metric(metric: String): Long {
        val owned = db.owned().all()
        return when (metric) {
            "wins" -> stat("wins")
            "plays" -> stat("plays")
            "rareplus" -> (1..4).sumOf { stat("wins_r$it") }
            "epicplus" -> (2..4).sumOf { stat("wins_r$it") }
            "legend" -> (3..4).sumOf { stat("wins_r$it") }
            "secret" -> stat("wins_r4")
            "shiny" -> stat("shiny")
            "unique" -> owned.count { !it.prizeId.startsWith("c:") }.toLong()
            "colcomplete" -> {
                val have = owned.map { it.prizeId }.toSet()
                Content.collections.count { c -> Content.prizesOf(c.id).let { l -> l.isNotEmpty() && l.all { it.id in have } } }.toLong()
            }
            "level" -> Econ.levelFor(stat("xp")).toLong()
            "streak" -> stat("streakMax")
            "fused" -> stat("fused")
            "sold" -> stat("sold")
            "earned" -> stat("earned")
            "machines" -> (1L + Content.machines.count { it.cost > 0 && stat("mu:${it.id}") != 0L })
            "power" -> stat("power")
            else -> 0L
        }
    }

    suspend fun loadAchievements(): List<AchTier> {
        val out = ArrayList<AchTier>()
        for ((m, ts) in Ach.tiers) {
            val v = metric(m)
            ts.forEachIndexed { i, t -> out += AchTier(m, i, t, Ach.reward(i), v, stat("achc:$m:$i") != 0L) }
        }
        return out
    }

    suspend fun claimAchievement(a: AchTier): Boolean = db.withTransaction {
        val key = "achc:${a.id}"
        if (!a.done || stat(key) != 0L) false else { setStat(key, 1); addStat("coins", a.reward.toLong()); addStat("earned", a.reward.toLong()); true }
    }

    /** Logros listos para cobrar (para el aviso de la pantalla de inicio). */
    suspend fun claimableCount(): Int = loadAchievements().count { it.done && !it.claimed } + loadMissions().count { it.done && !it.claimed }

    // ---------------------------------------------------------------- Bonus diario y racha
    suspend fun dailyAvailable(): Boolean = stat("dailyClaimed") != epochDay()

    suspend fun claimDaily(): DailyResult? = db.withTransaction {
        val today = epochDay()
        val last = stat("dailyClaimed")
        if (last == today) return@withTransaction null
        val streak = if (last == today - 1) stat("streak") + 1 else 1L
        setStat("streak", streak)
        if (streak > stat("streakMax")) setStat("streakMax", streak)
        setStat("dailyClaimed", today)
        val coins = 40 + 10 * min(streak, 14L).toInt()
        addStat("coins", coins.toLong()); addStat("earned", coins.toLong())
        var power: String? = null
        if (streak % 7L == 0L) {
            power = Econ.powerCost.keys.random()
            addStat("pu_$power", 1)
        }
        DailyResult(coins, streak.toInt(), power)
    }

    // ---------------------------------------------------------------- Colección: vender y fusionar
    suspend fun sellDuplicates(prizeId: String, qty: Int): Int = db.withTransaction {
        val p = Content.prize(prizeId) ?: return@withTransaction 0
        val o = db.owned().get(prizeId) ?: return@withTransaction 0
        val n = qty.coerceIn(0, o.count - 1)
        if (n <= 0) return@withTransaction 0
        val gain = Econ.sellValue[p.rarity.coerceIn(0, 4)] * n
        db.owned().put(o.copy(count = o.count - n, shiny = min(o.shiny, o.count - n)))
        addStat("coins", gain.toLong()); addStat("sold", n.toLong())
        gain
    }

    /** Repetidos disponibles de una rareza (copias por encima de la primera). */
    suspend fun duplicatesOf(rarity: Int): Int = db.owned().all().sumOf { o ->
        val p = Content.prize(o.prizeId)
        if (p != null && !p.custom && p.rarity == rarity) o.count - 1 else 0
    }

    /** Gasta FUSE_COST repetidos de una rareza y da un premio al azar de la siguiente (prefiere los que faltan). */
    suspend fun fuse(rarity: Int): Prize? = db.withTransaction {
        if (rarity !in 0..2) return@withTransaction null
        val owned = db.owned().all().associateBy { it.prizeId }
        val dups = owned.values.filter { o -> Content.prize(o.prizeId)?.let { !it.custom && it.rarity == rarity } == true && o.count > 1 }
        if (dups.sumOf { it.count - 1 } < Econ.FUSE_COST) return@withTransaction null
        var need = Econ.FUSE_COST
        for (o in dups.sortedByDescending { it.count }) {
            val take = min(need, o.count - 1)
            db.owned().put(o.copy(count = o.count - take, shiny = min(o.shiny, o.count - take)))
            need -= take
            if (need == 0) break
        }
        val pool = Content.prizes.filter { it.rarity == rarity + 1 }
        val missing = pool.filter { it.id !in owned }
        val prize = (missing.ifEmpty { pool }).random()
        val o = db.owned().get(prize.id)
        val now = System.currentTimeMillis()
        db.owned().put(OwnedPrize(prize.id, (o?.count ?: 0) + 1, o?.shiny ?: 0, o?.firstAt ?: now, now, o?.favorite ?: false))
        addStat("fused", 1)
        prize
    }

    // ---------------------------------------------------------------- Tienda
    suspend fun powerCount(k: String) = stat("pu_$k")

    suspend fun buyPower(k: String): Boolean = db.withTransaction {
        val cost = Econ.powerCost[k] ?: return@withTransaction false
        if (!spend(cost)) false else { addStat("pu_$k", 1); true }
    }

    suspend fun usePower(k: String): Boolean = db.withTransaction {
        val n = stat("pu_$k")
        if (n <= 0) false else { setStat("pu_$k", n - 1); true }
    }

    suspend fun clawOwned(type: Int) = type == 3 || stat("claw_have_$type") != 0L
    suspend fun clawUp(type: Int, what: String) = stat("up_${type}_$what").toInt()

    suspend fun buyClaw(type: Int): Boolean = db.withTransaction {
        if (clawOwned(type)) return@withTransaction false
        if (!spend(Econ.clawCost[type] ?: return@withTransaction false)) false else { setStat("claw_have_$type", 1); true }
    }

    suspend fun upgradeClaw(type: Int, what: String): Boolean = db.withTransaction {
        val lv = stat("up_${type}_$what").toInt()
        if (lv >= Econ.MAX_UP || !clawOwned(type)) return@withTransaction false
        if (!spend(Econ.upgradeCost(type, lv))) false else { setStat("up_${type}_$what", (lv + 1).toLong()); true }
    }

    fun machineUnlocked(m: MachineDef, stats: Map<String, Long>) = m.custom || m.cost == 0 || (stats["mu:${m.id}"] ?: 0L) != 0L

    suspend fun unlockMachine(m: MachineDef): Boolean = db.withTransaction {
        if (Econ.levelFor(stat("xp")) < m.level) return@withTransaction false
        if (!spend(m.cost)) false else { setStat("mu:${m.id}", 1); true }
    }

    // ---------------------------------------------------------------- Premios propios y copias
    fun photoFile(name: String) = File(photosDir, name)

    suspend fun deleteCustomPrize(id: String) = db.withTransaction {
        db.customPrizes().get(id)?.let { runCatching { photoFile(it.photo).delete() } }
        db.customPrizes().delete(id)
        db.owned().delete(id)
        db.showcase().deletePrize(id)
    }

    suspend fun resetProgress() {
        db.withTransaction {
            db.owned().clear(); db.history().clear(); db.stats().clear(); db.showcase().clear()
            db.customPrizes().clear(); db.customMachines().clear()
        }
        photosDir.listFiles()?.forEach { it.delete() }
        ensureInit()
    }
}
