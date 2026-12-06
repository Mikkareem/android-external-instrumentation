// Testable app for :uitest. Debug build. Install: ./gradlew :debugui-app:installDebug
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.demo.debugui"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.example.demo.debugui"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation(project(":demo-library"))
}
