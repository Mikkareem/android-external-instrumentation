// UI tests for :releaseui-app (minified). Run: ./gradlew :releaseuitest:connectedDebugAndroidTest
// Standalone test app: no targetProjectPath and no dependency on the library or on the app it tests.
// It finds and drives the app under test at runtime by package name.
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.demo.releaseuitest"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.example.demo.releaseuitest"
        minSdk = 24
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
}

dependencies {
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.junit)
}
