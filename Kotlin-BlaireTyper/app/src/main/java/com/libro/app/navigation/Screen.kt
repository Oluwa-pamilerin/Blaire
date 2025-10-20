package com.libro.app.navigation

sealed class Screen(val route: String) {
  data object Splash : Screen("splash")

  // Auth graph
  data object AuthRoot : Screen("auth")
  data object Login : Screen("auth/login")
  data object Register : Screen("auth/register")
  data object Forgot : Screen("auth/forgot")

  // Main graph
  data object MainRoot : Screen("main")
  data object Home : Screen("main/home")
  data object Library : Screen("main/library")
  data object VoiceBook : Screen("main/voicebook")
  data object Social : Screen("main/social")

  // Standalone
  data object BookDetails : Screen("book/details")
  data object VoicebookDetails : Screen("voicebook/details")
  data object Profile : Screen("profile")
  data object Settings : Screen("settings")
}


