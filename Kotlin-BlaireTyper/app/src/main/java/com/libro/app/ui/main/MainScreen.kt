package com.libro.app.ui.main

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.automirrored.filled.LibraryBooks
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.libro.app.navigation.Screen

@Composable
fun MainScreen(onNavigate: (String) -> Unit) {
  val innerNavController = rememberNavController()
  
  val items = listOf(
    BottomNavItem("Home", Screen.Home.route, Icons.Default.Home),
    BottomNavItem("Library", Screen.Library.route, Icons.AutoMirrored.Filled.LibraryBooks),
    BottomNavItem("VoiceBook", Screen.VoiceBook.route, Icons.Default.Mic),
    BottomNavItem("Social", Screen.Social.route, Icons.Default.People)
  )
  
  Scaffold(
    bottomBar = {
      NavigationBar {
        val navBackStackEntry by innerNavController.currentBackStackEntryAsState()
        val currentDestination = navBackStackEntry?.destination
        
        items.forEach { item ->
          NavigationBarItem(
            icon = { Icon(item.icon, contentDescription = item.label) },
            label = { Text(item.label) },
            selected = currentDestination?.hierarchy?.any { it.route == item.route } == true,
            onClick = {
              innerNavController.navigate(item.route) {
                popUpTo(innerNavController.graph.findStartDestination().id) {
                  saveState = true
                }
                launchSingleTop = true
                restoreState = true
              }
            }
          )
        }
      }
    }
  ) { innerPadding ->
    NavHost(
      navController = innerNavController,
      startDestination = Screen.Home.route,
      modifier = Modifier.padding(innerPadding)
    ) {
      composable(Screen.Home.route) { HomeScreen(onNavigate = onNavigate) }
      composable(Screen.VoiceBook.route) { 
        VoiceBookScreen(
          onOpenVoicebook = { bookUuid ->
            onNavigate(Screen.VoicebookDetails.route + "/" + bookUuid)
          }
        )
      }
      composable(Screen.Library.route) { LibraryBooksScreen() }
      composable(Screen.Social.route) { SocialScreen() }
    }
  }
}

data class BottomNavItem(
    val label: String,
    val route: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)


