package com.pimluno.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.pimluno.app.feature.activities.ActivitiesScreen
import com.pimluno.app.feature.activities.ComingSoonScreen
import com.pimluno.app.feature.home.HomeScreen

@Composable
fun PimlunoNavHost(onToggleLanguage: () -> Unit) {
    val nav = rememberNavController()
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
                onOpen = { id -> nav.navigate(Routes.activity(id)) },
            )
        }
        composable(Routes.ACTIVITY) {
            ComingSoonScreen(onBack = { nav.popBackStack() })
        }
    }
}
