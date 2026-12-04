package com.pimluno.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pimluno.app.core.locale.AppLanguage
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.ExerciseProgress
import com.pimluno.app.domain.strokes.ProgressCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pimluno_prefs")

/** Unico punto de acceso a preferencias locales (DataStore). */
class PreferencesRepository(private val context: Context) {
    private val languageKey = stringPreferencesKey("language")
    private val strokeKey = stringPreferencesKey("stroke_progress")

    val language: Flow<String> =
        context.dataStore.data.map { AppLanguage.normalize(it[languageKey]) }

    val strokeProgress: Flow<Map<String, ExerciseProgress>> =
        context.dataStore.data.map { ProgressCodec.decode(it[strokeKey]) }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[languageKey] = AppLanguage.normalize(code) }
    }

    /** Registra un intento TERMINADO. Los intentos sin terminar no se guardan ni penalizan. */
    suspend fun recordStrokeAttempt(
        exerciseId: String,
        difficulty: Difficulty,
        completed: Boolean,
        mastered: Boolean,
    ) {
        context.dataStore.edit { prefs ->
            val current = ProgressCodec.decode(prefs[strokeKey])
            val next = ProgressCodec.record(current, exerciseId, difficulty, completed, mastered)
            prefs[strokeKey] = ProgressCodec.encode(next)
        }
    }
}
