package com.pimluno.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pimluno.app.core.locale.AppLanguage
import com.pimluno.app.domain.parents.DataArea
import com.pimluno.app.domain.parents.ResetScope
import com.pimluno.app.domain.progress.UsageCodec
import com.pimluno.app.domain.progress.UsageLog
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

/**
 * Unico punto de acceso a los datos locales (DataStore). Nada sale del telefono.
 * Se guardan solo contadores: sin nombres, fotos, voz, dibujos ni identificadores.
 */
class PreferencesRepository(private val context: Context) {
    private val languageKey = stringPreferencesKey("language")
    private val strokeKey = stringPreferencesKey("stroke_progress")
    private val rewardKey = stringPreferencesKey("rewards_state")
    private val usageKey = stringPreferencesKey("usage_log")

    val language: Flow<String> =
        context.dataStore.data.map { AppLanguage.normalize(it[languageKey]) }

    val strokeProgress: Flow<Map<String, ExerciseProgress>> =
        context.dataStore.data.map { ProgressCodec.decode(it[strokeKey]) }

    val rewardState: Flow<RewardState> =
        context.dataStore.data.map { RewardCodec.decode(it[rewardKey]) }

    val usageLog: Flow<UsageLog> =
        context.dataStore.data.map { UsageCodec.decode(it[usageKey]) }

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

    private val ambienceKey = stringPreferencesKey("ambience")
    private val companionKey = stringPreferencesKey("companion")

    val ambience = context.dataStore.data.map { it[ambienceKey] }
    val companion = context.dataStore.data.map { it[companionKey] }

    suspend fun setAmbience(worldId: String) {
        context.dataStore.edit { it[ambienceKey] = worldId }
    }

    suspend fun setCompanion(worldId: String) {
        context.dataStore.edit { it[companionKey] = worldId }
    }

    private val conceptsKey = stringPreferencesKey("learned_concepts")
    private val discoveriesKey = stringPreferencesKey("world_discoveries")

    val concepts = context.dataStore.data.map { it[conceptsKey].orEmpty().split(',').filter(String::isNotEmpty).toSet() }

    /** Descubrimientos de aventuras guardados solo en el dispositivo. */
    val discoveries = context.dataStore.data.map { it[discoveriesKey].orEmpty().split(',').filter(String::isNotEmpty).toSet() }

    suspend fun discoverWorldObject(id: String) {
        if (id.isBlank() || id.contains(',')) return
        context.dataStore.edit { prefs ->
            val known = prefs[discoveriesKey].orEmpty().split(',').filter(String::isNotEmpty).toSet()
            if (id !in known) prefs[discoveriesKey] = (known + id).sorted().joinToString(",")
        }
    }

    suspend fun learnConcept(id: String): RewardOutcome {
        var outcome = RewardOutcome(0, emptyList(), RewardState())
        context.dataStore.edit { prefs ->
            val known = prefs[conceptsKey].orEmpty().split(',').filter(String::isNotEmpty).toSet()
            val o = RewardEngine.onConcept(RewardCodec.decode(prefs[rewardKey]), id !in known)
            prefs[rewardKey] = RewardCodec.encode(o.state)
            prefs[conceptsKey] = (known + id).joinToString(",")
            outcome = o
        }
        return outcome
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

    /** Suma segundos de uso al dia indicado (solo se conservan 14 dias). */
    suspend fun addUsage(epochDay: Int, seconds: Int) {
        if (seconds <= 0) return
        context.dataStore.edit { prefs ->
            prefs[usageKey] = UsageCodec.encode(UsageCodec.decode(prefs[usageKey]).add(epochDay, seconds))
        }
    }

    /** Reinicio controlado (solo se llama tras confirmacion de un adulto). El idioma no se toca. */
    suspend fun reset(scope: ResetScope) {
        context.dataStore.edit { prefs ->
            if (DataArea.LEARNING in scope.clears) prefs.remove(strokeKey)
            if (DataArea.LEARNING in scope.clears) prefs.remove(conceptsKey)
            if (DataArea.LEARNING in scope.clears) prefs.remove(discoveriesKey)
            if (DataArea.USAGE in scope.clears) prefs.remove(usageKey)
            if (DataArea.REWARDS in scope.clears) {
                // se conserva solo la preferencia de sonido de la familia
                val keepSound = RewardCodec.decode(prefs[rewardKey]).soundOn
                prefs[rewardKey] = RewardCodec.encode(RewardState(soundOn = keepSound))
            }
        }
    }
}
