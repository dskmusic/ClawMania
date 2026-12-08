package com.dskmusic.clawmania.data

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import androidx.room.withTransaction
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.art.PhotoCache
import com.dskmusic.clawmania.content.Content
import com.dskmusic.clawmania.content.ItemCount
import com.dskmusic.clawmania.content.MachineDef
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Archivo que llega desde fuera de la app (abrir un .claw): lo recoge la pantalla de creaciones. */
object PendingImport { var pack by mutableStateOf<ClawPack.Pack?>(null) }

/** Paquete .claw: ZIP con las maquinas y premios propios elegidos y sus fotos. Al exportar una maquina se incluyen sus premios propios. */
object ClawPack {
    private const val FORMAT = 1
    private const val MAX_TOTAL = 128L * 1024 * 1024
    private const val MAX_ENTRIES = 2000

    class Pack(val prizes: List<CustomPrize>, val machines: List<CustomMachine>, val photos: Map<String, ByteArray>, val music: Map<String, ByteArray> = emptyMap())

    private fun safeName(n: String) = n.isNotEmpty() && '/' !in n && '\\' !in n && ".." !in n && ':' !in n

    /** Crea el .claw en la cache y abre el selector de compartir (desde ahi tambien se puede guardar en archivos). */
    suspend fun share(ctx: Context, machineIds: Collection<String>, prizeIds: Collection<String>, title: String): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val db = ClawManiaApp.db
            val machines = db.customMachines().all().filter { it.id in machineIds }
            val ids = HashSet<String>(prizeIds)
            machines.forEach { m -> m.toDef()?.items?.forEach { if (it.id.startsWith("c:")) ids += it.id } }
            val prizes = db.customPrizes().all().filter { it.id in ids }
            val dir = File(ctx.cacheDir, "shared").also { it.mkdirs() }
            val file = File(dir, title.replace(Regex("[^A-Za-z0-9 _-]"), "").trim().ifBlank { "claw" } + ".claw")
            val pj = JSONObject().apply {
                put("prizes", JSONArray().also { a -> prizes.forEach { a.put(JSONObject().put("id", it.id).put("name", it.name).put("message", it.message).put("shape", it.shape).put("frame", it.frame).put("size", it.size.toDouble()).put("weight", it.weight.toDouble()).put("photo", it.photo).put("color", it.color).put("created", it.createdAt)) } })
                put("machines", JSONArray().also { a -> machines.forEach { a.put(JSONObject().put("id", it.id).put("name", it.name).put("json", it.json).put("updated", it.updatedAt)) } })
            }
            ZipOutputStream(file.outputStream()).use { z ->
                fun put(name: String, bytes: ByteArray) { z.putNextEntry(ZipEntry(name)); z.write(bytes); z.closeEntry() }
                put("manifest.json", JSONObject().put("app", "clawmania").put("type", "pack").put("format", FORMAT).toString().toByteArray())
                put("pack.json", pj.toString().toByteArray())
                prizes.forEach { p -> val f = File(ClawManiaApp.repo.photosDir, p.photo); if (f.isFile) put("photos/${p.photo}", f.readBytes()) }
                machines.mapNotNull { it.toDef()?.music?.file?.takeIf { n -> n.isNotBlank() } }.distinct().forEach { n -> val f = File(ctx.filesDir, "music/$n"); if (f.isFile) put("music/$n", f.readBytes()) }
            }
            val uri = FileProvider.getUriForFile(ctx, "${ctx.packageName}.fileprovider", file)
            val send = Intent(Intent.ACTION_SEND).apply {
                type = "application/octet-stream"; putExtra(Intent.EXTRA_STREAM, uri); addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            ctx.startActivity(Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        }.getOrDefault(false)
    }

