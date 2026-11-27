#!/usr/bin/env bash
# Builds True North without Gradle, using a local Android SDK.
#   ANDROID_HOME=~/Android/Sdk ./build-apk.sh
# Needs: JDK 17+, Android SDK build-tools (aapt2, d8, zipalign, apksigner) and a platforms/android-XX/android.jar.
set -euo pipefail
cd "$(dirname "$0")"
SDK=${ANDROID_HOME:-$HOME/Android/Sdk}
BT=$(ls -d "$SDK"/build-tools/* | sort -V | tail -1)
JAR=$(ls "$SDK"/platforms/*/android.jar | sort -V | tail -1)
M=app/src/main; OUT=build; rm -rf $OUT; mkdir -p $OUT/res $OUT/classes
sed 's/<manifest /<manifest package="com.truenorth.compass" /' $M/AndroidManifest.xml > $OUT/AndroidManifest.xml
"$BT/aapt2" compile --dir $M/res -o $OUT/res.zip
"$BT/aapt2" link -o $OUT/base.apk -I "$JAR" --manifest $OUT/AndroidManifest.xml -A $M/assets \
  --min-sdk-version 24 --target-sdk-version 34 --version-code 1 --version-name 1.0 $OUT/res.zip
javac --release 8 -nowarn -cp "$JAR" -d $OUT/classes $(find $M/java -name '*.java')
"$BT/d8" --release --min-api 24 --lib "$JAR" --output $OUT $(find $OUT/classes -name '*.class')
(cd $OUT && zip -q -j base.apk classes.dex)
"$BT/zipalign" -f -p 4 $OUT/base.apk $OUT/aligned.apk
[ -f truenorth.keystore ] || keytool -genkeypair -keystore truenorth.keystore -alias truenorth -keyalg RSA -keysize 2048 \
  -validity 10000 -storepass truenorth -keypass truenorth -dname "CN=True North"
"$BT/apksigner" sign --ks truenorth.keystore --ks-pass pass:truenorth --out TrueNorth.apk $OUT/aligned.apk
"$BT/apksigner" verify TrueNorth.apk && echo "Built $(pwd)/TrueNorth.apk"
