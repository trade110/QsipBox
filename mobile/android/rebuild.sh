#!/bin/bash
set -eu
export WORK=${WORK:-/tmp}
export PATH=$WORK/android-ndk-r27c/toolchains/llvm/prebuilt/linux-x86_64/bin:$PATH
make -f Android.mk PJ="$WORK/pja" && bash package.sh
