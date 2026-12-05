package com.pimluno.app.core.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.pimluno.app.domain.sound.ToneSynth

/** Reproduce los sonidos positivos. Si el audio falla por cualquier motivo, no pasa nada. */
class SoundPlayer {
    @Volatile
    var enabled: Boolean = true

    private val handler = Handler(Looper.getMainLooper())

    fun play(notes: List<ToneSynth.Note>) {
        if (!enabled) return
        try {
            val pcm = ToneSynth.render(notes)
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_GAME)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build(),
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(ToneSynth.SAMPLE_RATE)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build(),
                )
                .setBufferSizeInBytes(pcm.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            handler.postDelayed({
                try {
                    track.release()
                } catch (e: Exception) {
                    // ignorar
                }
            }, ToneSynth.durationMs(notes) + 400L)
        } catch (e: Exception) {
            // sin sonido, pero la app sigue funcionando
        }
    }
}

@Composable
fun rememberSound(): SoundPlayer = remember { SoundPlayer() }
