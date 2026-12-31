import org.jetbrains.kotlin.gradle.dsl.JvmTarget

// Code shared by EternalBuilds apps. Each app includes this repo as a git submodule at kit/ and
// as the Gradle project :kit. Plugins and library versions come from the app, so every app
// builds the kit with the same versions as itself; see README for what the app must declare.

plugins {
  id("com.android.library")
  id("org.jetbrains.kotlin.plugin.compose")
}

android {
  namespace = "io.github.eternalbuilds.kit"
  compileSdk { version = release(37) }

  defaultConfig { minSdk = 29 }

  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_11
    targetCompatibility = JavaVersion.VERSION_11
  }
  kotlin { compilerOptions { jvmTarget = JvmTarget.JVM_11 } }
  buildFeatures { compose = true }
}

dependencies {
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.material3)
  implementation(libs.androidx.compose.material.icons.extended)
  implementation(libs.androidx.core.ktx)
  implementation(libs.aboutlibraries.compose.m3)
}
