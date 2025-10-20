package com.libro.app

import android.os.Bundle
import android.content.Intent
import android.util.Log
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.libro.app.ui.theme.AppTheme
import androidx.navigation.compose.rememberNavController
import com.libro.app.navigation.AppNavGraph
import dagger.hilt.android.AndroidEntryPoint
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.libro.app.analytics.setupNavigationTracking

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
  private lateinit var appUpdateManager: AppUpdateManager
  private val updateRequestCode = 1001
  
  companion object {
    private var _instance: MainActivity? = null
    val instance: MainActivity? get() = _instance
  }
  
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    _instance = this
    
    appUpdateManager = AppUpdateManagerFactory.create(this)
    appUpdateManager.registerListener(installStateUpdatedListener)
    // Check for updates as early as possible
    checkForFlexibleUpdate()
    // Draw behind system bars for immersive layout
    WindowCompat.setDecorFitsSystemWindows(window, false)
    // Hide the status bar globally (will be restored only if a screen explicitly shows it)
    WindowInsetsControllerCompat(window, window.decorView).apply {
      systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      hide(WindowInsetsCompat.Type.statusBars())
    }
    enableEdgeToEdge()
    setContent {
      AppTheme {
        val navController = rememberNavController()
        
        // Set up navigation tracking
        navController.setupNavigationTracking()
        
        AppNavGraph(navController)
      }
    }
  }
  
  fun forceCheckForUpdate() {
    checkForFlexibleUpdate()
  }
  
  fun getAppVersionInfo(): String {
    return try {
      val packageInfo = packageManager.getPackageInfo(packageName, 0)
      "Version: ${packageInfo.versionName}\nCode: ${packageInfo.versionCode}"
    } catch (e: Exception) {
      "Version: Unknown"
    }
  }
  
  override fun onStart() {
    super.onStart()
    // Resume if an update is already in progress or downloaded
    resumeOngoingUpdate()
  }

  override fun onResume() {
    super.onResume()
    // Re-apply status bar hiding when returning to app
    WindowInsetsControllerCompat(window, window.decorView).apply {
      systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
      hide(WindowInsetsCompat.Type.statusBars())
    }
  }

  override fun onDestroy() {
    super.onDestroy()
    _instance = null
    runCatching { appUpdateManager.unregisterListener(installStateUpdatedListener) }
  }

  private val installStateUpdatedListener = InstallStateUpdatedListener { state ->
    when (state.installStatus()) {
      InstallStatus.DOWNLOADED -> {
        // Silently complete the update as soon as the download finishes
        try {
          appUpdateManager.completeUpdate()
        } catch (t: Throwable) {
          Log.w("InAppUpdate", "Failed to complete update", t)
        }
      }
      else -> {
        // No-op for other states
      }
    }
  }

  

  private fun checkForFlexibleUpdate() {
    val appUpdateInfoTask = appUpdateManager.appUpdateInfo
    appUpdateInfoTask.addOnSuccessListener { info ->
      if (info.updateAvailability() == UpdateAvailability.UPDATE_AVAILABLE &&
        info.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
      ) {
        // Triggers lightweight confirmation UI, then downloads in the background
        runCatching {
          appUpdateManager.startUpdateFlowForResult(
            info,
            AppUpdateType.FLEXIBLE,
            this,
            updateRequestCode
          )
        }.onFailure { t -> Log.w("InAppUpdate", "Failed to start update flow", t) }
      }
    }
  }

  private fun resumeOngoingUpdate() {
    val appUpdateInfoTask = appUpdateManager.appUpdateInfo
    appUpdateInfoTask.addOnSuccessListener { info ->
      when {
        // If the update was already downloaded (by Play or our flow), complete it silently
        info.installStatus() == InstallStatus.DOWNLOADED -> {
          runCatching { appUpdateManager.completeUpdate() }
        }
        // If a developer-triggered flexible update is in progress, resume it
        info.updateAvailability() == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
          runCatching {
            appUpdateManager.startUpdateFlowForResult(
              info,
              AppUpdateType.FLEXIBLE,
              this,
              updateRequestCode
            )
          }.onFailure { t -> Log.w("InAppUpdate", "Failed to resume update flow", t) }
        }
      }
    }
  }

  override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
    super.onActivityResult(requestCode, resultCode, data)
    // If user canceled or it failed, we can retry later on next start
  }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
  Text(
    text = "Hello $name!",
    modifier = modifier
  )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
  AppTheme {
    Text("Preview")
  }
}