// Shared Compose demo UI (namespace com.example.demo).
// Kotlin Multiplatform Android library: one variant only, so it does not care whether the app that
// consumes it is a debug or a release build. Minification is decided by the consuming app.
plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.android.kotlin.multiplatform.library)
    alias(libs.plugins.kotlin.compose)
}

kotlin {
    androidLibrary {
        namespace = "com.example.demo"
        compileSdk {
            version = release(37) { minorApiLevel = 1 }
        }
        minSdk = 24
    }

    sourceSets {
        androidMain.dependencies {
            implementation(libs.androidx.core.ktx)
            implementation(libs.androidx.activity.compose)
            implementation(project.dependencies.platform(libs.androidx.compose.bom))
            implementation(libs.androidx.ui)
            implementation(libs.androidx.ui.tooling.preview)
            implementation(libs.androidx.material3)
            implementation(libs.androidx.material.icons.core)
        }
    }
}
