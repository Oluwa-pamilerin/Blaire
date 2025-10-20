package com.libro.app.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.libro.app.ui.main.MainScreen

fun NavGraphBuilder.mainNavGraph(navController: NavController) {
  composable(Screen.MainRoot.route) {
    MainScreen(onNavigate = { route -> navController.navigate(route) })
  }
}


