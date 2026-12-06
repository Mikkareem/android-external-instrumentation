# android-external-instrumentation

One shared Compose demo UI, packaged as four **testable apps**. Each testable app is tested by its own **standalone test app**.

```
demo-library  (Kotlin Multiplatform Android library, single variant)
   ^
   |  depends on
debugui-app   releaseui-app   benchmark-app   baseline-app        <- testable apps
   ^              ^               ^               ^
   |  found and driven at runtime by package name (no Gradle link)
uitest        releaseuitest   benchmarktest   baselinetest        <- standalone test apps
```

| Module          | Application ID                   | What it is |
|-----------------|----------------------------------|------------|
| `demo-library`  | namespace `com.example.demo`     | The Compose demo (Home, Form, Todo) and its launcher activity. A Kotlin Multiplatform Android library with one variant, so debug and release apps consume the same thing. |
| `debugui-app`   | `com.example.demo.debugui`       | Debug build of the demo. |
| `releaseui-app` | `com.example.demo.releaseui`     | Minified (R8) and resource-shrunk release build. |
| `benchmark-app` | `com.example.demo.benchmark`     | Minified, non-debuggable, profileable release build for Macrobenchmark. |
| `baseline-app`  | `com.example.demo.baseline`      | Minified, non-debuggable, profileable release build for Baseline Profile generation. |
| `uitest`        | `com.example.demo.uitest`        | UIAutomator UI tests against `debugui-app`. |
| `releaseuitest` | `com.example.demo.releaseuitest` | The same UI tests against `releaseui-app`, plus a check that the installed app is not debuggable. |
| `benchmarktest` | `com.example.demo.benchmarktest` | Macrobenchmark tests (startup and page journey) against `benchmark-app`. |
| `baselinetest`  | `com.example.demo.baselinetest`  | Baseline Profile generator against `baseline-app`. |

None of the test apps uses `targetProjectPath`, and none depends on the library or on the app it tests. They are separate apps with their own process, so a cold start of the app under test cannot take the test runner down with it.

## Toolchain

Gradle 9.9.3, Android Gradle Plugin 9.5.3, Kotlin 2.5.0, `compileSdk` 37.1 (Compose requires it), `targetSdk` 37, JDK 17+. The emulator runs API 37 only.

## Run locally

Needs a connected device or emulator on API 37. Install the testable app, then run its test app.

```bash
./gradlew :debugui-app:installDebug    :uitest:connectedDebugAndroidTest
./gradlew :releaseui-app:installRelease :releaseuitest:connectedDebugAndroidTest
./gradlew :benchmark-app:installRelease :benchmarktest:connectedDebugAndroidTest
./gradlew :baseline-app:installRelease  :baselinetest:connectedDebugAndroidTest
```

## CI

`.github/workflows/ui-tests.yml` (manual dispatch, API 37 emulator only):

1. **Prepare** is the parent job. It builds every testable app and test app with Gradle, uploads the APKs as one-day artifacts (`apks-uitest`, `apks-releaseuitest`, `apks-benchmarktest`, `apks-baselinetest`), and creates the AVD snapshot cache. It is the only job that builds anything or writes caches.
2. If prepare succeeds, **four jobs run in parallel**, one per testable app and test app pair. Each downloads only its own three APKs, restores the AVD cache (and fails if it is missing), installs the APKs with `adb`, and runs the test app with `am instrument`. They do not run Gradle. The install and run logic lives in `.github/scripts/run-instrumentation.sh`.
3. Each job uploads `test-output/` (instrumentation output, `logcat.txt` on failure, and any Macrobenchmark output).

To empty the GitHub Actions caches, delete them in the repository's Actions settings or with `gh cache delete --all`.

## Notes

- **Release signing:** the release builds are signed with the debug key so they install without a keystore. Do not distribute them.
- **Macrobenchmark on emulators:** `benchmarktest` sets `androidx.benchmark.suppressErrors=EMULATOR,NOT-SELF-INSTRUMENTING`. Numbers from an emulator are not representative of a real device.
- **Compiled profile:** the "with baseline profile" Macrobenchmark test uses `BaselineProfileMode.UseIfAvailable`. In CI no profile is installed, so it measures the app without one.
- **Baseline profile output:** `baselinetest` generates the profile on the device. Nothing copies it into the app. To ship one, pull it from the device (the test output names the path) and place it at `demo-library/src/androidMain/baselineProfiles/baseline-prof.txt` or in the app module's `src/main/baselineProfiles/`.
