signingConfigs {
  create("release") {
    val keystorePath = System.getenv("KEYSTORE_PATH")
    if (!keystorePath.isNullOrBlank()) {
      storeFile = file(keystorePath)
      storePassword = System.getenv("KEYSTORE_PASSWORD")
      keyAlias = System.getenv("KEY_ALIAS")
      keyPassword = System.getenv("KEY_PASSWORD")
    }
  }
  create("debugConfig") {
    storeFile = file("${rootDir}/debug.keystore")
    storePassword = "android"
    keyAlias = "androiddebugkey"
    keyPassword = "android"
  }
}

buildTypes {
  release {
    isCrunchPngs = false
    isMinifyEnabled = true
    isShrinkResources = true
    proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
    if (!System.getenv("KEYSTORE_PATH").isNullOrBlank()) {
      signingConfig = signingConfigs.getByName("release")
    }
  }
  debug {
    signingConfig = signingConfigs.getByName("debugConfig")
  }
}
