#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
SDK="${ANDROID_SDK_ROOT:-/opt/android-sdk}"
PLATFORM="$SDK/platforms/android-34/android.jar"
BT="$SDK/build-tools/34.0.0"
if [ -z "${AAPT2:-}" ]; then
    if [ -x "$BT/aapt2" ] && "$BT/aapt2" version >/dev/null 2>&1; then
        AAPT2="$BT/aapt2"
    else
        AAPT2="/usr/lib/android-sdk/build-tools/debian/aapt2"
    fi
fi
if [ -z "${ZIPALIGN:-}" ]; then
    if [ -x "$BT/zipalign" ] && "$BT/zipalign" -h >/dev/null 2>&1; then
        ZIPALIGN="$BT/zipalign"
    else
        ZIPALIGN="/usr/lib/android-sdk/build-tools/debian/zipalign"
    fi
fi
if [ -z "${APKSIGNER:-}" ]; then
    if [ -x "/usr/lib/android-sdk/build-tools/debian/apksigner" ]; then
        APKSIGNER="/usr/lib/android-sdk/build-tools/debian/apksigner"
    else
        APKSIGNER="$BT/apksigner"
    fi
fi
D8="$BT/d8"

for tool in "$AAPT2" "$ZIPALIGN" "$APKSIGNER" "$D8" "$PLATFORM"; do
    if [ ! -e "$tool" ]; then
        echo "Missing build tool: $tool" >&2
        exit 1
    fi
done

cd "$ROOT"
rm -rf build/res build/gen build/classes build/dex build/unaligned.apk \
       build/aligned.apk build/base.apk
mkdir -p build/gen build/classes build/dex dist

echo "[1/6] compile resources"
"$AAPT2" compile --dir app/src/main/res -o build/res.zip

echo "[2/6] link resources and manifest"
"$AAPT2" link \
    -o build/base.apk \
    -I "$PLATFORM" \
    --manifest app/src/main/AndroidManifest.xml \
    --java build/gen \
    --min-sdk-version 24 \
    --target-sdk-version 34 \
    --version-code 1 \
    --version-name 1.0 \
    --auto-add-overlay \
    build/res.zip

echo "[3/6] compile java"
find app/src/main/java build/gen -name '*.java' -print0 \
    | xargs -0 javac -encoding UTF-8 --release 17 -cp "$PLATFORM" -d build/classes

echo "[4/6] dex"
find build/classes -name '*.class' -print0 \
    | xargs -0 "$D8" --release --min-api 24 --lib "$PLATFORM" --output build/dex

echo "[5/6] package + align"
cp build/base.apk build/unaligned.apk
python3 -c 'import sys, zipfile; z = zipfile.ZipFile(sys.argv[1], "a", zipfile.ZIP_DEFLATED); z.write(sys.argv[2], "classes.dex"); z.close()' \
    build/unaligned.apk build/dex/classes.dex
"$ZIPALIGN" -f 4 build/unaligned.apk build/aligned.apk

echo "[6/6] sign"
KEYSTORE="$ROOT/build/matrium-debug.keystore"
if [ ! -f "$KEYSTORE" ]; then
    keytool -genkeypair \
        -keystore "$KEYSTORE" \
        -storepass android \
        -keypass android \
        -alias matrium \
        -keyalg RSA \
        -keysize 2048 \
        -validity 10000 \
        -dname "CN=Matrium Debug,O=Matrium,C=ID" >/dev/null 2>&1
fi

"$APKSIGNER" sign \
    --ks "$KEYSTORE" \
    --ks-key-alias matrium \
    --ks-pass pass:android \
    --key-pass pass:android \
    --out dist/Matrium.apk \
    build/aligned.apk

"$APKSIGNER" verify --print-certs dist/Matrium.apk
ls -lh dist/Matrium.apk
