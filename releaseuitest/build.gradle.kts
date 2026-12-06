// Release UI tests. Runs on the minified release build. Run: ./gradlew :releaseuitest:connectedReleaseAndroidTest
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.demo.releaseuitest"
    compileSdk = 36

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        applicationId = "com.example.demo.releaseuitest"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        testProguardFiles("proguard-test-rules.pro")
    }

    buildTypes {
        release {
            // Minified + resource-shrunk, so the tests cover the shipping configuration.
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Debug key so installRelease works without a keystore. Do not distribute.
            signingConfig = signingConfigs.getByName("debug")
        }
        getByName("debug") {
            matchingFallbacks += listOf("release")
        }
    }

    // Run the androidTest suite against the release build, not debug.
    testBuildType = "release"

}

dependencies {
    implementation(project(":demo-library"))
    androidTestImplementation(libs.androidx.test.runner)
    // AndroidJUnitRunner loads androidx.tracing.Trace. Declare it so R8 keeps it in the minified test APK.
    androidTestImplementation("androidx.tracing:tracing:1.2.0")
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.junit)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}
