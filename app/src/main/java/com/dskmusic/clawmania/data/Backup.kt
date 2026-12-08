package com.dskmusic.clawmania.data

import android.content.Context
import android.net.Uri
import androidx.room.withTransaction
import com.dskmusic.clawmania.ClawManiaApp
import com.dskmusic.clawmania.art.PhotoCache
import com.dskmusic.clawmania.content.Content
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Copia de seguridad: ZIP (.clawbackup) con ajustes, base de datos en JSON y fotos propias. */
object Backup {
    private const val FORMAT = 1
    private const val MAX_TOTAL = 256L * 1024 * 1024
    private const val MAX_ENTRIES = 5000

    suspend fun export(ctx: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            val app = ClawManiaApp
            val db = app.db
            val data = JSONObject().apply {
                put("owned", JSONArray().also { a -> db.owned().all().forEach { a.put(JSONObject().put("id", it.prizeId).put("count", it.count).put("shiny", it.shiny).put("first", it.firstAt).put("last", it.lastAt).put("fav", it.favorite)) } })
                put("history", JSONArray().also { a -> db.history().all().forEach { a.put(JSONObject().put("ts", it.ts).put("machine", it.machineId).put("mode", it.mode).put("prize", it.prizeId ?: JSONObject.NULL).put("shiny", it.shiny).put("coins", it.coins).put("custom", it.custom)) } })
                put("prizes", JSONArray().also { a -> db.customPrizes().all().forEach { a.put(JSONObject().put("id", it.id).put("name", it.name).put("message", it.message).put("shape", it.shape).put("frame", it.frame).put("size", it.size.toDouble()).put("weight", it.weight.toDouble()).put("photo", it.photo).put("color", it.color).put("created", it.createdAt)) } })
                put("machines", JSONArray().also { a -> db.customMachines().all().forEach { a.put(JSONObject().put("id", it.id).put("name", it.name).put("json", it.json).put("updated", it.updatedAt)) } })
                put("stats", JSONArray().also { a -> db.stats().all().forEach { a.put(JSONObject().put("k", it.key).put("v", it.value)) } })
                put("showcase", JSONArray().also { a -> db.showcase().all().forEach { a.put(JSONObject().put("slot", it.slot).put("id", it.prizeId)) } })
            }
            ctx.contentResolver.openOutputStream(uri, "w")!!.use { os ->
                ZipOutputStream(os).use { z ->
                    fun put(name: String, bytes: ByteArray) { z.putNextEntry(ZipEntry(name)); z.write(bytes); z.closeEntry() }
                    put("manifest.json", JSONObject().put("app", "clawmania").put("format", FORMAT).put("time", System.currentTimeMillis()).toString().toByteArray())
                    put("settings.json", app.settings.toJson().toString().toByteArray())
                    put("data.json", data.toString().toByteArray())
                    app.repo.photosDir.listFiles()?.filter { it.isFile }?.forEach { put("photos/${it.name}", it.readBytes()) }
                }
            }
            true
        }.getOrDefault(false)
    }

    private fun safeName(n: String) = n.isNotEmpty() && '/' !in n && '\\' !in n && ".." !in n && ':' !in n

    /** Devuelve true si se restauro. Todo se valida antes de tocar nada. */
    suspend fun import(ctx: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        runCatching {
            var manifest: JSONObject? = null; var settings: JSONObject? = null; var data: JSONObject? = null
            val photos = HashMap<String, ByteArray>()
            var total = 0L; var n = 0
            ctx.contentResolver.openInputStream(uri)!!.use { ins ->
                ZipInputStream(ins).use { z ->
                    while (true) {
                        val e = z.nextEntry ?: break
                        if (++n > MAX_ENTRIES) error("too many entries")
                        if (e.isDirectory) continue
                        val bo = ByteArrayOutputStream()
                        val buf = ByteArray(16384)
                        while (true) { val r = z.read(buf); if (r < 0) break; total += r; if (total > MAX_TOTAL) error("too big"); bo.write(buf, 0, r) }
                        val bytes = bo.toByteArray()
                        when {
                            e.name == "manifest.json" -> manifest = JSONObject(String(bytes))
                            e.name == "settings.json" -> settings = JSONObject(String(bytes))
                            e.name == "data.json" -> data = JSONObject(String(bytes))
                            e.name.startsWith("photos/") -> { val f = e.name.removePrefix("photos/"); if (safeName(f)) photos[f] = bytes }
                        }
                    }
                }
            }
            val m = manifest ?: error("no manifest")
            if (m.optString("app") != "clawmania" || m.optInt("format", 0) > FORMAT) error("bad backup")
            val d = data ?: error("no data")
            val db = ClawManiaApp.db
            db.withTransaction {
                db.owned().clear(); db.history().clear(); db.stats().clear(); db.showcase().clear(); db.customPrizes().clear(); db.customMachines().clear()
                d.optJSONArray("owned")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).let { o -> db.owned().put(OwnedPrize(o.getString("id"), o.getInt("count"), o.optInt("shiny"), o.optLong("first"), o.optLong("last"), o.optBoolean("fav"))) } }
                d.optJSONArray("history")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).let { o -> db.history().add(HistoryEntry(0, o.optLong("ts"), o.optString("machine"), o.optString("mode"), if (o.isNull("prize")) null else o.getString("prize"), o.optBoolean("shiny"), o.optInt("coins"), o.optBoolean("custom"))) } }
                d.optJSONArray("prizes")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).let { o -> if (safeName(o.getString("photo"))) db.customPrizes().put(CustomPrize(o.getString("id"), o.getString("name"), o.optString("message"), o.getString("shape"), o.optInt("frame"), o.optDouble("size", 1.0).toFloat(), o.optDouble("weight", 1.0).toFloat(), o.getString("photo"), o.optInt("color"), o.optLong("created"))) } }
                d.optJSONArray("machines")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).let { o -> db.customMachines().put(CustomMachine(o.getString("id"), o.getString("name"), o.getString("json"), o.optLong("updated"))) } }
                d.optJSONArray("stats")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).let { o -> db.stats().put(Stat(o.getString("k"), o.getLong("v"))) } }
                d.optJSONArray("showcase")?.let { a -> for (i in 0 until a.length()) a.getJSONObject(i).let { o -> db.showcase().put(ShowcaseSlot(o.getInt("slot"), o.getString("id"))) } }
            }
            val dir = ClawManiaApp.repo.photosDir
            dir.listFiles()?.forEach { it.delete() }
            photos.forEach { (name, bytes) -> File(dir, name).writeBytes(bytes) }
            PhotoCache.clear()
            settings?.let { ClawManiaApp.settings.fromJson(it) }
            ClawManiaApp.repo.ensureInit()
            val cps = db.customPrizes().all()
            Content.setCustomPrizes(cps.map { it.toPrize() })
            cps.forEach { PhotoCache.load(dir, it.photo) }
            true
        }.getOrDefault(false)
    }
}
