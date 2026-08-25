#!/usr/bin/env bash
# Boots what the suite needs and runs it. ./scripts/run-suite.sh [smoke|regression]
set -euo pipefail

SUITE="${1:-smoke}"
ROOT="$(cd "$(dirname "$0")/.." && pwd)"
UDID="${UDID:-emulator-5554}"

APK="$("$ROOT/scripts/fetch-app.sh" | tail -1)"

if ! curl -sf http://127.0.0.1:4723/status >/dev/null; then
  echo "Starting Appium..."
  # chromedriver_autodownload is required: content assertions read the article's DOM
  # over the WEBVIEW context, which needs a chromedriver matching the device WebView.
  nohup appium server -p 4723 \
    --allow-insecure='uiautomator2:chromedriver_autodownload,uiautomator2:adb_shell' \
    >/tmp/appium.log 2>&1 &
  until curl -sf http://127.0.0.1:4723/status >/dev/null; do sleep 1; done
fi

cd "$ROOT"
mvn -B test \
  -Dsuite="testng-${SUITE}.xml" \
  -DappPath="$APK" \
  -Dudid="$UDID"
