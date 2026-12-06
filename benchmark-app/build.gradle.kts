// Testable app for :benchmarktest. Minified, non-debuggable, profileable. Install: ./gradlew :benchmark-app:installRelease
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.demo.benchmark"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.example.demo.benchmark"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            // Minified and resource-shrunk (R8). Signed with the debug key so `installRelease`
            // works without a keystore. Do not distribute this build.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("debug")
        }
    }
}

dependencies {
    implementation(project(":demo-library"))
}
