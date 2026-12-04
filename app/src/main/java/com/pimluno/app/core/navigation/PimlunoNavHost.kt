package com.pimluno.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pimluno.app.R
import com.pimluno.app.core.audio.rememberSpeech
import com.pimluno.app.data.content.ContentLoader
import com.pimluno.app.data.prefs.PreferencesRepository
import com.pimluno.app.domain.learning.ContentLibrary
import com.pimluno.app.domain.learning.GlyphForm
import com.pimluno.app.domain.learning.ItemKind
import com.pimluno.app.domain.learning.PromptKind
import com.pimluno.app.domain.strokes.Difficulty
import com.pimluno.app.domain.strokes.ExerciseProgress
import com.pimluno.app.domain.strokes.StrokeCatalog
import com.pimluno.app.domain.strokes.StrokeExercise
import com.pimluno.app.feature.activities.ActivitiesScreen
import com.pimluno.app.feature.activities.ComingSoonScreen
import com.pimluno.app.feature.home.HomeScreen
import com.pimluno.app.feature.learning.FindGameScreen
import com.pimluno.app.feature.learning.LearnItemScreen
import com.pimluno.app.feature.learning.LearnMenuScreen
import com.pimluno.app.feature.learning.LoadingScreen
import com.pimluno.app.feature.strokes.FreeDrawScreen
import com.pimluno.app.feature.strokes.StrokesHomeScreen
import com.pimluno.app.feature.strokes.TraceScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun PimlunoNavHost(onToggleLanguage: () -> Unit) {
    val nav = rememberNavController()
    val appContext = LocalContext.current.applicationContext
    // DataStore es un singleton por proceso: varias instancias del repositorio comparten datos.
    val repo = remember { PreferencesRepository(appContext) }
    val scope = rememberCoroutineScope()
    val speech = rememberSpeech()
    // El contenido JSON se carga una sola vez, fuera del hilo principal.
    val library by produceState<ContentLibrary?>(initialValue = null) {
        value = withContext(Dispatchers.IO) { ContentLoader.load(appContext) }
    }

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
                    when (id) {
                        "strokes" -> nav.navigate(Routes.STROKES)
                        "letters" -> nav.navigate(Routes.learn("letters"))
                        "numbers" -> nav.navigate(Routes.learn("numbers"))
                        else -> nav.navigate(Routes.activity(id))
                    }
                },
            )
        }
        composable(Routes.ACTIVITY) {
            ComingSoonScreen(onBack = { nav.popBackStack() })
        }

        // ---- Fase 2: motor de trazos ----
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

        // ---- Fase 3: letras y numeros ----
        composable(Routes.LEARN) { entry ->
            val kind = if (entry.arguments?.getString("kind") == "numbers") ItemKind.NUMBER else ItemKind.LETTER
            val lib = library
            if (lib == null) {
                LoadingScreen()
            } else {
                val progress by repo.strokeProgress.collectAsState(initial = emptyMap<String, ExerciseProgress>())
                LearnMenuScreen(
                    kind = kind,
                    library = lib,
                    progress = progress,
                    onBack = { nav.popBackStack() },
                    onOpenItem = { item -> nav.navigate(Routes.learnItem(item.key)) },
                    onPlay = { prompt, form -> nav.navigate(Routes.find(prompt.name, form.name)) },
                )
            }
        }
        composable(Routes.LEARN_ITEM) { entry ->
            val lib = library
            val item = lib?.find(entry.arguments?.getString("key"))
            when {
                lib == null -> LoadingScreen()
                item == null -> ComingSoonScreen(onBack = { nav.popBackStack() })
                else -> {
                    val nextItem = lib.next(item)
                    val goNext: () -> Unit = {
                        if (nextItem != null) {
                            nav.navigate(Routes.learnItem(nextItem.key)) {
                                popUpTo(Routes.LEARN_ITEM) { inclusive = true }
                            }
                        }
                    }
                    LearnItemScreen(
                        item = item,
                        library = lib,
                        speech = speech,
                        onBack = { nav.popBackStack() },
                        onTrace = { d -> nav.navigate(Routes.glyphTrace(item.key, d.name)) },
                        onNext = if (nextItem != null) goNext else null,
                    )
                }
            }
        }
        composable(Routes.FIND) { entry ->
            val lib = library
            val prompt = PromptKind.entries.firstOrNull { it.name == entry.arguments?.getString("prompt") }
                ?: PromptKind.HEAR_GLYPH
            val form = GlyphForm.entries.firstOrNull { it.name == entry.arguments?.getString("form") }
                ?: GlyphForm.UPPER
            if (lib == null) {
                LoadingScreen()
            } else {
                val kind = if (form == GlyphForm.DIGIT) ItemKind.NUMBER else ItemKind.LETTER
                FindGameScreen(
                    pool = lib.byKind(kind, form),
                    prompt = prompt,
                    speech = speech,
                    onBack = { nav.popBackStack() },
                )
            }
        }
        composable(Routes.GLYPH_TRACE) { entry ->
            val lib = library
            val item = lib?.find(entry.arguments?.getString("key"))
            val difficulty = Difficulty.fromName(entry.arguments?.getString("difficulty"))
            when {
                lib == null -> LoadingScreen()
                item == null -> ComingSoonScreen(onBack = { nav.popBackStack() })
                else -> {
                    // Reutiliza el motor de la Fase 2 tal cual: un StrokeExercise por letra/numero.
                    val exercise = remember(item.key) { StrokeExercise(item.key, R.string.trace_title, item.paths) }
                    TraceScreen(
                        exercise = exercise,
                        difficulty = difficulty,
                        onFinished = { result ->
                            scope.launch {
                                repo.recordStrokeAttempt(item.key, difficulty, result.completed, result.mastered)
                            }
                        },
                        onBack = { nav.popBackStack() },
                    )
                }
            }
        }
    }
}
