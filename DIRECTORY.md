# Qsip Box 0.6.0 · Android test build

[راهنمای فارسی](DIRECT-0.6.fa.md) · [Download](downloads/) · [Test coverage](tests/results-0.6.txt)

Install Box 0.6.0 on both devices. Give each guest a unique number of 1–8 digits without a leading zero. For a local group use Internal only on trusted private Wi-Fi. For a separate trunk-free direct session choose Advanced settings → Start direct hub. Both modes run on the Android host.

1. Open a guest profile, create a one-use QR and share it privately or save the PNG. On the other phone, use Qsip Box 0.6.0 to scan it or open the image from the gallery.
2. The guest can contact the host immediately. Approve access to other approved guests or disconnect. After disconnection, issue a new invitation. For local SIP in Qsip Plus, enter the separate account details manually.
3. Invitations default to 10 minutes. The host has 5 minutes by default to approve the first connection. Change either limit before issuing a new QR. Regeneration invalidates the previous invitation for that guest.

![Illustrative QR, approval and conversation screens](docs/direct.png)

Advanced settings → Start direct hub runs on the phone without a trunk or external relay. Direct voice, video and chat require a reachable phone address on TCP 5100. Carrier NAT, filtering or an address change can prevent connection. The QR contains the endpoint, a temporary token, a slot and a certificate fingerprint. The first successful claimant consumes the code. Confirm their identity independently. TLS protects the guest-to-host link. The host can access messages and relayed media. Keep SIP and RTP private. A Box disconnect does not revoke separate SIP accounts.

These tests used local processes, simulated media and browser mocks. No physical phone, carrier path or public Internet connection was verified.
