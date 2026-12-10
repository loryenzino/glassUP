package it.loren.didupglass.core

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// ---------------------------------------------------------------------------
// Aspetto personalizzabile
// ---------------------------------------------------------------------------

data class UiSettings(
    /** Rosso Apple Music. */
    val accent: Int = 0xFFFA2D48.toInt(),
    /** 0 = sistema, 1 = chiaro, 2 = scuro */
    val themeMode: Int = 0,
    val glassOpacity: Float = 0.16f,
    val cornerDp: Int = 26,
    val blurDp: Float = 12f,
    val border: Boolean = true,
    val noise: Boolean = true,
    val animate: Boolean = true,
    val haptics: Boolean = true,
    val fontScale: Float = 1f,
    /** 0 aurora, 1 tramonto, 2 mono, 3 neon, 4 ghiaccio */
    val backdrop: Int = 0,
    val gridDensity: Int = 1,
    // Privacy e media
    val nascondiVoti: Boolean = false,
    val nascondiMedia: Boolean = false,
    val mediaFinta: Boolean = false,
    val mediaFintaValore: Float = 8f,
    /** true = media delle medie di materia (come DiDiUP), false = media di tutti i voti. */
    val mediaDelleMedie: Boolean = true,
    // Notifiche
    val notifiche: Boolean = true,
    val notificheOra: Int = 18,
    // Profilo
    val soprannome: String = "",
)

private val Context.dataStore by preferencesDataStore("didup_settings")

class PrefsStore(private val context: Context) {

    private object Keys {
        val accent = intPreferencesKey("accent")
        val themeMode = intPreferencesKey("theme_mode")
        val opacity = floatPreferencesKey("glass_opacity")
        val corner = intPreferencesKey("corner")
        val blur = floatPreferencesKey("blur")
        val border = booleanPreferencesKey("border")
        val noise = booleanPreferencesKey("noise")
        val animate = booleanPreferencesKey("animate")
        val haptics = booleanPreferencesKey("haptics")
        val fontScale = floatPreferencesKey("font_scale")
        val backdrop = intPreferencesKey("backdrop")
        val density = intPreferencesKey("density")
        val nascondiVoti = booleanPreferencesKey("nascondi_voti")
        val nascondiMedia = booleanPreferencesKey("nascondi_media")
        val mediaFinta = booleanPreferencesKey("media_finta")
        val mediaFintaValore = floatPreferencesKey("media_finta_valore")
        val mediaDelleMedie = booleanPreferencesKey("media_delle_medie")
        val notifiche = booleanPreferencesKey("notifiche")
        val notificheOra = intPreferencesKey("notifiche_ora")
        val soprannome = stringPreferencesKey("soprannome")
        // Progressi
        val carteAperte = stringSetPreferencesKey("carte_aperte")
        val xpFocus = intPreferencesKey("xp_focus")
        val minutiFocus = intPreferencesKey("minuti_focus")
        val ultimoFocus = stringPreferencesKey("ultimo_focus")
        val streakFocus = intPreferencesKey("streak_focus")
    }

    val settings: Flow<UiSettings> = context.dataStore.data.map { p ->
        UiSettings(
            accent = p[Keys.accent] ?: 0xFFFA2D48.toInt(),
            themeMode = p[Keys.themeMode] ?: 0,
            glassOpacity = p[Keys.opacity] ?: 0.16f,
            cornerDp = p[Keys.corner] ?: 26,
            blurDp = p[Keys.blur] ?: 12f,
            border = p[Keys.border] ?: true,
            noise = p[Keys.noise] ?: true,
            animate = p[Keys.animate] ?: true,
            haptics = p[Keys.haptics] ?: true,
            fontScale = p[Keys.fontScale] ?: 1f,
            backdrop = p[Keys.backdrop] ?: 0,
            gridDensity = p[Keys.density] ?: 1,
            nascondiVoti = p[Keys.nascondiVoti] ?: false,
            nascondiMedia = p[Keys.nascondiMedia] ?: false,
            mediaFinta = p[Keys.mediaFinta] ?: false,
            mediaFintaValore = p[Keys.mediaFintaValore] ?: 8f,
            mediaDelleMedie = p[Keys.mediaDelleMedie] ?: true,
            notifiche = p[Keys.notifiche] ?: true,
            notificheOra = p[Keys.notificheOra] ?: 18,
            soprannome = p[Keys.soprannome] ?: "",
        )
    }

