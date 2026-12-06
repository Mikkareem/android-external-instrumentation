# android-external-instrumentation

One shared Compose demo UI, tested through four standalone Android app modules. Each use case is its own application module. Each one depends on the same library, and none of them uses `targetProjectPath`.

| Module            | Application ID                       | What it is |
|-------------------|--------------------------------------|------------|
| `demo-library`    | (library, namespace `com.example.demo`) | Compose demo UI: Home, Form, Todo, plus the launcher activity. One variant. Minification is decided by the app that consumes it. |
| `uitest`          | `com.example.demo.uitest`            | Debug build of the demo, with UIAutomator UI tests. |
| `releaseuitest`   | `com.example.demo.releaseuitest`     | Minified (R8) and resource-shrunk release build of the demo, with the same UI tests. |
| `benchmarktest`   | `com.example.demo.benchmarktest`     | Non-debuggable `benchmark` build, with Macrobenchmark tests (startup and page journey). |
| `baselinetest`    | `com.example.demo.baselinetest`      | Non-debuggable `benchmark` build, with the Baseline Profile generator. |

Test hosting:

- `uitest` and `releaseuitest` test their own app. The test runs inside that app's process.
- `benchmarktest` and `baselinetest` are separate hosts. Each one measures the other's installed benchmark app, `com.example.demo.baselinetest` and `com.example.demo.benchmarktest`. Measuring in a separate process matters because cold starts kill the app's process. Running in-process would kill the test runner too.

Because the benchmark hosts measure each other, install the target first: `./gradlew :baselinetest:installBenchmark` before running `benchmarktest`, and the reverse for `baselinetest`. The workflow does this.

## Run

Requires JDK 17+, the Android SDK (platform 36), and a connected device or emulator.

```bash
./gradlew :uitest:connectedDebugAndroidTest
./gradlew :releaseuitest:connectedReleaseAndroidTest
./gradlew :baselinetest:installBenchmark
./gradlew :benchmarktest:connectedBenchmarkAndroidTest
./gradlew :benchmarktest:installBenchmark
./gradlew :baselinetest:connectedBenchmarkAndroidTest
```

Gradle installs the app and its test APK for you. No separate install step is needed.

## Notes

- **Release signing:** the `release` build is signed with the debug key, so it installs without a keystore. Do not distribute it.
- **`benchmark` build type:** it is created from `release`, so it is minified too. It is not debuggable, which Macrobenchmark and Baseline Profile require.
- **Macrobenchmark on emulators:** `benchmarktest` sets `androidx.benchmark.suppressErrors=EMULATOR,NOT-SELF-INSTRUMENTING`. The emulator suppression lets the tests run in CI. Numbers from an emulator are not representative of a real device.
- **Compiled profile:** the Macrobenchmark "with baseline profile" test uses `BaselineProfileMode.UseIfAvailable`. In CI no profile is installed, so that test measures the app without one.
- **Baseline profile:** `baselinetest` generates a profile on the device, but nothing copies it into `:demo-library`. To ship one, pull it from the device, then copy it to `demo-library/src/main/baselineProfiles/baseline-prof.txt` and rebuild. The test output names the device path.
- **Proguard for tests:** `releaseuitest/proguard-test-rules.pro` ignores the compile-time-only `errorprone` annotations that AndroidX test libraries reference. The test APK is minified with the release build.
