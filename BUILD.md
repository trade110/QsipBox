## Build and tests

GPL v2, see COPYING. Third party terms are included in the corresponding source archives and assets/OFL.txt. No signing key is included. Use a clean Linux x86_64 build directory with JDK 21.0.2, Android build tools 35 (directory android-15, including core-lambda-stubs.jar), platform android-35 and android-ndk-r27c. Install GNU make, Perl, a host C toolchain, zip and development libraries for OpenSSL. Use a private working directory. Set QSIP_KEY and QSIP_PASS_FILE to paths outside the repository for your own keystore and password file. Never commit these files.

```sh
bash vendor-src/fetch.sh
export WORK=/absolute/path/to/build-directory
(cd vendor-src && sha256sum -c SHA256SUMS)
cp vendor-src/new.tgz "$WORK/"
tar xzf vendor-src/openssl.tgz -C "$WORK"
mkdir -p "$WORK/oa"
tar xzf vendor-src/opus.tar.gz -C "$WORK/oa" --strip-components=1
bash native.sh
bash package.sh
```

For the Linux test compile pjproject from new.tgz with limits.inc copied to pjlib/include/pj/config_site.h, system libopus-dev and libssl-dev, ./configure --disable-sound --disable-video, make dep and make lib. Run make PJ=/absolute/path/to/pjproject test here. Ports are loopback only. Python 3 tests use real SIP and synthetic 500 Hz audio with a local stand-in for the carrier. The handset tests exercise signaling with a null device. To reproduce the preview install Python Playwright and Pillow and run CHROME=/path/to/chrome-headless-shell python3 tests/ui.py. The UI tests mock Android status. See tests/results.txt.

Run bash tests/room.sh for TLS tests. With JDK 21 on PATH, run WIRE=1 CHROME=/path/to/chrome-headless-shell python3 tests/video.py to exercise the real Room TLS links with two browser windows and synthetic camera/audio. The test adapter replaces Android WebView bindings and Keystore setup. The preview shows synthetic status data.

Run all commands from the repository root. The fetch script verifies the original checksums. If an archive changes, stop and investigate. Do not bypass the manifest. A local check used the three original cached archives, not a fresh network download. The public Git tree excludes these archives and the lab signing key.

For a separate Qsip 0.5.0 source checkout, run the following after the Linux PJPROJECT build. Only the adapter is included here.

```sh
make PJ=/absolute/path/to/pjproject QSIP_CORE=/absolute/path/to/Voice/core interop
PYTHONPATH=. python3 tests/test_pairing.py
# Optional. Requires ReportLab. Creates an inert SVG in the current directory.
python3 examples/pairing_demo.py
```

The interoperability harness uses local UDP 5098 and a synthetic extension password. It checks SIP state and negotiated codecs, not microphone or speaker output. Keep test ports isolated from production. Use an up-to-date Android System WebView and a physical arm64 device to check incoming calls, camera permissions, reconnect and audio routing before deployment. Publishing source does not ensure that a lab APK will pass device or distribution checks.

### Plus builds

The root project builds Box. The softphone sources live under mobile/. Both builds share the vendor archives. Run vendor-src/fetch.sh and copy the three verified archives to mobile/vendor-src before building the softphone. For packaging only, BASE_APK may point to an existing trusted baseline APK with the same ABI and unchanged native code. Box 0.5.0 requires a fresh native build with no BASE_APK. Box 0.7.0 adds a native codec selector. Rebuild libbox.so from source and leave BASE_APK unset. A clean native build from source is also supported. The signing credentials are external. Use the same package ID and signing certificate for every update, increment versionCode and set versionName. Publish both APKs, downloads/SHA256SUMS and updates.json together. Clients request only updates.json, compare their own installed package and version code, and open the fixed GitHub downloads page. Never embed private credentials in an APK.

For Box 0.8.0 rebuild the native library. Plus 0.9.0 uses the unchanged native libraries from Plus 0.8.0. Run tests/center.py with the rebuilt host and peer, tests/teamqr.py with CHROME and tests/teammedia.py with WIRE=1.
