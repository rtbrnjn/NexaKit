package com.mediaforge.studio.data

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.mediaforge.studio.ai.AiPreference
import com.mediaforge.studio.pdf.PdfPageMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "mediaforge_settings")

const val DEFAULT_MODEL = "gemini-3.8-flash"

data class GeminiModelChoice(val id: String, val displayLabel: String)

val RECOMMENDED_MODELS = listOf(
    GeminiModelChoice("gemini-3.8-flash", "gemini-3.8-flash (Recommended - Fast)"),
    GeminiModelChoice("gemini-3.8-flash-lite", "gemini-3.8-flash-lite (Ultra Fast)"),
    GeminiModelChoice("gemini-3.5-flash-lite", "gemini-3.5-flash-lite (Compact Fast)"),
    GeminiModelChoice("gemini-4-hydrogen", "gemini-4-hydrogen (Deep Reasoning)")
)

val DEFAULT_MODELS = RECOMMENDED_MODELS.map { it.id }

/** Migrates deprecated or blank stored model IDs (e.g. gemini-2.5-flash) to Gemini 3.8 Flash. */
fun migrateStoredModel(stored: String?): String {
    val raw = stored?.trim().orEmpty()
    if (raw.isEmpty()) return DEFAULT_MODEL
    val lower = raw.lowercase()
    return when {
        lower == "gemini-2.5-flash" || lower.startsWith("gemini-2.5-flash-") && !lower.contains("lite") -> DEFAULT_MODEL
        lower.startsWith("gemini-2.5-flash-lite") -> "gemini-3.8-flash-lite"
        else -> raw
    }
}

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

/** App-wide visual surface style: default Liquid Glass plus 2 distinct solid non-glass themes. */
enum class UiStyle(
    val label: String,
    val subtitle: String,
    val swatchColors: List<Long>
) {
    LIQUID_GLASS(
        "Liquid Glass",
        "Kaca bening 0px blur di atas aurora",
        listOf(0xFF06B6D4, 0xFF2563EB, 0xFF7C3AED)
    ),
    MATERIAL_SOLID(
        "Material 3",
        "Permukaan solid modern dengan aksen kobalt",
        listOf(0xFF2563EB, 0xFF60A5FA, 0xFF18202F)
    ),
    EDITORIAL_PAPER(
        "Editorial",
        "Kertas matte hangat & aksen terakota",
        listOf(0xFFC2590A, 0xFFF59E0B, 0xFFF5EFE4)
    )
}

/** Ambient multi-point aurora background themes (only background carries color; all glass stays crystal clear). */
enum class BackdropTheme(
    val label: String,
    val subtitle: String,
    val previewColors: List<Long>
) {
    AURORA("Aurora", "Cyan · Cobalt · Violet", listOf(0xFF06B6D4, 0xFF2563EB, 0xFF7C3AED, 0xFF10B981)),
    SUNSET("Sunset", "Coral · Amber · Magenta", listOf(0xFFF59E0B, 0xFFFB7185, 0xFFEC4899, 0xFF6366F1)),
    OCEAN("Ocean", "Arctic Teal · Deep Azure", listOf(0xFF14B8A6, 0xFF0284C7, 0xFF38BDF8, 0xFF1D4ED8)),
    EMERALD("Emerald", "Forest Mint · Jade Glow", listOf(0xFF10B981, 0xFF059669, 0xFF2DD4BF, 0xFF84CC16)),
    MONOCHROME("Minimal", "Obsidian · Silver Mist", listOf(0xFF94A3B8, 0xFF64748B, 0xFFCBD5E1, 0xFF475569))
}

/** Stores encrypted Gemini & Groq API keys in EncryptedSharedPreferences (AES-256, Keystore-backed master key). */
class SecureKeyStore(private val context: Context) {
    private val prefs: SharedPreferences by lazy { open() }

    private fun open(): SharedPreferences {
        fun create(): SharedPreferences {
            val master = MasterKey.Builder(context).setKeyScheme(MasterKey.KeyScheme.AES256_GCM).build()
            return EncryptedSharedPreferences.create(
                context, FILE, master,
                EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            )
        }
        return try {
            create()
        } catch (_: Exception) {
            context.deleteSharedPreferences(FILE)
            create()
        }
    }

