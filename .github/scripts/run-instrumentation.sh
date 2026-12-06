#!/usr/bin/env bash
# Installs the APKs of one testable app + its standalone test app, then runs the test app.
#
# usage: run-instrumentation.sh <apk-dir> <test-app-id> [extra "am instrument" args, e.g. -e key value]
#
# <apk-dir> holds three APKs: the testable app, the test app, and the test app's androidTest APK.
# The test app's instrumentation lives in <test-app-id>.test.
set -uo pipefail

apk_dir=$1
test_app=$2
shift 2

out_dir="${GITHUB_WORKSPACE:-$PWD}/test-output"
mkdir -p "$out_dir"

shopt -s nullglob
apks=("$apk_dir"/*.apk)
if [ "${#apks[@]}" -eq 0 ]; then
  echo "No APKs found in $apk_dir" >&2
  exit 1
fi

for apk in "${apks[@]}"; do
  echo "::group::Installing $(basename "$apk")"
  # -t: allow test-only APKs, -g: grant runtime permissions, -r: replace
  if ! adb install -r -t -g "$apk"; then
    echo "::error::adb install failed for $apk"
    exit 1
  fi
  echo "::endgroup::"
done

echo "Running ${test_app}.test"
adb shell am instrument -w "$@" "${test_app}.test/androidx.test.runner.AndroidJUnitRunner" \
  | tee "$out_dir/instrumentation.txt"

# Pull Macrobenchmark / Baseline Profile output if any (best effort).
adb pull /sdcard/Android/media "$out_dir/media" >/dev/null 2>&1 || true

# `am instrument` exits 0 even when tests fail, so read its output.
if grep -qE '^OK \([0-9]+ tests?\)' "$out_dir/instrumentation.txt"; then
  echo "All tests passed."
  exit 0
fi

echo "::error::Instrumentation run did not report OK. See instrumentation.txt."
adb logcat -d -t 4000 > "$out_dir/logcat.txt" 2>&1 || true
exit 1
