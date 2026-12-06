// In-process test app for :inprocess-app. The tests live in src/main, because this APK *is* the
// instrumentation APK: its manifest declares <instrumentation targetPackage="...inprocess">, so
// `am instrument` runs the tests inside the app's process. That is what allows Compose test rules,
// MockK and direct access to app classes.
//
// There is no targetProjectPath. The library is a compile-time-only dependency (not packaged), so
// the tests can reference its classes; at runtime they resolve from the app's process.
// Run: ./gradlew :inprocess-app:installDebug :inprocesstest:installDebug, then
//   adb shell am instrument -w -e package com.example.demo.inprocesstest \
//     com.example.demo.inprocesstest/androidx.test.runner.AndroidJUnitRunner
plugins {
    alias(libs.plugins.android.application)
}

android {
    namespace = "com.example.demo.inprocesstest"
    compileSdk {
        version = release(37) { minorApiLevel = 1 }
    }

    defaultConfig {
        applicationId = "com.example.demo.inprocesstest"
        minSdk = 28 // MockK's JVMTI agent needs API 28+
        targetSdk = 37
        versionCode = 1
        versionName = "1.0"
    }

    packaging {
        jniLibs {
            // MockK's agent library is loaded from disk, so keep native libraries extracted.
            useLegacyPackaging = true
        }
    }
}

dependencies {
    compileOnly(project(":demo-library"))

    implementation(libs.androidx.test.runner)
    implementation(libs.androidx.test.ext.junit)
    implementation(libs.junit)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.compose.ui.test.junit4)
    implementation(libs.mockk.android)
}
