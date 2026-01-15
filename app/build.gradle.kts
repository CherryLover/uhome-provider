import com.android.build.gradle.internal.api.ApkVariantOutputImpl
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

plugins {
  alias(libs.plugins.android.application)
  alias(libs.plugins.jetbrains.kotlin.android)
  kotlin("plugin.serialization")
  // Add the Google services Gradle plugin
  id("com.google.gms.google-services")
}

fun String.runCommand(): String {
  val process = Runtime.getRuntime().exec(this)
  val bufferedReader = process.inputStream.bufferedReader()
  return try {
    val result = bufferedReader.readLine()
    println("cmd($this) -> $result")
    result
  } catch (e: Exception) {
    e.printStackTrace()
    ""
  }
}

fun currentBranch(): String {
  return "git rev-parse --abbrev-ref HEAD".runCommand()
}

fun currentCommitHash(): String {
  return "git rev-parse HEAD".runCommand().substring(0, 7)
}

fun dateTime(): String {
  val current = LocalDateTime.now()
  val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH:mm:ss")
  val formatted = current.format(formatter)
  println("Current Date and Time is: $formatted")
  return formatted
}

android {
  namespace = "com.utec.utec.pro"
  compileSdk = 35

  defaultConfig {
    applicationId = "com.utec.utec.pro"
    minSdk = 27
    targetSdk = 35
    versionCode = 6
    versionName = "1.5"

    testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    vectorDrawables {
      useSupportLibrary = true
    }

    signingConfigs {
      register("myConfig") {
        keyAlias = "key0"
        keyPassword = "3669Global@"
        storeFile = file("sign")
        storePassword = "3669Global@"
      }
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
      signingConfig = signingConfigs.getByName("myConfig")
    }
  }
  compileOptions {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
  }
  kotlinOptions {
    jvmTarget = "1.8"
  }
  buildFeatures {
    compose = true
  }
  composeOptions {
    kotlinCompilerExtensionVersion = "1.5.1"
  }
  packaging {
    resources {
      excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
  }

  applicationVariants.all {
    this.outputs.map {
      it as ApkVariantOutputImpl
    }.all {
      it.outputFileName = "up-${it.baseName}-${defaultConfig.versionCode}-${defaultConfig.versionName}-${currentBranch()}-${currentCommitHash()}-${dateTime()}.apk"
      false
    }
  }
}

dependencies {

  implementation(libs.androidx.core.ktx)
  implementation(libs.androidx.lifecycle.runtime.ktx)
  implementation(libs.androidx.activity.compose)
  implementation(platform(libs.androidx.compose.bom))
  implementation(libs.androidx.ui)
  implementation(libs.androidx.ui.graphics)
  implementation(libs.androidx.ui.tooling.preview)
  implementation(libs.androidx.material3)
  testImplementation(libs.junit)
  androidTestImplementation(libs.androidx.junit)
  androidTestImplementation(libs.androidx.espresso.core)
  androidTestImplementation(platform(libs.androidx.compose.bom))
  androidTestImplementation(libs.androidx.ui.test.junit4)
  debugImplementation(libs.androidx.ui.tooling)
  debugImplementation(libs.androidx.ui.test.manifest)

  // gson
  implementation("com.google.code.gson:gson:2.10.1")

  val nav_version = "2.7.7"
  // Kotlin
  implementation("androidx.navigation:navigation-fragment-ktx:$nav_version")
  implementation("androidx.navigation:navigation-ui-ktx:$nav_version")
  // Feature module Support
  implementation("androidx.navigation:navigation-dynamic-features-fragment:$nav_version")
  // Testing Navigation
  androidTestImplementation("androidx.navigation:navigation-testing:$nav_version")
  // Jetpack Compose Integration
  implementation("androidx.navigation:navigation-compose:$nav_version")

  // Ktor Client
  val ktor_version = "2.3.7"
  implementation("io.ktor:ktor-client-android:$ktor_version")
  implementation("io.ktor:ktor-client-content-negotiation:$ktor_version")
  implementation("io.ktor:ktor-serialization-kotlinx-json:$ktor_version")
  implementation("io.ktor:ktor-client-logging:$ktor_version")

  // Kotlin Serialization
  implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")

  // Import the Firebase BoM
  implementation(platform("com.google.firebase:firebase-bom:34.7.0"))
  // When using the BoM, don't specify versions in Firebase dependencies
  implementation("com.google.firebase:firebase-messaging-ktx:24.1.0")
  // Add the dependencies for any other desired Firebase products
  // https://firebase.google.com/docs/android/setup#available-libraries

  // Kotlin Coroutines Play Services (用于 Firebase Task 转 Coroutine)
  implementation("org.jetbrains.kotlinx:kotlinx-coroutines-play-services:1.7.3")
}