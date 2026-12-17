#!/usr/bin/env bash
# Независимая от Gradle сборка теми же официальными средствами Android SDK.
set -euo pipefail
cd "$(dirname "$0")"
SDK="${ARCTAN_SDK:-${ANDROID_HOME:-${ANDROID_SDK_ROOT:-}}}"
if [[ -z "$SDK" ]]; then echo 'Укажите ARCTAN_SDK=/путь/к/Android/Sdk'; exit 1; fi
TOOLS="$SDK/build-tools/35.0.0"
PLATFORM="$SDK/platforms/android-35/android.jar"
OUT="$PWD/app/build/manual"
mkdir -p "$OUT/gen" "$OUT/classes" "$OUT/dex" "$PWD/dist"
python3 - "$OUT/AndroidManifest.xml" <<'PY'
import sys,xml.etree.ElementTree as E
E.register_namespace('android','http://schemas.android.com/apk/res/android')
r=E.parse('app/src/main/AndroidManifest.xml');r.getroot().set('package','by.bsu.arctan');r.write(sys.argv[1],encoding='utf-8',xml_declaration=True)
PY
"$TOOLS/aapt2" compile --dir app/src/main/res -o "$OUT/resources.zip"
"$TOOLS/aapt2" link -I "$PLATFORM" --manifest "$OUT/AndroidManifest.xml" --java "$OUT/gen" --min-sdk-version 23 --target-sdk-version 35 --version-code 1 --version-name 1.0 -o "$OUT/base.apk" "$OUT/resources.zip"
find app/src/main/java "$OUT/gen" -name '*.java' -print > "$OUT/sources.txt"
javac -encoding UTF-8 --release 11 -cp "$PLATFORM" -d "$OUT/classes" @"$OUT/sources.txt"
find "$OUT/classes" -name '*.class' -print > "$OUT/class-files.txt"
mapfile -t CLASSES < "$OUT/class-files.txt"
"$TOOLS/d8" --lib "$PLATFORM" --min-api 23 --output "$OUT/dex" "${CLASSES[@]}"
cp "$OUT/base.apk" "$OUT/unsigned.apk"
(cd "$OUT/dex" && jar uf "$OUT/unsigned.apk" classes.dex)
"$TOOLS/zipalign" -f 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"
if [[ ! -f "$OUT/debug.keystore" ]]; then
 keytool -genkeypair -keystore "$OUT/debug.keystore" -storepass android -keypass android -alias androiddebugkey -dname 'CN=Android Debug,O=Android,C=US' -keyalg RSA -keysize 2048 -validity 10000 >/dev/null 2>&1
fi
"$TOOLS/apksigner" sign --ks "$OUT/debug.keystore" --ks-key-alias androiddebugkey --ks-pass pass:android --key-pass pass:android --out "$PWD/dist/arctan-debug.apk" "$OUT/aligned.apk"
"$TOOLS/apksigner" verify --verbose "$PWD/dist/arctan-debug.apk"
echo "Готово: $PWD/dist/arctan-debug.apk"
