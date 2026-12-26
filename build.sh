#!/usr/bin/env bash
# Sahyadri Quest build script — no Gradle needed.
# Usage: ./build.sh [full|lite] [output.apk]
#   full = with 1,887 original question images (~50 MB)
#   lite = without original images (~6 MB)
# Env: ANDROID_SDK (or ANDROID_HOME), JAVA_HOME, KEYSTORE, KEY_ALIAS,
#      WWW_ASSETS (dir with fonts/photos -> assets/www/assets, if not in repo),
#      CROPS_DIR (dir with original-question .webp crops, full variant),
#      RES_ASSETS (dir with recovered icon pngs -> res/, if not in repo),
#      KEYSTORE_PASSWORD, KEY_PASSWORD. Without KEYSTORE a local debug
#      keystore is generated at ./debug.keystore (gitignored, never commit it).
set -euo pipefail
VARIANT="${1:-full}"
OUT="${2:-dist/SahyadriQuest-${VARIANT}.apk}"
ROOT="$(cd "$(dirname "$0")" && pwd)"
SDK="${ANDROID_SDK:-${ANDROID_HOME:-$HOME/Android/Sdk}}"
BT="$(ls -d "$SDK"/build-tools/* 2>/dev/null | sort -V | tail -1 || true)"
PLATFORM="$(ls -d "$SDK"/platforms/android-* 2>/dev/null | sort -V | tail -1 || true)"
[ -n "$BT" ] && [ -n "$PLATFORM" ] || { echo "Android SDK not found. Set ANDROID_SDK to a SDK with build-tools + a platform (android-34 used for releases)."; exit 1; }
command -v javac >/dev/null || { echo "JDK 17 required (javac not on PATH). Set JAVA_HOME/PATH."; exit 1; }
case "$VARIANT" in full|lite) ;; *) echo "Variant must be full or lite"; exit 1;; esac

WORK="$(mktemp -d)"; trap 'rm -rf "$WORK"' EXIT
mkdir -p "$WORK/stage" "$WORK/classes" "$WORK/dex" "$(dirname "$ROOT/$OUT")" 2>/dev/null || mkdir -p "$(dirname "$OUT")"
cp -r "$ROOT/app/AndroidManifest.xml" "$ROOT/app/res" "$ROOT/app/assets" "$WORK/stage/"
if [ -n "${RES_ASSETS:-}" ]; then cp -r "$RES_ASSETS"/. "$WORK/stage/res/"; fi
[ -f "$WORK/stage/res/drawable-nodpi/ic_launcher_foreground.png" ] || [ -f "$WORK/stage/res/drawable/ic_launcher_foreground.png" ] || { echo "Launcher foreground icon missing from repo: set RES_ASSETS to recovered icon pngs (from the previous release APK res/)."; exit 1; }
if [ ! -d "$WORK/stage/assets/www/assets" ] && [ -n "${WWW_ASSETS:-}" ]; then
  cp -r "$WWW_ASSETS" "$WORK/stage/assets/www/assets"
fi
[ -d "$WORK/stage/assets/www/assets" ] || echo "WARNING: assets/www/assets (fonts/photos) missing — set WWW_ASSETS to a recovered copy or the app falls back to system fonts."
if [ "$VARIANT" = full ]; then
  CROPS_SRC="${CROPS_DIR:-$ROOT/variants/full/crops}"
  [ -d "$CROPS_SRC" ] || { echo "Full variant needs the original-question crops: set CROPS_DIR (or restore variants/full/crops). They are not in git; recover them from the previous Full release APK (assets/www/crops)."; exit 1; }
  cp -r "$CROPS_SRC" "$WORK/stage/assets/www/crops"
else
  # Lite: no crop images. Empty manifest hides all image UI gracefully;
  # remove the Original-image search filter and fix the About line;
  # image-only questions show a Lite notice instead of a broken image.
  printf 'window.__CROPS__=[];' > "$WORK/stage/assets/www/data/crops.js"
  python3 - "$WORK/stage/assets/www/index.html" <<'PY'
import sys
p=sys.argv[1]; s=open(p,encoding='utf-8').read()
s=s.replace(",['crop','Original image']","")
s=s.replace("1,887 original question images","Lite version — no original question images")
s=s.replace("Original question — see image below","Original image is not included in the Lite version — get the Full version to see this question.")
open(p,'w',encoding='utf-8').write(s)
PY
fi

"$BT/aapt2" compile --dir "$WORK/stage/res" -o "$WORK/compiled.zip"
mkdir -p "$WORK/gen"
"$BT/aapt2" link -o "$WORK/unsigned.apk" -I "$PLATFORM/android.jar" \
  --manifest "$WORK/stage/AndroidManifest.xml" -A "$WORK/stage/assets" \
  --java "$WORK/gen" "$WORK/compiled.zip"
find "$ROOT/app/src" "$WORK/gen" -name '*.java' > "$WORK/sources.txt"
javac -source 17 -target 17 -cp "$PLATFORM/android.jar" -d "$WORK/classes" @"$WORK/sources.txt"
"$BT/d8" --lib "$PLATFORM/android.jar" --output "$WORK/dex" $(find "$WORK/classes" -name '*.class')
(cd "$WORK/dex" && zip -q "$WORK/unsigned.apk" classes.dex)
"$BT/zipalign" -f 4 "$WORK/unsigned.apk" "$WORK/aligned.apk"

KS="${KEYSTORE:-$ROOT/debug.keystore}"; ALIAS="${KEY_ALIAS:-androiddebugkey}"
KSP="${KEYSTORE_PASSWORD:-android}"; KP="${KEY_PASSWORD:-android}"
if [ ! -f "$KS" ]; then
  keytool -genkeypair -keystore "$KS" -alias "$ALIAS" -storepass "$KSP" -keypass "$KP" \
    -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Sahyadri Quest Debug,O=Open Source,C=IN"
  echo "Generated local debug keystore: $KS (do not commit it)"
fi
case "$OUT" in /*) OUTABS="$OUT";; *) OUTABS="$ROOT/$OUT";; esac
mkdir -p "$(dirname "$OUTABS")"
"$BT/apksigner" sign --ks "$KS" --ks-key-alias "$ALIAS" \
  --ks-pass "pass:$KSP" --key-pass "pass:$KP" --out "$OUTABS" "$WORK/aligned.apk"
"$BT/apksigner" verify "$OUTABS"
echo "Built $VARIANT: $OUTABS ($(du -h "$OUTABS" | cut -f1))"
