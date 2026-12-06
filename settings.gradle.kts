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

// demo-library : shared Compose demo UI, a Kotlin Multiplatform Android library (single variant)
//
// Testable apps: each depends on :demo-library and is built and installed on its own.
// debugui-app   : debug build              -> tested by :uitest
// releaseui-app : minified (R8) release    -> tested by :releaseuitest
// benchmark-app : minified release         -> measured by :benchmarktest
// baseline-app  : minified release         -> profiled by :baselinetest
//
// inprocess-app : debug build, tested *inside its own process* by :inprocesstest
//
// Test apps: standalone (no targetProjectPath, no dependency on the library or the apps above).
// Each one finds and drives its testable app at runtime by package name.
include(":demo-library")
include(":debugui-app")
include(":releaseui-app")
include(":benchmark-app")
include(":baseline-app")
include(":inprocess-app")
include(":uitest")
include(":releaseuitest")
include(":benchmarktest")
include(":baselinetest")
include(":inprocesstest")
