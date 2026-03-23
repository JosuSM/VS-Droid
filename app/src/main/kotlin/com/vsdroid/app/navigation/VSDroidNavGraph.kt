package com.vsdroid.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.vsdroid.app.ui.screens.CustomLanguageBuilderScreen
import com.vsdroid.app.ui.screens.EditorScreen
import com.vsdroid.app.ui.screens.OnboardingScreen
import com.vsdroid.app.ui.screens.SetupGuideScreen
import com.vsdroid.app.ui.screens.SettingsScreen
import com.vsdroid.app.ui.screens.SplashScreen
import com.vsdroid.app.ui.screens.WelcomeScreen

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Onboarding : Screen("onboarding")
    data object Welcome  : Screen("welcome")
    data object Editor   : Screen("editor")
    data object Settings : Screen("settings")
    data object SetupGuide : Screen("setup_guide")
    data object CustomLanguageBuilder : Screen("custom_language_builder")
}

@Composable
fun VSDroidNavGraph(
    navController: NavHostController = rememberNavController(),
    showOnboarding: Boolean = false,
) {
    NavHost(
        navController    = navController,
        startDestination = if (showOnboarding) Screen.Onboarding.route else Screen.Welcome.route,
    ) {
        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                onComplete = { navController.navigate(Screen.Welcome.route) { popUpTo(Screen.Onboarding.route) { inclusive = true } } },
            )
        }

        composable(Screen.Welcome.route) {
            WelcomeScreen(
                onOpenEditor   = { navController.navigate(Screen.Editor.route) },
                onOpenSettings = { navController.navigate(Screen.Settings.route) },
                onNewFile      = { ext -> navController.navigate("${Screen.Editor.route}?ext=$ext") },
            )
        }

        composable(
            route     = "${Screen.Editor.route}?ext={ext}",
            arguments = listOf(navArgument("ext") { type = NavType.StringType; defaultValue = "" }),
        ) { backStackEntry ->
            EditorScreen(
                initialExtension = backStackEntry.arguments?.getString("ext") ?: "",
                onOpenSettings   = { navController.navigate(Screen.Settings.route) },
                onOpenSetupGuide = { navController.navigate(Screen.SetupGuide.route) },
                onBack           = { navController.popBackStack() },
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onSetupGuide = { navController.navigate(Screen.SetupGuide.route) },
                onCustomLanguageBuilder = { navController.navigate(Screen.CustomLanguageBuilder.route) },
            )
        }

        composable(Screen.SetupGuide.route) {
            SetupGuideScreen(
                onBack = { navController.popBackStack() },
            )
        }

        composable(Screen.CustomLanguageBuilder.route) {
            CustomLanguageBuilderScreen(
                onBack = { navController.popBackStack() },
            )
        }
    }
}

