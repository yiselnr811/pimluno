package com.pimluno.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pimluno.app.core.locale.AppLanguage
import com.pimluno.app.domain.rewards.GameId
import com.pimluno.app.domain.rewards.RewardCodec
import com.pimluno.app.domain.rewards.RewardEngine
import com.pimluno.app.domain.rewards.RewardOutcome
import com.pimluno.app.domain.rewards.RewardState
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.ExerciseProgress
import com.pimluno.app.domain.strokes.ProgressCodec
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pimluno_prefs")

/** Unico punto de acceso a preferencias locales (DataStore). Todo se guarda solo en el telefono. */
class PreferencesRepository(private val context: Context) {
    private val languageKey = stringPreferencesKey("language")
    private val strokeKey = stringPreferencesKey("stroke_progress")
    private val rewardKey = stringPreferencesKey("rewards_state")

    val language: Flow<String> =
        context.dataStore.data.map { AppLanguage.normalize(it[languageKey]) }

    val strokeProgress: Flow<Map<String, ExerciseProgress>> =
        context.dataStore.data.map { ProgressCodec.decode(it[strokeKey]) }

    val rewardState: Flow<RewardState> =
        context.dataStore.data.map { RewardCodec.decode(it[rewardKey]) }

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

    /** Guarda el intento Y calcula la recompensa en una sola operacion atomica. */
    suspend fun applyTraceReward(
        exerciseId: String,
        difficulty: Difficulty,
        completed: Boolean,
        mastered: Boolean,
    ): RewardOutcome {
        var outcome: RewardOutcome? = null
        context.dataStore.edit { prefs ->
            val progress = ProgressCodec.decode(prefs[strokeKey])
            val key = ProgressCodec.key(exerciseId, difficulty)
            val prev = progress[key]
            val nextMap = ProgressCodec.record(progress, exerciseId, difficulty, completed, mastered)
            prefs[strokeKey] = ProgressCodec.encode(nextMap)
            val o = RewardEngine.onTrace(RewardCodec.decode(prefs[rewardKey]), prev, nextMap[key] ?: ExerciseProgress())
            prefs[rewardKey] = RewardCodec.encode(o.state)
            outcome = o
        }
        return outcome ?: RewardOutcome(0, emptyList(), RewardState())
    }

    suspend fun applyJourneyReward(game: GameId): RewardOutcome {
        var outcome: RewardOutcome? = null
        context.dataStore.edit { prefs ->
            val o = RewardEngine.onJourney(RewardCodec.decode(prefs[rewardKey]), game)
            prefs[rewardKey] = RewardCodec.encode(o.state)
            outcome = o
        }
        return outcome ?: RewardOutcome(0, emptyList(), RewardState())
    }

    suspend fun setAccessory(id: String) {
        context.dataStore.edit { prefs ->
            val s = RewardEngine.withAccessory(RewardCodec.decode(prefs[rewardKey]), id)
            prefs[rewardKey] = RewardCodec.encode(s)
        }
    }

    suspend fun setSound(on: Boolean) {
        context.dataStore.edit { prefs ->
            val s = RewardCodec.decode(prefs[rewardKey])
            prefs[rewardKey] = RewardCodec.encode(s.copy(soundOn = on))
        }
    }
}
