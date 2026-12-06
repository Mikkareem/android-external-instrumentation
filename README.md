# android-external-instrumentation

Two independent Android apps in one Gradle build:

| Module   | Application ID    | What it is |
|----------|-------------------|------------|
| `app`    | `com.example.demo` | Simple Jetpack Compose app with 3 pages (Home, Form, Todo) and interactive components. Each interactive element has a `testTag`. |
| `uitest` | `com.android.test` | Standalone UIAutomator test app. **Not** a `com.android.test` module and has **no** `targetProjectPath`. It finds and drives `com.example.demo` at runtime by package name. |

Because the test app is not linked to the app at build time, each one is built and installed on its own. The test app targets the app through the device, not through Gradle.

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

The test run fails with a clear message if `com.example.demo` is not installed.

## How the UIAutomator tests work

- `DemoAppUiTest` runs under `AndroidJUnitRunner` in the `com.android.test` process.
- Before each test it force-stops `com.example.demo`, then launches it with `getLaunchIntentForPackage`.
- Elements are found by `testTag`. Compose exposes them as resource IDs because the root sets `testTagsAsResourceId = true`.
- `uitest/src/main/AndroidManifest.xml` declares a `<queries>` entry for `com.example.demo`. This is required on Android 11+ so the test app can see and launch the app.
