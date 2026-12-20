#!/bin/bash
set -eu
export JAVA_HOME=$WORK/jdk-21.0.2
export PATH=$JAVA_HOME/bin:$WORK/android-15:$PATH
p=$WORK/android-35/android.jar
build=$(mktemp -d)
javac -source 8 -target 8 -bootclasspath "$p:$WORK/android-15/core-lambda-stubs.jar" -d "$build" src/*.java
d8 --min-api 26 --lib "$p" --output "$build" "$build"/ir/qsip/box/*.class
aapt package -f -M AndroidManifest.xml -I "$p" -A assets -S res -F "$build/tmp.apk"
mkdir -p "$build/lib/arm64-v8a"
cp "$WORK"/android-ndk-r27c/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so "$build/lib/arm64-v8a/"
cp libbox.so "$build/lib/arm64-v8a/"
"$WORK"/android-ndk-r27c/toolchains/llvm/prebuilt/linux-x86_64/bin/llvm-strip "$build/lib/arm64-v8a/libbox.so"
(cd "$build"; zip -q tmp.apk classes.dex lib/arm64-v8a/*.so; zipalign -f 4 tmp.apk aligned.apk)
if [ ! -f "$WORK/qsipbox-dev.jks" ];then
keytool -genkeypair -keystore "$WORK/qsipbox-dev.jks" -alias lab -keyalg RSA -storepass android -keypass android -validity 3650 -dname CN=QsipBox
fi
apksigner sign --ks "$WORK/qsipbox-dev.jks" --ks-pass pass:android --out QsipBox.apk "$build/aligned.apk"
apksigner verify --verbose QsipBox.apk
