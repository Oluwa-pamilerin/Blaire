package com.libro.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.navArgument
import com.libro.app.ui.splash.SplashScreen
import com.libro.app.ui.voice.VoicebookDetailsScreen

@Composable
fun AppNavGraph(navController: NavHostController) {
  NavHost(
    navController = navController,
    startDestination = Screen.Splash.route
  ) {
    composable(Screen.Splash.route) {
      SplashScreen(onNavigate = { route ->
        navController.navigate(route) {
          popUpTo(Screen.Splash.route) { inclusive = true }
        }
      })
    }

    authNavGraph(navController)
    mainNavGraph(navController)

    // Standalone (placeholders)
    composable(Screen.Profile.route) {}
    composable(Screen.Settings.route) {}
    composable(Screen.BookDetails.route) {}

    // Voicebook details screen (standalone, no bottom bar)
    composable(
      route = Screen.VoicebookDetails.route + "/{bookUuid}",
      arguments = listOf(navArgument("bookUuid") { defaultValue = "" })
    ) { backStackEntry ->
      val bookUuid = backStackEntry.arguments?.getString("bookUuid").orEmpty()
      VoicebookDetailsScreen(bookUuid = bookUuid, onBack = { navController.popBackStack() })
    }
  }
}


