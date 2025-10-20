plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.kotlin.android)
  alias(libs.plugins.kotlin.compose)
  alias(libs.plugins.hilt.android)
  alias(libs.plugins.ksp)
  id("com.google.gms.google-services")
  id("com.google.firebase.crashlytics")
}
fun buildTimeStamp() = System.currentTimeMillis()

android {
  namespace = "com.libro.app"
  compileSdk = 36

  defaultConfig {
  applicationId = "com.libro.app"
    minSdk = 24
    targetSdk = 36
    versionCode = 5
    versionName = "1.0 (Build: " + buildTimeStamp() + ")"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  kotlinOptions {
    jvmTarget = "11"
  }
  buildFeatures {
    compose = true
  }
}

dependencies {

  implementation(libs.androidx.core.ktx)
  implementation("androidx.appcompat:appcompat:1.6.1")
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.graphics)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  // Navigation
  implementation(libs.androidx.navigation.compose)
  // Images (Coil)
  implementation("io.coil-kt:coil-compose:2.6.0")
  // Retrofit + OkHttp + Moshi
  implementation(libs.retrofit)
  implementation(libs.retrofit.converter.moshi)
  implementation(libs.okhttp.logging)
  implementation(libs.moshi.kotlin)
  // Coroutines
  implementation(libs.coroutines.core)
  implementation(libs.coroutines.android)
  // DataStore
  implementation(libs.datastore.preferences)
  // Hilt
  implementation(libs.hilt.android)
  ksp(libs.hilt.compiler)
  implementation(libs.hilt.navigation.compose)
  testImplementation(libs.junit)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.tooling)
  debugImplementation(libs.androidx.compose.ui.test.manifest)
  //pdf
  implementation(project(":mupdf-lib"))
  // Lottie for loading animations
  implementation("com.airbnb.android:lottie:6.3.0")
  implementation("com.airbnb.android:lottie-compose:6.3.0")
  // Play In-App Updates
  implementation("com.google.android.play:app-update-ktx:2.1.0")
  // DocumentFile (Storage Access Framework)
  implementation("androidx.documentfile:documentfile:1.0.1")
  
  // Firebase Analytics and Crashlytics for session tracking and analytics
  implementation(platform("com.google.firebase:firebase-bom:32.7.0"))
  implementation("com.google.firebase:firebase-analytics-ktx")
  implementation("com.google.firebase:firebase-crashlytics-ktx")
  
  // JSON serialization for session data
  implementation("com.google.code.gson:gson:2.10.1")
}