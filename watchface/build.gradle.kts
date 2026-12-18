plugins {
  alias(libs.plugins.android.application)
}

android {
  namespace = "com.aistudio.chronopulse.watchface"
  compileSdk { version = release(37) { minorApiLevel = 0 } }

  defaultConfig {
    applicationId = "com.aistudio.chronopulse.ykwmrz.watchface"
    // Wear OS 6 (API 36) Watch Face Format v4 standalone resource-only package
    minSdk = 36
    targetSdk = 36
    versionCode = 1
    versionName = "1.0"
  }

  signingConfigs {
    create("debugConfig") {
      storeFile = file("${rootDir}/debug.keystore")
      storePassword = "android"
      keyAlias = "androiddebugkey"
      keyPassword = "android"
    }
  }

  buildTypes {
    release {
      isMinifyEnabled = false
      isShrinkResources = false
    }
    debug {
      signingConfig = signingConfigs.getByName("debugConfig")
    }
  }
}
