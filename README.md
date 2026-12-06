# android-external-instrumentation

| Module            | Application ID                    | What it is |
|-------------------|-----------------------------------|------------|
| `app`             | `com.example.demo`                | Simple Jetpack Compose app with 3 pages (Home, Form, Todo) and interactive components. Each interactive element has a `testTag`. Has a `benchmark` build type (release-like, not debuggable). |
| `uitest`          | `com.android.test`                | Standalone UIAutomator test app. Has **no** `targetProjectPath`. Drives `com.example.demo` by package name at runtime. |
| `macrobenchmark`  | `com.example.demo.macrobenchmark` | Standalone Macrobenchmark test app. Has **no** `targetProjectPath`. Measures cold startup (with and without a baseline profile) and a page journey. |
| `baselineprofile` | `com.example.demo.baselineprofile`| Standalone Baseline Profile generator app. Has **no** `targetProjectPath`. Runs the user journeys and writes a profile you copy into `app`. |
| `release-ui-test` | `com.example.demo.releaseuitest` | Standalone UI test app for the **release** build of `app` (minified and resource-shrunk with R8). Has **no** `targetProjectPath`. Runs the same journeys as `uitest`, plus a check that the installed app is not debuggable. |

Nothing is linked at build time. Each module is built and installed on its own, and each one reaches `com.example.demo` through the device by package name. The trade-off: Gradle does not keep the modules in sync, and you move the baseline profile between them by hand (see below).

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
# 1. Install the benchmark build of the app under test (non-debuggable, required for benchmarks)
./gradlew :app:installBenchmark

# 2. Generate the baseline profile
./gradlew :baselineprofile:connectedDebugAndroidTest

# 3. Pull the generated profile off the device. The test output names the exact device path.
#    Then copy it into the app so it is compiled into the release-like build:
adb pull <device path printed by step 2> app/src/main/baselineProfiles/baseline-prof.txt
./gradlew :app:installBenchmark

# 4. Run the macrobenchmarks against the benchmark build of the app
./gradlew :macrobenchmark:connectedDebugAndroidTest
```

`CompilationMode.Partial(BaselineProfileMode.Require)` fails if the profile is not installed, so run step 3 before step 4. Results print in the test output.

### Release UI tests (minified build)

The `app` release build is minified and resource-shrunk, and it is signed with the debug key so it installs without a keystore. Do not distribute it.

```bash
./gradlew :app:installRelease
./gradlew :release-ui-test:connectedDebugAndroidTest
```

The `benchmark` build type inherits from `release`, so it is minified too.

## How the UIAutomator tests work

- `DemoAppUiTest` runs under `AndroidJUnitRunner` in the `com.android.test` process.
- Before each test it force-stops `com.example.demo`, then launches it with `getLaunchIntentForPackage`.
- Elements are found by `testTag`. Compose exposes them as resource IDs because the root sets `testTagsAsResourceId = true`.
- `uitest/src/main/AndroidManifest.xml` declares a `<queries>` entry for `com.example.demo`. This is required on Android 11+ so the test app can see and launch the app.
