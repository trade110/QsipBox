# Qsip Box 0.7.0 · Android test build

[راهنمای فارسی](DIRECT-0.7.fa.md) · [Download](downloads/) · [Test coverage](tests/results-0.7.txt)

Install Box 0.7.0 on both devices. Give each guest a unique number of 1–8 digits without a leading zero. For a local group use Internal only on trusted private Wi-Fi. For a separate trunk-free direct session choose Advanced settings → Start direct hub. Both modes run on the Android host.

1. Open a guest profile, create a one-use QR and share it privately or save the PNG. On the other phone, use Qsip Box 0.7.0 to scan it or open the image from the gallery.
2. The guest can contact the host immediately. Approve access to other approved guests or disconnect. After disconnection, issue a new invitation. For local SIP in Qsip Plus, enter the separate account details manually.
3. Invitations default to 10 minutes. The host has 5 minutes by default to approve the first connection. Change either limit before issuing a new QR. Regeneration invalidates the previous invitation for that guest.

![Illustrative QR, approval and conversation screens](docs/direct.png)

Advanced settings → Start direct hub runs on the phone without a trunk or external relay. Direct voice, video and chat require a reachable phone address on TCP 5100. Carrier NAT, filtering or an address change can prevent connection. The QR contains the endpoint, a temporary token, a slot and a certificate fingerprint. The first successful claimant consumes the code. Confirm their identity independently. TLS protects the guest-to-host link. The host can access messages and relayed media. Keep SIP and RTP private. A Box disconnect does not revoke separate SIP accounts.

These tests used local processes, simulated media and browser mocks. No physical phone, carrier path or public Internet connection was verified.

## Settings in 0.7.0

Use Settings to create and edit extensions, rank SIP audio codecs, choose WebRTC preferences and manage quiet message alerts. Tap Create QR beside a guest. If the hub is off, start a local Box-only session from that dialog. The app waits for the listener and decodes the QR before displaying it.

Quick start runs only the Box service on private Wi-Fi. For SIP use Settings → Lines and network. SIP codec enablement and priority apply at startup. WebRTC preferences depend on device and peer support. Media via the phone uses PCM 8/16 bit and JPEG or WebP with a compatible peer. Chat history stays in memory. Android may still show the foreground-service indicator.