    suspend fun save(settings: UiSettings) {
        context.dataStore.edit { p ->
            p[Keys.accent] = settings.accent
            p[Keys.themeMode] = settings.themeMode
            p[Keys.opacity] = settings.glassOpacity
            p[Keys.corner] = settings.cornerDp
            p[Keys.blur] = settings.blurDp
            p[Keys.border] = settings.border
            p[Keys.noise] = settings.noise
            p[Keys.animate] = settings.animate
            p[Keys.haptics] = settings.haptics
            p[Keys.fontScale] = settings.fontScale
            p[Keys.backdrop] = settings.backdrop
            p[Keys.density] = settings.gridDensity
            p[Keys.nascondiVoti] = settings.nascondiVoti
            p[Keys.nascondiMedia] = settings.nascondiMedia
            p[Keys.mediaFinta] = settings.mediaFinta
            p[Keys.mediaFintaValore] = settings.mediaFintaValore
            p[Keys.mediaDelleMedie] = settings.mediaDelleMedie
            p[Keys.notifiche] = settings.notifiche
            p[Keys.notificheOra] = settings.notificheOra
            p[Keys.soprannome] = settings.soprannome
        }
    }

    // ------------------------------------------------------------------ //
    // Progressi: carte aperte, XP focus, streak                           //
    // ------------------------------------------------------------------ //
    val progresso: Flow<ProgressoState> = context.dataStore.data.map { p ->
        ProgressoState(
            carteAperte = p[Keys.carteAperte] ?: emptySet(),
            xpFocus = p[Keys.xpFocus] ?: 0,
            minutiFocus = p[Keys.minutiFocus] ?: 0,
            ultimoFocus = p[Keys.ultimoFocus] ?: "",
            streakFocus = p[Keys.streakFocus] ?: 0,
        )
    }

    suspend fun salvaProgresso(progresso: ProgressoState) {
        context.dataStore.edit { p ->
            p[Keys.carteAperte] = progresso.carteAperte
            p[Keys.xpFocus] = progresso.xpFocus
            p[Keys.minutiFocus] = progresso.minutiFocus
            p[Keys.ultimoFocus] = progresso.ultimoFocus
            p[Keys.streakFocus] = progresso.streakFocus
        }
    }

    // ------------------------------------------------------------------ //
    // Cache eventi per le notifiche locali (non sensibile)                //
    // ------------------------------------------------------------------ //
    private val cache: SharedPreferences
        get() = context.getSharedPreferences("didup_cache", Context.MODE_PRIVATE)

    fun saveEventiCache(json: String) {
        cache.edit().putString("eventi", json).apply()
    }

    fun loadEventiCache(): String? = cache.getString("eventi", null)

    // ------------------------------------------------------------------ //
    // Credenziali + sessione (cifrate con Android Keystore)              //
    // ------------------------------------------------------------------ //
    private val secure: SharedPreferences by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "didup_secure",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM,
        )
    }

    fun saveCredentials(scuola: String, utente: String, password: String) {
        secure.edit()
            .putString("scuola", scuola)
            .putString("utente", utente)
            .putString("password", password)
            .apply()
    }

    fun loadCredentials(): Triple<String, String, String>? {
        val scuola = secure.getString("scuola", null) ?: return null
        val utente = secure.getString("utente", null) ?: return null
        val password = secure.getString("password", null) ?: return null
        return Triple(scuola, utente, password)
    }

    fun saveSessione(
        accessToken: String,
        refreshToken: String?,
        expiresAt: Long,
        profiloIndice: Int,
        scuola: String = "",
        utente: String = "",
    ) {
        secure.edit()
            .putString("access", accessToken)
            .putString("refresh", refreshToken)
            .putLong("expires", expiresAt)
            .putInt("profilo", profiloIndice)
            .putString("scuola", scuola)
            .putString("utente", utente)
            .apply()
    }

    fun loadSessione(): Quadruple? {
        val access = secure.getString("access", null) ?: return null
        return Quadruple(
            access,
            secure.getString("refresh", null),
            secure.getLong("expires", 0L),
            secure.getInt("profilo", 0),
            secure.getString("scuola", "").orEmpty(),
            secure.getString("utente", "").orEmpty(),
        )
    }

    fun clearSession() {
        secure.edit()
            .remove("access").remove("refresh").remove("expires").remove("profilo")
            .remove("scuola").remove("utente")
            .apply()
    }

    fun clearAll() {
        secure.edit().clear().apply()
    }

    data class Quadruple(
        val accessToken: String,
        val refreshToken: String?,
        val expiresAt: Long,
        val profiloIndice: Int,
        val scuola: String = "",
        val utente: String = "",
    )
}
