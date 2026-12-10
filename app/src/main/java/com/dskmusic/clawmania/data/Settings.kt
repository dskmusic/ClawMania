package com.dskmusic.clawmania.data

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONObject
import kotlin.properties.ReadWriteProperty
import kotlin.reflect.KProperty

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

/** Ajustes en DataStore con una copia en estado de Compose (lectura sincrona al arrancar, escritura en segundo plano). */
class Settings(ctx: Context) {
    private val store = ctx.applicationContext.dataStore
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val snap: Preferences = runBlocking { store.data.first() }
    private val registry = LinkedHashMap<String, SettingState<*>>()

    inner class SettingState<T>(val name: String, private val key: Preferences.Key<T>, val def: T) : ReadWriteProperty<Any?, T> {
        private var cur by mutableStateOf(snap[key] ?: def)
        init { registry[name] = this }
        override fun getValue(thisRef: Any?, property: KProperty<*>): T = cur
        override fun setValue(thisRef: Any?, property: KProperty<*>, value: T) { set(value) }
        fun set(v: T) { cur = v; scope.launch { store.edit { it[key] = v } } }
        @Suppress("UNCHECKED_CAST") fun setAny(v: Any?) { runCatching { set(v as T) } }
        fun get(): T = cur
    }

    private fun int(n: String, d: Int) = SettingState(n, intPreferencesKey(n), d)
    private fun bool(n: String, d: Boolean) = SettingState(n, booleanPreferencesKey(n), d)
    private fun float(n: String, d: Float) = SettingState(n, floatPreferencesKey(n), d)
    private fun str(n: String, d: String) = SettingState(n, stringPreferencesKey(n), d)

    /** 0 sistema, 1 español, 2 inglés. */
    var lang by int("lang", 0)
    /** 0 sistema, 1 claro, 2 oscuro, 3 OLED. */
    var theme by int("theme", 0)
    var dynamicColor by bool("dynamicColor", false)
    /** Tema arcade propio: 0 rosa neon, 1 azul ciber, 2 lima, 3 atardecer, 4 violeta. */
    var arcade by int("arcade", 0)
    /** Fondo animado: modo 0 fijo, 1 rota en cada inicio, 2 al azar; bgIndex = fondo fijo; bgLast = ultimo usado al rotar. */
    var bgMode by int("bgMode", 2)
    var bgIndex by int("bgIndex", 0)
    var bgLast by int("bgLast", -1)
    /** 0 musica y sonidos, 1 solo musica, 2 solo sonidos, 3 silencio. */
    var audioMode by int("audioMode", 0)
    /** Modo musica de fondo: sigue sonando con la pantalla bloqueada (se activa manteniendo pulsado el boton de audio). */
    var bgMusic by bool("bgMusic", false)
    var musicVol by float("musicVol", 0.6f)
    var sfxVol by float("sfxVol", 0.9f)
    var vibration by bool("vibration", true)
    var hapticLevel by float("hapticLevel", 0.7f)
    /** 0 joystick, 1 botones. */
    var controlType by int("controlType", 0)
    var sensitivity by float("sensitivity", 1f)
    /** 0 baja, 1 media, 2 alta. */
    var quality by int("quality", 2)
    /** 0 maximo del movil, o 30, 60, 90, 120. */
    var fpsLimit by int("fpsLimit", 0)
    var batterySaver by bool("batterySaver", false)
    var colorblind by bool("colorblind", false)
    var reduceMotion by bool("reduceMotion", false)
    var leftHanded by bool("leftHanded", false)
    var fontScale by float("fontScale", 1f)
    var reminder by bool("reminder", false)
    var reminderHour by int("reminderHour", 19)
    var tutorialDone by bool("tutorialDone", false)
    var hintScroll by bool("hintScroll", true)
    var showcaseBg by int("showcaseBg", 0)
    var showcaseShelf by int("showcaseShelf", 0)
    var lastMachine by str("lastMachine", "m_plush")
    var lastMode by int("lastMode", 0)
    var lastClaw by int("lastClaw", 3)

    /** Ajustes como JSON (para la copia de seguridad). */
    fun toJson(): JSONObject = JSONObject().also { o -> registry.forEach { (k, v) -> o.put(k, v.get()) } }

    fun fromJson(o: JSONObject) {
        o.keys().forEach { k ->
            val st = registry[k] ?: return@forEach
            val v: Any? = when (st.def) {
                is Boolean -> o.optBoolean(k, st.def)
                is Int -> o.optInt(k, st.def)
                is Float -> o.optDouble(k, st.def.toDouble()).toFloat()
                is String -> o.optString(k, st.def)
                else -> null
            }
            st.setAny(v)
        }
    }
}
