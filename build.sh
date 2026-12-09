#!/usr/bin/env bash
# Builds Kcal.apk without Gradle: aapt2 -> javac -> dx -> zipalign -> apksigner.
set -euo pipefail
cd "$(dirname "$0")"

ANDROID_JAR=/usr/lib/android-sdk/platforms/android-23/android.jar
OUT=build
rm -rf "$OUT" && mkdir -p "$OUT"/{flat,gen,classes}

aapt2 compile --dir res -o "$OUT/flat/res.zip"
aapt2 link -I "$ANDROID_JAR" \
  --manifest AndroidManifest.xml \
  --min-sdk-version 26 --target-sdk-version 34 \
  --java "$OUT/gen" \
  -o "$OUT/unsigned.apk" \
  "$OUT/flat/res.zip"

javac -nowarn -Xlint:-options -encoding UTF-8 -source 8 -target 8 \
  -bootclasspath "$ANDROID_JAR" \
  -d "$OUT/classes" \
  $(find src "$OUT/gen" -name '*.java')

dalvik-exchange --dex --min-sdk-version=26 --output="$OUT/classes.dex" "$OUT/classes"
(cd "$OUT" && zip -q -j unsigned.apk classes.dex)

zipalign -f -p 4 "$OUT/unsigned.apk" "$OUT/aligned.apk"

if [ ! -f kcal.keystore ]; then
  keytool -genkeypair -keystore kcal.keystore -storepass kcalkcal -keypass kcalkcal \
    -alias kcal -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Kcal" >/dev/null 2>&1
fi
apksigner sign --ks kcal.keystore --ks-pass pass:kcalkcal --ks-key-alias kcal \
  --out Kcal.apk "$OUT/aligned.apk"
apksigner verify Kcal.apk && echo "Built $(pwd)/Kcal.apk"
