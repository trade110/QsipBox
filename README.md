# Qsip Box and Qsip Plus

[دانلود برنامه‌های اندروید · Android downloads](downloads/README.md) · [Softphone source](mobile/) · [Build notes](BUILD.md)

**Qsip Box 0.4.0** hosts a small Android PBX and local chat. **Qsip 0.7.0** is a separate SIP voice client. Both offer Persian, English, Arabic, French, German, Simplified Chinese and Russian.

- Open **Setup** in Box or **Settings → Advanced** in Qsip, then **Notifications and updates**. Check now or enable daily checks. Android schedules checks when network is available. The alert links to the download page and installation is manual.
- Daily checks are off by default. When enabled, the app requests a public version file from GitHub. No account credentials, extensions, contacts or message bodies are sent with the check. GitHub receives normal connection metadata, including IP address.
- Box hosts and guests can receive private message alerts during a live LAN session. Tapping an alert opens the conversation. Messages are session-only. No cloud push, offline delivery or cross-network roaming.
- An ongoing notification supports each active background session. Use Home to leave the screen. Stop the PBX, leave guest chat, or disconnect SIP accounts to end the corresponding service. Force-stop, reboot, Android power management and network changes can interrupt service. Video needs the app in front. These are test builds, without a guarantee of continuous uptime or end-to-end encryption.

![Six localized screens](docs/intl.png)

[راهنمای فارسی](docs/guide-fa.md) · [اتصال Qsip و طرح QR](docs/remote-fa.md) · [Build and tests](BUILD.md) · [Security](SECURITY.md)

![Qsip Box dashboard, dialer and chat with simulated accounts](docs/preview.png)

## مرکز تلفن روی اندروید

نسخهٔ آزمایشی ۰٫۴٫۰ برای اندروید ۸ به بالا، ARM64 و WebView به‌روز ساخته شده است. گوشی میزبان داخلی ۲۰۰ است. برای شروع، اتصال اپراتور را خاموش بگذارید و روی وای‌فای خصوصی یک حساب SIP در گوشی دیگر با شمارهٔ ۲۰۱ بسازید. آدرس و رمز را از «مشخصات اتصال گوشی‌های دیگر» بگیرید و ۲۰۰ را شماره‌گیری کنید.

**هشدار امنیتی** سیگنال و صدای تماس SIP این نسخه رمزگذاری نمی‌شوند. هیچ پورتی را مستقیماً به اینترنت باز نکنید. اسکن QR امن برای حساب SIP هنوز در برنامه وجود ندارد.

## Core PBX capabilities

| Function | Scope |
| --- | --- |
| Voice switchboard | Built-in 200 plus two remote LAN extensions 201 and 202 |
| Carriers | Up to five IPv4 SIP registrations on one active network, independent inbound routing and outbound permissions |
| Capacity | Three independent calls in loopback tests, one per extension and per trunk. A busy destination has no queue |
| Outbound selection | Host dialer or prefixes 91 through 95 before a national number. External calling for LAN clients is opt-in |
| Voice | PJSIP, UDP Digest registration, RTP, PCMA, PCMU, G.722 and Opus when compiled in |
| Local chat and video | Separate Box-to-Box sessions over trusted Wi-Fi, TLS relay and WebRTC attempt with lower-resolution relay fallback |
| Storage | Optional encrypted settings using Android Keystore. Temporary chat history |
| Out of scope | Public SIP exposure, remote enrollment, IVR, queue, recording, emergency calling and carrier video |

### Try it without a carrier

1. Build the lab APK using [BUILD.md](BUILD.md). Install it on the host, grant microphone and notification permissions and enable LAN extensions on private Wi-Fi.
2. Start the switchboard with SIP trunks disabled. Open the connection details on the host.
3. Register a SIP client on the same subnet with the displayed host IPv4, UDP port 5098, extension 201 and its individual SIP secret. Call 200 and test both directions. Use a separate lab profile.
4. For chat or video, run Qsip Box on the second phone without starting its switchboard. Join from the chat tab with the private pairing string. It does not register a SIP account.

A carrier must permit direct SIP registration from the chosen connection. Multiple ISP-specific access networks are not combined. The SIM-only mode serves the handset extension. The host rejects VPN transport and checks the local subnet. A generic VPN or QR alone cannot guarantee remote audio.

### Project map and verification

- [pbx.c](pbx.c) implements SIP registration, routing and audio bridging. [bridge.c](bridge.c) exposes the C engine through JNI.
- [Router.java](src/Router.java) supervises Android networking and service lifecycle. [Room.java](src/Room.java) carries chat and relay data. [Home.java](src/Home.java) hosts the bundled [Persian UI](assets/index.html).
- [Test results](tests/results.txt) and [Qsip compatibility results](tests/interop-results.txt) distinguish simulated traffic from handset testing.
- [Pairing demo](examples/pairing_demo.py) is an isolated offline experiment. It has no production endpoint, SIP credentials or Android scanner.

No production carrier, real handset, WAN media path or direct WebRTC connection has been validated. The preview uses fictional data. Please report reproducible issues with redacted logs, OS version and network type. Never attach live credentials or pairing codes.

### License and dependencies

See [COPYING](COPYING) for the project's GPL v2 terms and [OFL](assets/OFL.txt) for Vazirmatn. PJPROJECT 2.17, OpenSSL 3.5.5 and Opus 1.5.2 retain their upstream licenses. Source archives are fetched separately and checked against [SHA256SUMS](vendor-src/SHA256SUMS). This repository contains the Box project. Qsip Mobile is a separate client.
