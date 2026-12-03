#!/usr/bin/env bash
set -euo pipefail

VERSION="0.8.18"
: "${PELOBREAK_KEYSTORE_PASS:?set PELOBREAK_KEYSTORE_PASS to the keystore password}"
export PELOBREAK_KEYSTORE_PASS
export MSYS2_ARG_CONV_EXCL='*'
BT=/c/dev/build-tools/37.0.0
ZIPALIGN="$BT/zipalign.exe"
APKSIGNER="$BT/apksigner.bat"
AAPT="$BT/aapt2.exe"

mkdir -p dist
cd "$(dirname "$0")/.."

./gradlew :app:assembleRelease --console=plain

UNSIGNED="app/build/outputs/apk/release/app-release-unsigned.apk"
test -f "$UNSIGNED"

rm -f "dist/PeloBreak-$VERSION.apk" "dist/PeloBreak-$VERSION-signed.apk"
"$ZIPALIGN" -p -f 4 "$UNSIGNED" "dist/PeloBreak-$VERSION.apk"
"$APKSIGNER" sign \
  --ks keystore/pelobreak-sideload.jks \
  --ks-key-alias pelobreak \
  --ks-pass env:PELOBREAK_KEYSTORE_PASS \
  --out "dist/PeloBreak-$VERSION-signed.apk" \
  "dist/PeloBreak-$VERSION.apk"

cd dist
"$APKSIGNER" verify --print-certs "PeloBreak-$VERSION-signed.apk" | head -5
"$AAPT" dump badging "PeloBreak-$VERSION-signed.apk" | grep -E "^package:|^application-label:" | head -3
ls -l "PeloBreak-$VERSION-signed.apk"
md5sum "PeloBreak-$VERSION-signed.apk"
cd ..
cp "dist/PeloBreak-$VERSION-signed.apk" site/public/PeloBreak.apk
ls -l site/public/PeloBreak.apk
