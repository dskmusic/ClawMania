package com.dskmusic.clawmania.content

import android.content.Context
import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.time.LocalDate

/** Idioma actual del contenido (nombres y descripciones vienen en el JSON). Lo fija MainActivity. */
object Lang {
    @Volatile var es: Boolean = false
}

fun parseColor(s: String): Color = try {
    Color(android.graphics.Color.parseColor(s))
} catch (_: Exception) {
    Color.Gray
}

@Serializable
data class CollectionDef(val id: String, val name_es: String, val name_en: String, val color: String = "#FFFFFF") {
    val name get() = if (Lang.es) name_es else name_en
}

@Serializable
data class PrizeDef(
    val id: String, val c: String, val r: Int, val shape: String, val col: List<String>,
    val f: List<String> = emptyList(), val size: Float = 1f, val w: Float = 1f, val px: String = "",
    val name_es: String, val name_en: String, val desc_es: String = "", val desc_en: String = "",
    val season: String = "",
    val base: String = "",   // forma simple original: solo cuenta para la dificultad de agarre
)

@Serializable
data class MusicDef(
    val tempo: Int = 120, val root: Int = 60, val scale: String = "major", val seed: Int = 1, val wave: String = "square",
    val file: String = "",   // audio propio elegido por el usuario (carpeta music/ de la app); si existe sustituye a la musica generada
)

@Serializable
data class ItemCount(val id: String, val n: Int)

@Serializable
data class MachineDef(
    val id: String, val name_es: String = "", val name_en: String = "",
    val desc_es: String = "", val desc_en: String = "",
    val cols: List<String> = emptyList(), val items: List<ItemCount> = emptyList(),
    val rw: List<Int> = listOf(60, 25, 10, 4, 1), val count: Int = 30,
    val w: Float = 100f, val d: Float = 80f, val h: Float = 120f, val hole: Float = 0.26f,
    val grav: Float = 1f, val fric: Float = 1f, val bounce: Float = 0.3f, val grip: Float = 1f,
    val time: Int = 25, val comp: Int = 4, val level: Int = 1, val cost: Int = 0, val coinMul: Float = 1f,
    val cab: String = "#E91E63", val neon: String = "#FF80AB", val bg: String = "#2A1033",
    val music: MusicDef = MusicDef(), val custom: Boolean = false, val claw: Float = 1f,
) {
    val name get() = if (Lang.es) name_es.ifBlank { name_en } else name_en.ifBlank { name_es }
    val desc get() = if (Lang.es) desc_es.ifBlank { desc_en } else desc_en.ifBlank { desc_es }
}

/** Premio en tiempo de ejecucion: de catalogo (JSON) o propio (foto). */
data class Prize(
    val id: String, val collection: String, val rarity: Int, val shape: String, val colors: List<Color>,
    val feats: Set<String>, val size: Float, val weight: Float, val px: String,
    val nameEs: String, val nameEn: String, val descEs: String, val descEn: String,
    val season: String = "", val custom: Boolean = false,
    val photo: String = "", val frame: Int = 0, val message: String = "",
    val gripShape: String = shape,
) {
    val name get() = if (Lang.es) nameEs.ifBlank { nameEn } else nameEn.ifBlank { nameEs }
    val desc get() = if (Lang.es) descEs.ifBlank { descEn } else descEn.ifBlank { descEs }
}

fun PrizeDef.toPrize() = Prize(
    id, c, r, shape, col.map(::parseColor).let { if (it.size >= 3) it else it + List(3 - it.size) { Color.Gray } }, f.toSet(),
    size, w, px, name_es, name_en, desc_es, desc_en, season, gripShape = base.ifEmpty { shape },
)

enum class Season(val id: String, val from: Pair<Int, Int>, val to: Pair<Int, Int>) {
    HALLOWEEN("halloween", 10 to 20, 11 to 2),
    XMAS("xmas", 12 to 10, 1 to 6),
    VALENTINE("valentine", 2 to 7, 2 to 15),
    SPRING("spring", 3 to 20, 4 to 25),
    SUMMER("summer", 6 to 21, 8 to 31);

    fun active(d: LocalDate): Boolean {
        val v = d.monthValue * 100 + d.dayOfMonth
        val a = from.first * 100 + from.second
        val b = to.first * 100 + to.second
        return if (a <= b) v in a..b else v >= a || v <= b
    }

    companion object {
        fun current(d: LocalDate = LocalDate.now()): Season? = entries.firstOrNull { it.active(d) }
    }
}

object Content {
    private val json = Json { ignoreUnknownKeys = true; isLenient = true }
    val MENU_MUSIC = MusicDef(100, 60, "major", 5, "triangle")
    var collections: List<CollectionDef> = emptyList(); private set
    var prizes: List<Prize> = emptyList(); private set
    var machines: List<MachineDef> = emptyList(); private set
    private var byId: Map<String, Prize> = emptyMap()
    private val customById = HashMap<String, Prize>()

    /** Carga el contenido incluido en la app y los paquetes instalados (carpeta filesDir/packs). */
    fun loadAll(ctx: Context) {
        val cols = LinkedHashMap<String, CollectionDef>()
        val pr = LinkedHashMap<String, PrizeDef>()
        val ma = LinkedHashMap<String, MachineDef>()
        fun read(open: (String) -> String?) {
            open("collections.json")?.let { s -> runCatching { json.decodeFromString<List<CollectionDef>>(s) }.getOrNull()?.forEach { cols[it.id] = it } }
            open("prizes.json")?.let { s -> runCatching { json.decodeFromString<List<PrizeDef>>(s) }.getOrNull()?.forEach { pr[it.id] = it } }
            open("machines.json")?.let { s -> runCatching { json.decodeFromString<List<MachineDef>>(s) }.getOrNull()?.forEach { ma[it.id] = it } }
        }
        read { n -> runCatching { ctx.assets.open("content/$n").bufferedReader().use { it.readText() } }.getOrNull() }
        File(ctx.filesDir, "packs").listFiles()?.filter { it.isDirectory }?.sortedBy { it.name }?.forEach { dir ->
            read { n -> File(dir, n).takeIf { it.exists() }?.readText() }
        }
        collections = cols.values.toList()
        prizes = pr.values.map { it.toPrize() }
        machines = ma.values.toList()
        byId = prizes.associateBy { it.id }
    }

    fun setCustomPrizes(list: List<Prize>) {
        synchronized(customById) { customById.clear(); list.forEach { customById[it.id] = it } }
    }

    fun prize(id: String): Prize? = byId[id] ?: synchronized(customById) { customById[id] }
    fun collection(id: String) = collections.firstOrNull { it.id == id }
    fun machine(id: String) = machines.firstOrNull { it.id == id }
    fun prizesOf(col: String) = prizes.filter { it.collection == col }
    /** Premios distintos que pueden salir en una maquina (mismo criterio que la partida). */
    fun prizesIn(m: MachineDef): List<Prize> =
        if (m.items.isNotEmpty()) m.items.mapNotNull { prize(it.id) }.distinctBy { it.id }
        else prizes.filter { it.collection in m.cols }
    val customPrizes: List<Prize> get() = synchronized(customById) { customById.values.toList() }
}

val RARITY_COLORS = listOf(Color(0xFF9E9E9E), Color(0xFF42A5F5), Color(0xFFAB47BC), Color(0xFFFFB300), Color(0xFFFF4081))
val RARITY_COLORS_CB = listOf(Color(0xFF9E9E9E), Color(0xFF0072B2), Color(0xFFCC79A7), Color(0xFFE69F00), Color(0xFF009E73))
