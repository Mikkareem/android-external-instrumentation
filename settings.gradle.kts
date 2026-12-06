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

// demo-library : shared Compose demo UI (com.android.library, namespace com.example.demo). One variant.
// uitest        : debug build of the demo + UIAutomator UI tests (self-instrumenting)
// releaseuitest : minified (R8) release build of the demo + UI tests
// benchmarktest : benchmark build + Macrobenchmark tests
// baselinetest  : benchmark build + Baseline Profile generator
// Each app module is standalone: no targetProjectPath, and each one depends on :demo-library.
include(":demo-library")
include(":uitest")
include(":releaseuitest")
include(":benchmarktest")
include(":baselinetest")
