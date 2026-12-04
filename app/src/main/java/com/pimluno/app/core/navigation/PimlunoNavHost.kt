package com.pimluno.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pimluno.app.data.prefs.PreferencesRepository
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.ExerciseProgress
import com.pimluno.app.domain.strokes.StrokeCatalog
import com.pimluno.app.feature.activities.ActivitiesScreen
import com.pimluno.app.feature.activities.ComingSoonScreen
import com.pimluno.app.feature.home.HomeScreen
import com.pimluno.app.feature.strokes.FreeDrawScreen
import com.pimluno.app.feature.strokes.StrokesHomeScreen
import com.pimluno.app.feature.strokes.TraceScreen
import kotlinx.coroutines.launch

@Composable
fun PimlunoNavHost(onToggleLanguage: () -> Unit) {
    val nav = rememberNavController()
    val appContext = LocalContext.current.applicationContext
    // DataStore es un singleton por proceso: varias instancias del repositorio comparten datos.
    val repo = remember { PreferencesRepository(appContext) }
    val scope = rememberCoroutineScope()

    NavHost(navController = nav, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onPlay = { nav.navigate(Routes.ACTIVITIES) },
                onToggleLanguage = onToggleLanguage,
            )
        }
        composable(Routes.ACTIVITIES) {
            ActivitiesScreen(
                onBack = { nav.popBackStack() },
                onOpen = { id ->
                    if (id == "strokes") nav.navigate(Routes.STROKES) else nav.navigate(Routes.activity(id))
                },
            )
        }
        composable(Routes.ACTIVITY) {
            ComingSoonScreen(onBack = { nav.popBackStack() })
        }
        composable(Routes.STROKES) {
            val progress by repo.strokeProgress.collectAsState(initial = emptyMap<String, ExerciseProgress>())
            StrokesHomeScreen(
                progress = progress,
                onBack = { nav.popBackStack() },
                onOpenTrace = { id, difficulty -> nav.navigate(Routes.trace(id, difficulty.name)) },
                onOpenFree = { nav.navigate(Routes.FREE) },
            )
        }
        composable(Routes.TRACE) { entry ->
            val exercise = StrokeCatalog.find(entry.arguments?.getString("exerciseId"))
            val difficulty = Difficulty.fromName(entry.arguments?.getString("difficulty"))
            if (exercise == null) {
                ComingSoonScreen(onBack = { nav.popBackStack() })
            } else {
                TraceScreen(
                    exercise = exercise,
                    difficulty = difficulty,
                    onFinished = { result ->
                        scope.launch {
                            repo.recordStrokeAttempt(exercise.id, difficulty, result.completed, result.mastered)
                        }
                    },
                    onBack = { nav.popBackStack() },
                )
            }
        }
        composable(Routes.FREE) {
            FreeDrawScreen(onBack = { nav.popBackStack() })
        }
    }
}
