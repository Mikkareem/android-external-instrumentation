// Testable app for :inprocesstest. Debug build, so MockK's agent can attach to it.
// Install: ./gradlew :inprocess-app:installDebug
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.demo.inprocess"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.example.demo.inprocess"
        minSdk = 28 // MockK's JVMTI agent needs API 28+
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":demo-library"))
}
