package com.humantype.keyboard.navigation

import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.humantype.keyboard.core.KeyboardStatus
import com.humantype.keyboard.ui.about.AboutScreen
import com.humantype.keyboard.ui.home.HomeScreen
import com.humantype.keyboard.ui.settings.SettingsScreen

@Composable
fun HumanTypeNavHost(
    keyboardStatus: KeyboardStatus,
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
) {
    NavHost(
        navController = navController,
        startDestination = Destination.startDestination.route,
        modifier = modifier,
        // The brief asks for no unnecessary animation, so screen changes are instant.
        enterTransition = { EnterTransition.None },
        exitTransition = { ExitTransition.None },
        popEnterTransition = { EnterTransition.None },
        popExitTransition = { ExitTransition.None },
    ) {
        composable(Destination.Home.route) {
            HomeScreen(
                keyboardStatus = keyboardStatus,
                onOpenSettings = { navController.navigateTo(Destination.Settings) },
            )
        }
        composable(Destination.Settings.route) {
            SettingsScreen(
                keyboardStatus = keyboardStatus,
                onNavigateBack = { navController.navigateUp() },
                onOpenAbout = { navController.navigateTo(Destination.About) },
            )
        }
        composable(Destination.About.route) {
            AboutScreen(
                onNavigateBack = { navController.navigateUp() },
            )
        }
    }
}

private fun NavHostController.navigateTo(destination: Destination) {
    navigate(destination.route) { launchSingleTop = true }
}
