# Security boundaries

Qsip Box 0.8.0 is a lab build. Keep SIP on an isolated, trusted LAN. The host accepts LAN extensions from the local IPv4 subnet. It authenticates registration and initial calls with SIP Digest. The carrier path relies on source IP, port and destination matching. UDP signaling and RTP are unencrypted. IP matching does not establish cryptographic peer identity.

Do not publish ports 5098/UDP, 5100/TCP or the 24000–24500 RTP range. Use unique lab credentials, keep outbound privileges disabled unless required and set carrier spending limits. QB2 images are single-use bearer invitations. Share privately. The first successful claimant can contact the host before approval. Verify their identity independently. The host can access relayed media and chat. Do not assume end-to-end encryption.

Plus updates use the existing signing certificate. Revoke a pending QR or disconnect the guest on the host. SIP credentials are separate. Rotate the SIP password if disclosed. Direct mode listens on TCP 5100 across interfaces. Use only on a controlled network with a restricted firewall. No independent security audit has been performed. No private signing material or live subscriber profile belongs in Git. Do not use this build process for a public production APK.

Report suspected issues privately to the maintainer. If private vulnerability reporting is available, use the Security tab. Otherwise open a minimal request for a private contact channel without sensitive details.
