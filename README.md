# Qsip Box & Qsip Plus | Android SIP PBX, VoIP softphone and local chat

[فارسی](README.fa.md) · **English** · [العربية](README.ar.md) · [Français](README.fr.md) · [Deutsch](README.de.md) · [简体中文](README.zh.md) · [Русский](README.ru.md)

> **Built to break monopolies worldwide**
>
> **ساخته شده برای انحصار شکنی در جهان**

Turn one Android phone into a small telephone exchange. On the same private Wi-Fi, a colleague can call your extension, send a message or start a video call. You can try all three without renting a server, buying a phone line or signing up for a cloud account.

## Choose your app

**Qsip Box** runs the PBX on extension 200 (default). It also serves as the chat and video app on guest phones. **Qsip Plus** makes and receives SIP voice calls on up to four accounts, including extensions on a compatible Issabel or Asterisk system.

## Download Android APKs

[**Qsip Box 0.7.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/QsipBox-0.7.0-Plus.apk) · [**Qsip Plus 0.8.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/Qsip-0.8.0-Plus.apk) · [SHA-256](downloads/SHA256SUMS)

Use Settings to create and edit extensions, rank SIP audio codecs, choose WebRTC preferences and manage quiet message alerts. Tap Create QR beside a guest. If the hub is off, start a local Box-only session from that dialog. The app waits for the listener and decodes the QR before displaying it.

![Qsip Box 0.7.0](docs/settings07.png)

Experimental builds for Android 8 or later, ARM64 and an up-to-date Android System WebView. Plus installs alongside Intl with separate data. Export recordings before removing an older app.

![Qsip Box & Qsip Plus | Android SIP PBX, VoIP softphone and local chat](docs/intl.png)

## Inside Qsip Box

- One host and up to eight Wi-Fi guests. Assign unique numbers of 1–8 digits without a leading zero. Eight registrations and up to three independent voice calls were tested in simulation. No call queue.
- Register up to five SIP lines on one active IPv4 network. Set each incoming destination and decide which lines guests may use. Select an outbound line on the host or prefix the national number with 91 through 95. Carrier charges may apply.
- Exchange session-only text messages and make one-to-one video calls. Box tries WebRTC first and can relay lower-resolution video through the host. Keep the app visible for video. Optional encrypted settings use Android Keystore.

## Inside Qsip Plus

- Switch accounts, hold, transfer, send DTMF, merge two calls, use voicemail, enable Do Not Disturb or request SIP 302 forwarding on compatible servers.
- Pick phone contacts, save local contacts and import accessible call history from Android or XML. Record a single call as WAV with everyone’s prior consent. Export files or set automatic cleanup after 7, 30 or 90 days.
- Watch microphone and speaker levels and adjust gain. Audio options include echo cancellation, noise suppression and silence detection. Device and codec support varies.

## First call on two phones

1. Connect the phones to the same trusted private Wi-Fi. In Box → Setup → Manage extensions, edit the starred host and add guests. Choose Internal only to start without a carrier.
2. Open a guest profile, create a one-use QR and share it privately or save the PNG. On the other phone, use Qsip Box 0.7.0 to scan it or open the image from the gallery.
3. The guest can contact the host immediately. Approve access to other approved guests or disconnect. After disconnection, issue a new invitation. For local SIP in Qsip Plus, enter the separate account details manually.

Advanced settings → Start direct hub runs on the phone without a trunk or external relay. Direct voice, video and chat require a reachable phone address on TCP 5100. Carrier NAT, filtering or an address change can prevent connection.

![Qsip Box · First call on two phones](docs/direct.png)

## Can I connect an NGN line?

Only if the provider permits direct SIP registration on that connection. For an FD or TD router, use Wi-Fi. Mobile data alone serves only the host extension. Box cannot combine separate ISP networks. Test with your provider before relying on it.

## Privacy and current limits

**Box uses unencrypted SIP over UDP and RTP audio. Keep it on a trusted LAN and never forward its ports to the Internet.** The chat relay uses TLS and the host is trusted. End-to-end encryption is not guaranteed. Plus defaults to TLS and SRTP with compatible servers and supports administrator-issued device profiles. Local call logs and recordings have no separate encryption.

Internet roaming, IVR, queues, offline messaging, emergency calling and carrier video are outside this release. Testing used simulated traffic. Physical handsets, live carriers and direct WebRTC remain unverified.

## Notifications and updates

In Box open Setup, or in Plus open Settings → Advanced. Choose Notifications and updates. Check manually or opt into daily GitHub checks. GitHub receives connection metadata such as IP address. The check sends no account details or messages. Installation is manual.

Tap a chat alert to open the conversation. Alerts omit message text. Use Home to keep the session in the background. Force-stop, reboot, power restrictions or a network change may interrupt it.

## Technical notes and contributions

Both apps use PJSIP. Box prioritizes G.711 A-law and μ-law, G.722 and Opus where available. Plus also offers iLBC, GSM and Speex profiles. Actual codec selection depends on the build and peer. Report issues with device model, Android version, network type and reproducible steps. Remove passwords, pairing codes and personal data.

[GitHub Issues](https://github.com/trade110/QsipBox/issues) · [Qsip Box](pbx.c) · [Qsip Plus](mobile/) · [Android](BUILD.md) · [SIP](tests/interop-results.txt) · [Tests](tests/results-0.7.txt) · [Security](SECURITY.md) · [QR](DIRECTORY.md)

GPL v2 [COPYING](COPYING) · Vazirmatn [OFL](assets/OFL.txt) · [PJPROJECT 2.17, OpenSSL 3.5.5, Opus 1.5.2](vendor-src/SHA256SUMS)

### Developer notes

- [pbx.c](pbx.c) implements SIP registration, routing and audio bridging. [bridge.c](bridge.c) exposes the C engine through JNI.
- [Router.java](src/Router.java) supervises Android networking and service lifecycle. [Room.java](src/Room.java) carries chat and relay data. [Home.java](src/Home.java) hosts the bundled [Persian UI](assets/index.html).
- [Test results](tests/results.txt) and [Qsip compatibility results](tests/interop-results.txt) distinguish simulated traffic from handset testing.
- [Pairing demo](examples/pairing_demo.py) is an isolated offline experiment. QB2 codes are for Box only.

No production carrier, real handset, WAN media path or direct WebRTC connection has been validated. The preview uses fictional data. Please report reproducible issues with redacted logs, OS version and network type. Never attach live credentials or pairing codes.

[راهنمای فارسی نسخهٔ قدیمی](docs/guide-fa.md) · [طرح ارتباط از راه دور](docs/remote-fa.md) · [Version manifest](updates.json)
