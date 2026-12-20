# Security boundaries

Qsip Box 0.5.0 is a lab build. Keep SIP on an isolated, trusted LAN. The host accepts LAN extensions from the local IPv4 subnet. It authenticates registration and initial calls with SIP Digest. The carrier path relies on source IP, port and destination matching. UDP signaling and RTP are unencrypted. IP matching does not establish cryptographic peer identity.

Do not publish ports 5098/UDP, 5100/TCP or the 24000–24500 RTP range. Use unique lab credentials, keep outbound privileges disabled unless required and set carrier spending limits. Existing chat codes contain reusable access material. Treat them as passwords. Keep them out of logs, screenshots and QR services. The host can access relayed media and chat. Do not assume end-to-end encryption.

Plus updates use the existing signing certificate. QR codes contain reusable secrets. Rotate credentials and restart the PBX to revoke them. No private signing material or live subscriber profile belongs in Git. Do not use this build process for a public production APK.

Report suspected issues privately to the maintainer. If private vulnerability reporting is available, use the Security tab. Otherwise open a minimal request for a private contact channel without sensitive details.
