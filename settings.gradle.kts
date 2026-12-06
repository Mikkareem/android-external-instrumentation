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
// uitest           : standalone UIAutomator test app (com.android.test), NOT linked via targetProjectPath
// macrobenchmark   : standalone Macrobenchmark test app (com.android.application), NOT linked via targetProjectPath
// baselineprofile  : standalone Baseline Profile generator app (com.android.application), NOT linked via targetProjectPath
// release-ui-test : standalone UI test app for the minified RELEASE build of :app, NOT linked via targetProjectPath
include(":app")
include(":uitest")
include(":macrobenchmark")
include(":baselineprofile")
include(":release-ui-test")
