#!/usr/bin/env bash
set -eu
cd "$(dirname "$0")"
fetch(){
  if [ ! -e "$1" ]; then
    curl --fail --location --proto '=https' --proto-redir '=https' --output "$1.tmp" "$2"
    mv "$1.tmp" "$1"
  fi
}
fetch new.tgz https://codeload.github.com/pjsip/pjproject/tar.gz/refs/tags/2.17
fetch openssl.tgz https://codeload.github.com/openssl/openssl/tar.gz/refs/tags/openssl-3.5.5
fetch opus.tar.gz https://downloads.xiph.org/releases/opus/opus-1.5.2.tar.gz
sha256sum -c SHA256SUMS
