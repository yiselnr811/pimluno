package com.pimluno.app.data.prefs

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pimluno.app.core.locale.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "pimluno_prefs")

/** Unico punto de acceso a preferencias locales (DataStore). */
class PreferencesRepository(private val context: Context) {
    private val languageKey = stringPreferencesKey("language")

    val language: Flow<String> =
        context.dataStore.data.map { AppLanguage.normalize(it[languageKey]) }

    suspend fun setLanguage(code: String) {
        context.dataStore.edit { it[languageKey] = AppLanguage.normalize(code) }
    }
}