    fun read(slot: String = KEY_GEMINI): String = prefs.getString(slot, "").orEmpty()
    fun write(value: String, slot: String = KEY_GEMINI) { prefs.edit().putString(slot, value).apply() }

    companion object {
        private const val FILE = "mediaforge_secure_vault"
        const val KEY_GEMINI = "gemini_api_key"
        const val KEY_GROQ = "groq_api_key"
    }
}

class SettingsStore(private val context: Context, scope: CoroutineScope) {
    private val secure = SecureKeyStore(context)
    private val ds get() = context.settingsDataStore

    private val _apiKey = MutableStateFlow("")
    val apiKey: StateFlow<String> = _apiKey

    private val _groqApiKey = MutableStateFlow("")
    val groqApiKey: StateFlow<String> = _groqApiKey

    val themeMode: Flow<ThemeMode> = ds.data.map { prefs ->
        val raw = prefs[THEME_MODE] ?: ThemeMode.SYSTEM.name
        runCatching { ThemeMode.valueOf(raw) }.getOrDefault(ThemeMode.SYSTEM)
    }

    val uiStyle: Flow<UiStyle> = ds.data.map { prefs ->
        val raw = prefs[UI_STYLE] ?: UiStyle.LIQUID_GLASS.name
        runCatching { UiStyle.valueOf(raw) }.getOrDefault(UiStyle.LIQUID_GLASS)
    }

    val backdropTheme: Flow<BackdropTheme> = ds.data.map { prefs ->
        val raw = prefs[BACKDROP_THEME] ?: BackdropTheme.AURORA.name
        runCatching { BackdropTheme.valueOf(raw) }.getOrDefault(BackdropTheme.AURORA)
    }

    val hapticsEnabled: Flow<Boolean> = ds.data.map { it[HAPTICS_ENABLED] ?: true }

    val aiPreference: Flow<AiPreference> = ds.data.map { prefs ->
        val raw = prefs[AI_PREFERENCE] ?: AiPreference.AUTO.name
        runCatching { AiPreference.valueOf(raw) }.getOrDefault(AiPreference.AUTO)
    }

    val model: Flow<String> = ds.data.map { migrateStoredModel(it[MODEL]) }
    val autoShowResults: Flow<Boolean> = ds.data.map { it[AUTO_SHEET] ?: true }
    val permissionAsked: Flow<Boolean> = ds.data.map { it[PERM_ASKED] ?: false }
    val knownModels: Flow<List<String>> = ds.data.map {
        it[KNOWN_MODELS]?.split(',')?.filter(String::isNotBlank)?.takeIf(List<String>::isNotEmpty) ?: DEFAULT_MODELS
    }

    val defaultQuality: Flow<Int> = ds.data.map { (it[DEFAULT_QUALITY] ?: 80).coerceIn(10, 95) }
    val defaultPdfPageMode: Flow<PdfPageMode> = ds.data.map { prefs ->
        PdfPageMode.fromStored(prefs[DEFAULT_PDF_PAGE_MODE])
    }
    val autoStripExif: Flow<Boolean> = ds.data.map { it[AUTO_STRIP_EXIF] ?: true }
    val totalBytesSaved: Flow<Long> = ds.data.map { (it[TOTAL_BYTES_SAVED] ?: 0L).coerceAtLeast(0L) }