    /** Lee y valida un .claw sin tocar nada. Devuelve null si no es valido. */
    suspend fun read(ctx: Context, uri: Uri): Pack? = withContext(Dispatchers.IO) {
        runCatching {
            var manifest: JSONObject? = null; var data: JSONObject? = null
            val photos = HashMap<String, ByteArray>(); val music = HashMap<String, ByteArray>()
            var total = 0L; var n = 0
            ctx.contentResolver.openInputStream(uri)!!.use { ins ->
                ZipInputStream(ins).use { z ->
                    while (true) {
                        val e = z.nextEntry ?: break
                        if (++n > MAX_ENTRIES) error("too many entries")
                        if (e.isDirectory) continue
                        val bo = ByteArrayOutputStream(); val buf = ByteArray(16384)
                        while (true) { val r = z.read(buf); if (r < 0) break; total += r; if (total > MAX_TOTAL) error("too big"); bo.write(buf, 0, r) }
                        val bytes = bo.toByteArray()
                        when {
                            e.name == "manifest.json" -> manifest = JSONObject(String(bytes))
                            e.name == "pack.json" -> data = JSONObject(String(bytes))
                            e.name.startsWith("music/") -> { val f = e.name.removePrefix("music/"); if (safeName(f)) music[f] = bytes }
                            e.name.startsWith("photos/") -> { val f = e.name.removePrefix("photos/"); if (safeName(f)) photos[f] = bytes }
                        }
                    }
                }
            }
            val m = manifest ?: error("no manifest")
            if (m.optString("app") != "clawmania" || m.optString("type") != "pack" || m.optInt("format", 0) > FORMAT) error("bad pack")
            val d = data ?: error("no data")
            val prizes = ArrayList<CustomPrize>(); val machines = ArrayList<CustomMachine>()
            d.optJSONArray("prizes")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).let { o ->
                val photo = o.getString("photo")
                if (safeName(photo) && o.getString("id").startsWith("c:") && photo in photos)
                    prizes += CustomPrize(o.getString("id"), o.getString("name").take(40), o.optString("message").take(120), o.optString("shape", "plush"), o.optInt("frame"), o.optDouble("size", 1.0).toFloat().coerceIn(0.5f, 1.6f), o.optDouble("weight", 1.0).toFloat().coerceIn(0.5f, 2f), photo, o.optInt("color"), o.optLong("created"))
            } }
            d.optJSONArray("machines")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).let { o ->
                val json = o.getString("json")
                if (o.getString("id").startsWith("cm:") && runCatching { AppJson.decodeFromString<MachineDef>(json) }.isSuccess)
                    machines += CustomMachine(o.getString("id"), o.getString("name").take(40), json, o.optLong("updated"))
            } }
            if (prizes.isEmpty() && machines.isEmpty()) error("empty")
            Pack(prizes, machines, photos, music)
        }.getOrNull()
    }

    /** Nombres de lo que ya existe en el dispositivo (mismo identificador). */
    suspend fun conflicts(p: Pack): List<String> {
        val db = ClawManiaApp.db
        return p.prizes.filter { db.customPrizes().get(it.id) != null }.map { it.name } + p.machines.filter { db.customMachines().get(it.id) != null }.map { it.name }
    }

    /** [replace] = true sobrescribe lo existente; false conserva ambos (lo repetido entra con identificador nuevo). */
    suspend fun apply(p: Pack, replace: Boolean): Pair<Int, Int> = withContext(Dispatchers.IO) {
        val db = ClawManiaApp.db; val dir = ClawManiaApp.repo.photosDir
        val idMap = HashMap<String, String>()
        db.withTransaction {
            for (cp in p.prizes) {
                val exists = db.customPrizes().get(cp.id) != null
                val nid = if (exists && !replace) "c:" + UUID.randomUUID() else cp.id
                idMap[cp.id] = nid
                val photo = if (nid == cp.id) cp.photo else nid.replace(':', '_') + ".jpg"
                File(dir, photo).writeBytes(p.photos.getValue(cp.photo))
                PhotoCache.evict(photo)
                db.customPrizes().put(cp.copy(id = nid, photo = photo))
            }
            val mdir = File(ClawManiaApp.repo.photosDir.parentFile, "music").also { it.mkdirs() }
            p.music.forEach { (n, b) -> File(mdir, n).writeBytes(b) }
            for (cm in p.machines) {
                val exists = db.customMachines().get(cm.id) != null
                val nid = if (exists && !replace) "cm:" + UUID.randomUUID() else cm.id
                val def = AppJson.decodeFromString<MachineDef>(cm.json)
                val fixed = def.copy(id = nid, items = def.items.map { ItemCount(idMap[it.id] ?: it.id, it.n) })
                db.customMachines().put(CustomMachine(nid, cm.name, AppJson.encodeToString(MachineDef.serializer(), fixed), System.currentTimeMillis()))
            }
        }
        val all = db.customPrizes().all()
        Content.setCustomPrizes(all.map { it.toPrize() })
        all.forEach { PhotoCache.load(dir, it.photo) }
        p.prizes.size to p.machines.size
    }
}
