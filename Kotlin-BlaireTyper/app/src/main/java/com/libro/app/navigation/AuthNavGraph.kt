package com.libro.app.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import androidx.navigation.navigation
import com.libro.app.ui.auth.ForgotPasswordScreen
import com.libro.app.ui.auth.LoginScreen
import com.libro.app.ui.auth.RegisterScreen

fun NavGraphBuilder.authNavGraph(navController: NavController) {
  navigation(startDestination = Screen.Login.route, route = Screen.AuthRoot.route) {
    composable(Screen.Login.route) {
      LoginScreen(onNavigate = { route -> navController.navigate(route) })
    }
    composable(Screen.Register.route) {
      RegisterScreen(onNavigate = { route -> navController.navigate(route) })
    }
    composable(Screen.Forgot.route) {
      ForgotPasswordScreen(onNavigate = { route -> navController.navigate(route) })
    }
  }
}


