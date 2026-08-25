#!/usr/bin/env bash
# Downloads the app under test. Pinned by versionCode on purpose: a suite that
# silently follows "latest" breaks for reasons that have nothing to do with the code.
set -euo pipefail

VERSION_CODE="${WIKIPEDIA_VERSION_CODE:-50600}"
DEST_DIR="$(cd "$(dirname "$0")/.." && pwd)/apps"
DEST="$DEST_DIR/org.wikipedia_${VERSION_CODE}.apk"
URL="https://f-droid.org/repo/org.wikipedia_${VERSION_CODE}.apk"

mkdir -p "$DEST_DIR"
if [[ -f "$DEST" ]]; then
  echo "Already present: $DEST"
else
  echo "Downloading $URL"
  curl -fL --retry 3 -o "$DEST.part" "$URL"
  mv "$DEST.part" "$DEST"
fi
echo "$DEST"
