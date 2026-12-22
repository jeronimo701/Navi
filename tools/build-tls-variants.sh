#!/usr/bin/env bash
set -euo pipefail
PROJECT="$(cd "$(dirname "$0")/.." && pwd)"
TOOL="$(cd "${1:?Absolute location of NaviBuildToolchain}" && pwd)"
cd "$PROJECT"
VERSION="${2:-0.1.61}"; CODE="${3:-62}"; APPID=ru.jeronimo701.navi; OUT="$PROJECT/.recovery-build"; B="$TOOL/sdk"; P="$B/android.jar"
# Compile one common DEX. Build scoped first, then link globalRoot overlay using same DEX/native.
# No signing key is needed or included.
bash "$TOOL/build-unsigned.sh" "$PROJECT" "$VERSION" "$CODE" "$APPID"
for ABI in arm64 compat; do mv "dist/Navi-new-$VERSION-$ABI-unsigned.apk" "dist/Navi-$VERSION-scoped-$ABI-unsigned.apk"; done
mkdir -p "$OUT/global-res" "$OUT/global-assets"
cp -a app/src/main/res/. "$OUT/global-res/"; cp -a app/src/globalRoot/res/. "$OUT/global-res/"
cp -a app/src/main/assets/. "$OUT/global-assets/"; cp -a app/src/globalRoot/assets/. "$OUT/global-assets/"
"$B/aapt2" compile --dir "$OUT/global-res" -o "$OUT/global-res.zip"
"$B/aapt2" link -I "$P" --manifest "$OUT/AndroidManifest.xml" --min-sdk-version 26 --target-sdk-version 34 --version-code "$CODE" --version-name "$VERSION" -A "$OUT/global-assets" -o "$OUT/global-base.apk" "$OUT/global-res.zip"
cp "$OUT/global-base.apk" "$OUT/global-unsigned.apk"
(cd "$OUT/dex" && zip -q -0 "$OUT/global-unsigned.apk" classes.dex)
cp "$OUT/global-unsigned.apk" "$OUT/global-compat.apk"
(cd "$OUT" && zip -q -0 global-unsigned.apk lib/arm64-v8a/libwebshelf_brave.so)
"$B/zipalign" -P 16 -f 4 "$OUT/global-unsigned.apk" "dist/Navi-$VERSION-global-root-arm64-unsigned.apk"
"$B/zipalign" -f 4 "$OUT/global-compat.apk" "dist/Navi-$VERSION-global-root-compat-unsigned.apk"
"$B/zipalign" -c -P 16 4 "dist/Navi-$VERSION-global-root-arm64-unsigned.apk"
"$B/zipalign" -c 4 "dist/Navi-$VERSION-global-root-compat-unsigned.apk"
sha256sum dist/Navi-"$VERSION"-*-unsigned.apk
