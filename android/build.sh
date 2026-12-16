#!/bin/bash
# Foydalanish: KEYSTORE=/yo'l/ruhiy-tarbiya.keystore KS_PASS=... ./android/build.sh <versionCode> <versionName>
# Talab: apt install aapt apksigner zipalign android-sdk-platform-23 dalvik-exchange
set -e
cd "$(dirname "$0")"
AJ=/usr/lib/android-sdk/platforms/android-23/android.jar
VC=$1; VN=$2
URL=https://raw.githubusercontent.com/adllex46-cpu/ruhiy-tarbiya/main/version.json
rm -rf build && mkdir -p build/gen build/obj build/apk build/src build/assets
cp -r src/. build/src/
cp ../web/index.html build/assets/index.html
sed -i "s|@UPDATE_URL@|$URL|" build/src/uz/ruhiytarbiya/app/Updater.java
sed -e "s/android:versionCode=\"[0-9]*\"/android:versionCode=\"$VC\"/" -e "s/android:versionName=\"[^\"]*\"/android:versionName=\"$VN\"/" AndroidManifest.xml > build/AndroidManifest.xml
aapt package -f -m -J build/gen -M build/AndroidManifest.xml -S res -I $AJ
javac --release 8 -nowarn -d build/obj -classpath $AJ build/gen/uz/ruhiytarbiya/app/R.java build/src/uz/ruhiytarbiya/app/*.java 2>&1 | grep -v -i warning || true
dalvik-exchange --dex --output=build/apk/classes.dex build/obj
aapt package -f -M build/AndroidManifest.xml -S res -A build/assets -I $AJ -F build/unsigned.apk -0 arsc
(cd build/apk && aapt add ../unsigned.apk classes.dex >/dev/null)
zipalign -f -p 4 build/unsigned.apk build/aligned.apk
apksigner sign --ks "$KEYSTORE" --ks-pass "pass:$KS_PASS" --ks-key-alias rt --out build/ruhiy-tarbiya.apk build/aligned.apk
apksigner verify build/ruhiy-tarbiya.apk && echo "OK android/build/ruhiy-tarbiya.apk"
