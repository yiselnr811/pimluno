package com.pimluno.app

import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import com.pimluno.app.core.locale.AppLanguage
import com.pimluno.app.core.navigation.PimlunoNavHost
import com.pimluno.app.core.theme.PimlunoTheme
import com.pimluno.app.data.prefs.PreferencesRepository
import kotlinx.coroutines.launch
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val repo = remember { PreferencesRepository(applicationContext) }
            val stored by repo.language.collectAsState(initial = AppLanguage.SYSTEM)
            val scope = rememberCoroutineScope()
            val base = LocalContext.current
            val localized = remember(stored, base) { localizedContext(base, stored) }

            CompositionLocalProvider(
                LocalContext provides localized,
                LocalConfiguration provides localized.resources.configuration,
            ) {
                PimlunoTheme {
                    PimlunoNavHost(
                        onToggleLanguage = {
                            val next = AppLanguage.toggle(stored, Locale.getDefault().language)
                            scope.launch { repo.setLanguage(next) }
                        },
                    )
                }
            }
        }
    }

    private fun localizedContext(base: Context, stored: String): Context {
        if (stored == AppLanguage.SYSTEM) return base
        val cfg = Configuration(base.resources.configuration)
        cfg.setLocale(Locale(stored))
        return base.createConfigurationContext(cfg)
    }
}