    init {
        // Defer EncryptedSharedPreferences Keystore crypto & DataStore migration past the first rendered frame.
        scope.launch(Dispatchers.IO) {
            delay(800L)
            val storedGemini = runCatching { secure.read(SecureKeyStore.KEY_GEMINI) }.getOrDefault("")
            val storedGroq = runCatching { secure.read(SecureKeyStore.KEY_GROQ) }.getOrDefault("")
            if (_apiKey.value.isEmpty() && storedGemini.isNotEmpty()) _apiKey.value = storedGemini
            if (_groqApiKey.value.isEmpty() && storedGroq.isNotEmpty()) _groqApiKey.value = storedGroq
        }
        scope.launch(Dispatchers.IO) {
            delay(800L)
            runCatching {
                ds.edit { prefs ->
                    val current = prefs[MODEL]
                    val migrated = migrateStoredModel(current)
                    if (current != null && migrated != current) {
                        prefs[MODEL] = migrated
                    } else if (current == null) {
                        prefs[MODEL] = DEFAULT_MODEL
                    }
                    val rawKnown = prefs[KNOWN_MODELS]
                    if (rawKnown != null && rawKnown.contains("gemini-2.5-flash")) {
                        prefs[KNOWN_MODELS] = DEFAULT_MODELS.joinToString(",")
                    }
                }
            }
        }
    }

    suspend fun saveApiKey(key: String) = withContext(Dispatchers.IO) {
        val trimmed = key.trim()
        secure.write(trimmed, SecureKeyStore.KEY_GEMINI)
        _apiKey.value = trimmed
    }

    suspend fun saveGroqApiKey(key: String) = withContext(Dispatchers.IO) {
        val trimmed = key.trim()
        secure.write(trimmed, SecureKeyStore.KEY_GROQ)
        _groqApiKey.value = trimmed
    }

    suspend fun setThemeMode(mode: ThemeMode) { ds.edit { it[THEME_MODE] = mode.name } }
    suspend fun setUiStyle(style: UiStyle) { ds.edit { it[UI_STYLE] = style.name } }
    suspend fun setBackdropTheme(theme: BackdropTheme) { ds.edit { it[BACKDROP_THEME] = theme.name } }
    suspend fun setHapticsEnabled(enabled: Boolean) { ds.edit { it[HAPTICS_ENABLED] = enabled } }
    suspend fun setAiPreference(pref: AiPreference) { ds.edit { it[AI_PREFERENCE] = pref.name } }
    suspend fun setModel(model: String) { ds.edit { it[MODEL] = model } }
    suspend fun setAutoShowResults(v: Boolean) { ds.edit { it[AUTO_SHEET] = v } }
    suspend fun setPermissionAsked(v: Boolean) { ds.edit { it[PERM_ASKED] = v } }
    suspend fun setKnownModels(models: List<String>) { ds.edit { it[KNOWN_MODELS] = models.joinToString(",") } }
    suspend fun setDefaultQuality(q: Int) { ds.edit { it[DEFAULT_QUALITY] = q.coerceIn(10, 95) } }
    suspend fun setDefaultPdfPageMode(m: PdfPageMode) { ds.edit { it[DEFAULT_PDF_PAGE_MODE] = m.name } }
    suspend fun setAutoStripExif(v: Boolean) { ds.edit { it[AUTO_STRIP_EXIF] = v } }
    suspend fun addBytesSaved(delta: Long) {
        if (delta <= 0L) return
        ds.edit { it[TOTAL_BYTES_SAVED] = (it[TOTAL_BYTES_SAVED] ?: 0L) + delta }
    }
    suspend fun resetBytesSaved() { ds.edit { it[TOTAL_BYTES_SAVED] = 0L } }

    private companion object {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val UI_STYLE = stringPreferencesKey("ui_style")
        val BACKDROP_THEME = stringPreferencesKey("backdrop_theme")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val AI_PREFERENCE = stringPreferencesKey("ai_preference")
        val MODEL = stringPreferencesKey("gemini_model")
        val AUTO_SHEET = booleanPreferencesKey("auto_show_results")
        val PERM_ASKED = booleanPreferencesKey("permission_asked")
        val KNOWN_MODELS = stringPreferencesKey("known_models")
        val DEFAULT_QUALITY = intPreferencesKey("default_quality")
        val DEFAULT_PDF_PAGE_MODE = stringPreferencesKey("default_pdf_page_mode")
        val AUTO_STRIP_EXIF = booleanPreferencesKey("auto_strip_exif")
        val TOTAL_BYTES_SAVED = longPreferencesKey("total_bytes_saved")
    }
}
