#!/usr/bin/env bash
# Creates and boots the AVD the suite expects. Idempotent: safe to re-run.
set -euo pipefail

AVD_NAME="${AVD_NAME:-Pixel7_API35}"
API="${API:-35}"
IMAGE="system-images;android-${API};google_apis;arm64-v8a"
PORT="${EMULATOR_PORT:-5554}"

: "${ANDROID_HOME:?set ANDROID_HOME (brew install --cask android-commandlinetools installs to /opt/homebrew/share/android-commandlinetools)}"
export PATH="$ANDROID_HOME/cmdline-tools/latest/bin:$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"

yes | sdkmanager --licenses >/dev/null 2>&1 || true
sdkmanager "platform-tools" "emulator" "platforms;android-${API}" "$IMAGE"

if ! emulator -list-avds | grep -qx "$AVD_NAME"; then
  echo no | avdmanager create avd -n "$AVD_NAME" -k "$IMAGE" --force
fi

if adb devices | grep -q "emulator-${PORT}[[:space:]]*device"; then
  echo "emulator-${PORT} already running"
else
  echo "Booting $AVD_NAME on port $PORT"
  nohup emulator -avd "$AVD_NAME" -port "$PORT" \
    -no-window -no-audio -no-boot-anim -no-snapshot-save \
    -gpu swiftshader_indirect >/tmp/emulator-${PORT}.log 2>&1 &
fi

echo "Waiting for boot..."
adb -s "emulator-${PORT}" wait-for-device
until [[ "$(adb -s "emulator-${PORT}" shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" == "1" ]]; do
  sleep 3
done

# Animations are a source of timing noise that no test cares about.
for scale in window_animation_scale transition_animation_scale animator_duration_scale; do
  adb -s "emulator-${PORT}" shell settings put global "$scale" 0
done

echo "emulator-${PORT} ready (Android $(adb -s "emulator-${PORT}" shell getprop ro.build.version.release | tr -d '\r'))"
