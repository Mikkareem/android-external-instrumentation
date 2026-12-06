# android-external-instrumentation

| Module            | Application ID / namespace       | What it is |
|-------------------|----------------------------------|------------|
| `app`             | `com.example.demo`              | Simple Jetpack Compose app with 3 pages (Home, Form, Todo) and interactive components. Each interactive element has a `testTag`. Has a `benchmark` build type (release-like, not debuggable). |
| `uitest`          | `com.android.test`              | Standalone UIAutomator test app. Has **no** `targetProjectPath`. It finds and drives `com.example.demo` at runtime by package name. |
| `macrobenchmark`  | `com.example.demo.macrobenchmark` | Macrobenchmark tests (cold startup with and without a baseline profile, plus a page journey for frame timing). Linked to `:app` with `targetProjectPath = ":app"`. |
| `baselineprofile` | `com.example.demo.baselineprofile` | Baseline Profile producer. Runs the user journeys and generates the profile that `:app` ships. Linked to `:app` with `targetProjectPath = ":app"`. |

`uitest` is not linked to the app at build time, so it is built and installed on its own. The test app targets the app through the device, not through Gradle.

`macrobenchmark` and `baselineprofile` are linked to `:app` on purpose. Gradle requires `targetProjectPath` for `com.android.test` modules, and the baseline profile plugin uses that link to build the app's `benchmark` variant and to put the generated profile into the APK.

## Pages in `com.example.demo`

- **Home**: counter with `+`, `-`, and `Reset`, plus a "Show tip" switch.
- **Form**: name text field, agreement checkbox, and Submit. Validates input and shows a result.
- **Todo**: add and delete tasks. The list persists across tab switches.

## Run

Requires JDK 17+ and the Android SDK (platform 36, build-tools installed by AGP). Connect a device or start an emulator first.

```bash
# 1. Install the app under test
./gradlew :app:installDebug

# 2. Build and run the UIAutomator tests (installs com.android.test and runs it on the device)
./gradlew :uitest:connectedDebugAndroidTest
```

### Baseline Profile and Macrobenchmark

Run these on a connected device or emulator (API 28+ for baseline profile generation).

```bash
# Generate the baseline profile. The result is written into the app's build and shipped in its APK.
./gradlew :app:generateBaselineProfile

# Run the macrobenchmarks against the benchmark build of the app (startup and page journey).
./gradlew :macrobenchmark:connectedBenchmarkAndroidTest
```

Benchmark results are printed in the test output and written under `macrobenchmark/build/outputs/`. Benchmarks need a non-debuggable app build, which is why they use the `benchmark` variant and not `debug`.

The test run fails with a clear message if `com.example.demo` is not installed.

## How the UIAutomator tests work

- `DemoAppUiTest` runs under `AndroidJUnitRunner` in the `com.android.test` process.
- Before each test it force-stops `com.example.demo`, then launches it with `getLaunchIntentForPackage`.
- Elements are found by `testTag`. Compose exposes them as resource IDs because the root sets `testTagsAsResourceId = true`.
- `uitest/src/main/AndroidManifest.xml` declares a `<queries>` entry for `com.example.demo`. This is required on Android 11+ so the test app can see and launch the app.
