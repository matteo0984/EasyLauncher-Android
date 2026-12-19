import java.util.Properties

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.compose.compiler)
  alias(libs.plugins.kotlin.serialization)
}

val localProps = Properties().apply {
  val f = rootProject.file("local.properties")
  if (f.isFile) f.inputStream().use { load(it) }
}
val ssDevId = (localProps.getProperty("ss.devId") ?: System.getenv("SS_DEV_ID") ?: "").replace("\"", "\\\"")
val ssDevPassword = (localProps.getProperty("ss.devPassword") ?: System.getenv("SS_DEV_PASSWORD") ?: "").replace("\"", "\\\"")
val releaseStoreFilePath = localProps.getProperty("release.storeFile") ?: System.getenv("RELEASE_STORE_FILE") ?: ""
val releaseStorePassword = localProps.getProperty("release.storePassword") ?: System.getenv("RELEASE_STORE_PASSWORD") ?: ""
val releaseKeyAlias = localProps.getProperty("release.keyAlias") ?: System.getenv("RELEASE_KEY_ALIAS") ?: ""
val releaseKeyPassword = localProps.getProperty("release.keyPassword") ?: System.getenv("RELEASE_KEY_PASSWORD") ?: ""
val hasReleaseSigning = releaseStoreFilePath.isNotBlank() &&
  rootProject.file(releaseStoreFilePath).isFile &&
  releaseStorePassword.isNotBlank() &&
  releaseKeyAlias.isNotBlank() &&
  releaseKeyPassword.isNotBlank()

android {
  namespace = "com.easylauncher.android"
  compileSdk = 36
  defaultConfig {
    applicationId = "com.easylauncher.android"
    minSdk = 26
    targetSdk = 36
    versionCode = 6
    versionName = "1.5"
    buildConfigField("String", "SS_DEV_ID", "\"$ssDevId\"")
    buildConfigField("String", "SS_DEV_PASSWORD", "\"$ssDevPassword\"")
  }

  signingConfigs {
    if (hasReleaseSigning) {
      create("release") {
        storeFile = rootProject.file(releaseStoreFilePath)
        storePassword = releaseStorePassword
        keyAlias = releaseKeyAlias
        keyPassword = releaseKeyPassword
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = true
      isShrinkResources = true
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      if (hasReleaseSigning) {
        signingConfig = signingConfigs.getByName("release")
      }
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
  }
  buildFeatures {
    compose = true
    aidl = false
    buildConfig = true
    shaders = false
  }

  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }
}

val copyEasyLauncherDebugApk = tasks.register("copyEasyLauncherDebugApk") {
  val srcFile = layout.buildDirectory.file("outputs/apk/debug/app-debug.apk")
  val dstFile = layout.buildDirectory.file("outputs/apk/debug/EasyLauncher.apk")
  inputs.file(srcFile)
  outputs.file(dstFile)
  mustRunAfter("packageDebug", "createDebugApkListingFileRedirect")
  doLast {
    srcFile.get().asFile.copyTo(dstFile.get().asFile, overwrite = true)
  }
}

tasks.matching { it.name == "assembleDebug" }.configureEach {
  finalizedBy(copyEasyLauncherDebugApk)
}

val copyEasyLauncherReleaseApk = tasks.register("copyEasyLauncherReleaseApk") {
  val srcFile = layout.buildDirectory.file("outputs/apk/release/app-release.apk")
  val dstFile = layout.buildDirectory.file("outputs/apk/release/EasyLauncher-release.apk")
  inputs.file(srcFile)
  outputs.file(dstFile)
  mustRunAfter("packageRelease", "createReleaseApkListingFileRedirect")
  doLast {
    val src = srcFile.get().asFile
    if (src.isFile) {
      src.copyTo(dstFile.get().asFile, overwrite = true)
    }
  }
}

tasks.matching { it.name == "assembleRelease" }.configureEach {
  finalizedBy(copyEasyLauncherReleaseApk)
}

kotlin {
  jvmToolchain(17)
}

dependencies {
  val composeBom = platform(libs.androidx.compose.bom)
  implementation(composeBom)
  androidTestImplementation(composeBom)

  // Core Android dependencies
  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)

  // Arch Components
  implementation(libs.androidx.lifecycle.runtime.compose)
  implementation(libs.androidx.lifecycle.viewmodel.compose)

  // Compose
  implementation(libs.androidx.compose.ui)
  implementation(libs.androidx.compose.ui.tooling.preview)
  implementation(libs.androidx.compose.material3)
  implementation("androidx.compose.material:material-icons-extended")
  // Tooling
  debugImplementation(libs.androidx.compose.ui.tooling)
  // Instrumented tests
  androidTestImplementation(libs.androidx.compose.ui.test.junit4)
  debugImplementation(libs.androidx.compose.ui.test.manifest)

  // Local tests: jUnit, coroutines, Android runner
  testImplementation(libs.junit)
  testImplementation(libs.kotlinx.coroutines.test)

  // Instrumented tests: jUnit rules and runners
  androidTestImplementation(libs.androidx.test.core)
  androidTestImplementation(libs.androidx.test.ext.junit)
  androidTestImplementation(libs.androidx.test.runner)
  androidTestImplementation(libs.androidx.test.espresso.core)

  // Navigation
  implementation(libs.androidx.navigation3.ui)
  implementation(libs.androidx.navigation3.runtime)
  implementation(libs.androidx.lifecycle.viewmodel.navigation3)

  // Video preview playback
  implementation(libs.androidx.media3.exoplayer)
  implementation(libs.androidx.media3.ui)
  implementation(libs.nextlib.media3ext)
}
