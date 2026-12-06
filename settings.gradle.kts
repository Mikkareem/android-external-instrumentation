pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "android-external-instrumentation"

// app      : the Compose app under test (com.example.demo)
// uitest   : standalone UIAutomator test app (com.android.test), NOT linked via targetProjectPath
include(":app")
include(":uitest")
