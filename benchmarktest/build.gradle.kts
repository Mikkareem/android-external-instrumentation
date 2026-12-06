// Macrobenchmark tests (startup + page journey). Runs on the benchmark build. Run: ./gradlew :benchmarktest:connectedBenchmarkAndroidTest
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

android {
    namespace = "com.example.demo.benchmarktest"
    compileSdk = 36

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    defaultConfig {
        applicationId = "com.example.demo.benchmarktest"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        // Emulator run (CI). Macrobenchmark normally refuses emulators and non-self-instrumenting tests.
        testInstrumentationRunnerArguments["androidx.benchmark.suppressErrors"] = "EMULATOR,NOT-SELF-INSTRUMENTING"
    }
    buildTypes {
        create("benchmark") {
            // Release-like but not debuggable, which Macrobenchmark and Baseline Profile require.
            initWith(getByName("release"))
            signingConfig = signingConfigs.getByName("debug")
            matchingFallbacks += listOf("release")
            isDebuggable = false
        }
        getByName("debug") {
            matchingFallbacks += listOf("release")
        }
    }

    // Run the androidTest suite against the benchmark build.
    testBuildType = "benchmark"
}

dependencies {
    implementation(project(":demo-library"))
    androidTestImplementation(libs.androidx.benchmark.macro.junit4)
    androidTestImplementation(libs.androidx.test.runner)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.uiautomator)
    androidTestImplementation(libs.junit)
}

kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}
