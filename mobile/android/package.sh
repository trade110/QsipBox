#!/bin/bash
set -eu
export JAVA_HOME=$WORK/jdk-21.0.2
export PATH=$JAVA_HOME/bin:$WORK/android-15:$PATH
p=$WORK/android-35/android.jar
build=$(mktemp -d)
javac -source 8 -target 8 -bootclasspath "$p:$WORK/android-15/core-lambda-stubs.jar" -d "$build" src/main/java/ir/voice/*.java
d8 --min-api 26 --lib "$p" --output "$build" "$build"/ir/voice/*.class
aapt package -f -M AndroidManifest.xml -I "$p" -A assets -S res -F "$build/tmp.apk"
if [ -n "${BASE_APK:-}" ]; then
 unzip -qo "$BASE_APK" "lib/arm64-v8a/*.so" -d "$build"
else
mkdir -p "$build/lib/arm64-v8a"
cp "$WORK"/android-ndk-r27c/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so "$build/lib/arm64-v8a/"
cp libvoice.so "$build/lib/arm64-v8a/"
"$WORK"/android-ndk-r27c/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip "$build/lib/arm64-v8a/libvoice.so"
fi
(cd "$build"; zip -q tmp.apk classes.dex lib/arm64-v8a/*.so; zipalign -f 4 tmp.apk aligned.apk)
# Use an external private signing key. Never store it in Git.
: "${QSIP_KEY:?Set QSIP_KEY}" "${QSIP_PASS_FILE:?Set QSIP_PASS_FILE}"
apksigner sign --ks "$QSIP_KEY" --ks-pass "file:$QSIP_PASS_FILE" --out Qsip.apk "$build/aligned.apk"
apksigner verify --verbose Qsip.apk
