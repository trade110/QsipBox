#!/bin/bash
set -eu
dir=$(pwd)
cd "${WORK:-/tmp}"
export ANDROID_NDK_ROOT=$PWD/android-ndk-r27c ANDROID_NDK_HOME=$PWD/android-ndk-r27c
export PATH=$ANDROID_NDK_ROOT/toolchains/llvm/prebuilt/linux-x86_64/bin:$PATH
export TARGET_ABI=arm64-v8a APP_PLATFORM=android-26
prefix=$PWD/arm
mkdir -p "$prefix"
(cd openssl-openssl-3.5.5 && ./Configure android-arm64 -D__ANDROID_API__=26 no-shared no-tests no-apps no-docs --prefix="$prefix" --libdir=lib && make -j8 build_libs && make install_dev) || exit 1
(cd oa && CC=aarch64-linux-android26-clang AR=llvm-ar RANLIB=llvm-ranlib CFLAGS="-O2 -fPIC" ./configure --host=aarch64-linux-android --disable-shared --disable-doc --disable-extra-programs --prefix="$prefix" && make -j8 && make install) || exit 1
mkdir -p pja; tar xzf new.tgz -C pja --strip-components=1
cd pja
printf '#define PJ_CONFIG_ANDROID 1\n#include <pj/config_site_sample.h>\n' > pjlib/include/pj/config_site.h
cat "$dir/limits.inc" >> pjlib/include/pj/config_site.h
./configure-android --disable-video --with-ssl="$prefix" --with-opus="$prefix"
make dep && make -j8 lib
cd "$dir"
make -f Android.mk PJ="$WORK/pja"
