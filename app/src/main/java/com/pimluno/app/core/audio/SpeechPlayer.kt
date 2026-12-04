package com.pimluno.app.core.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.os.ConfigurationCompat
import java.util.Locale

/**
 * Pronunciacion usando el TextToSpeech instalado en el telefono (no requiere internet por si
 * mismo, pero SI una voz es/en instalada en el dispositivo). Si no hay voz, no suena nada y la
 * app sigue funcionando con imagenes: nunca falla ni muestra errores.
 */
class SpeechPlayer(context: Context) {
    private var ready = false
    private var pending: Pair<String, String>? = null

    private val tts: TextToSpeech = TextToSpeech(context.applicationContext) { status ->
        ready = status == TextToSpeech.SUCCESS
        val p = pending
        pending = null
        if (ready && p != null) speak(p.first, p.second)
    }

    fun speak(text: String, lang: String) {
        if (text.isBlank()) return
        if (!ready) {
            pending = text to lang
            return
        }
        val locale = if (lang == "es") Locale("es") else Locale.ENGLISH
        val result = tts.setLanguage(locale)
        if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) return
        tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pimluno")
    }

    fun shutdown() {
        tts.stop()
        tts.shutdown()
    }
}

@Composable
fun rememberSpeech(): SpeechPlayer {
    val appContext = LocalContext.current.applicationContext
    val player = remember { SpeechPlayer(appContext) }
    DisposableEffect(player) { onDispose { player.shutdown() } }
    return player
}

/** Idioma efectivo de la interfaz ("es" o "en"), respetando el cambio manual de la app. */
@Composable
fun currentLanguage(): String {
    val cfg = LocalConfiguration.current
    val tag = ConfigurationCompat.getLocales(cfg).get(0)?.language
    return if (tag == "es") "es" else "en"
}
