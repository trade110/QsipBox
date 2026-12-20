# Qsip Box 0.8.0 and Qsip Plus 0.9.0

[Android downloads](downloads/) · [راهنمای فارسی](DIRECT-0.8.fa.md) · [Tests](tests/results-0.8.txt)

Install Box on the Android host. Install Plus on each user phone. Both are experimental ARM64 builds.

![Host IVR settings, Plus dialer and invitation screen](docs/roles.png)

## Invite a user

In Box create an extension and tap Create QR. Choose local mode on the same private Wi-Fi or Start direct hub on separate networks. In Plus open Team above the dialer and choose the image or scan the code. The SIP account scanner also recognizes QB2. Only the first successful connection redeems it. The operator verifies the person and grants access to other approved participants or disconnects them. Disconnection requires a new invitation. Keep Team visible for incoming calls. Messages are session-only.

A direct connection needs a reachable host on TCP 5100. Carrier NAT, inbound filtering, lack of an IPv6 route or a changed address can prevent connection. There is no external relay. TLS terminates on the host. Never publish SIP or RTP.

## SIP queue and IVR

Stop the PBX, open Settings → IVR and call queue, choose queue or voice menu, configure a unique service number (default 700), agents and timeout. Record a 2–30 second greeting for the voice menu. Mention the digit printed beside each selected agent. Zero or no selection sends the call to the first available agent. Routing all inbound trunks is optional and off by default. Answering to play the greeting can start billing.

Start the SIP PBX under Lines and network on trusted private Wi-Fi. Quick QR and direct mode run only the Box session service. Enter the separate credentials shown in each Box profile in Plus as a SIP account on UDP 5098. With a registered caller and another registered agent, dial 700 from the SIP dialer without a trunk. Send DTMF to select an agent. The queue uses FIFO for callers waiting for the same available agent and shares three slots with ringing and connected calls. Box invitation sessions do not grant SIP credentials, trunk privileges or queue membership.
