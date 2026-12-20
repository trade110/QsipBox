# Qsip Box und Qsip Plus | Android-Telefonanlage und SIP-Softphone

[فارسی](README.fa.md) · [English](README.md) · [العربية](README.ar.md) · [Français](README.fr.md) · **Deutsch** · [简体中文](README.zh.md) · [Русский](README.ru.md)

> **Entwickelt, um weltweit Monopole zu brechen**

Machen Sie ein Android-Telefon zur kleinen Telefonanlage für Büro oder Zuhause. Im selben privaten WLAN können Sie Nebenstellen anrufen, Nachrichten senden und Videogespräche führen. Zum Ausprobieren brauchen Sie weder Mietserver noch Telefonanschluss oder Cloud-Konto.

## Welche App brauche ich?

**Qsip Box** betreibt die Anlage auf Nebenstelle 200 (Standard) und ermöglicht Gästen Chat und Video. **Qsip Plus** bietet Sprachtelefonie mit bis zu vier SIP-Konten, auch an kompatiblen Issabel- oder Asterisk-Anlagen.

## Android-Apps herunterladen

[**Qsip Box 0.7.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/QsipBox-0.7.0-Plus.apk) · [**Qsip Plus 0.8.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/Qsip-0.8.0-Plus.apk) · [SHA-256](downloads/SHA256SUMS)

In den Einstellungen Nebenstellen anlegen und bearbeiten, Audio- und Videocodecs sowie stille Benachrichtigungen wählen. Neben dem Gast QR erstellen antippen. Bei Bedarf die lokale Zentrale starten. Der Code wird vor der Anzeige geprüft.

![Qsip Box 0.7.0](docs/settings07.png)

Testversionen für Android ab Version 8, ARM64 und aktuelles WebView. Plus und Intl verwenden getrennte Daten und können gleichzeitig installiert sein. Exportieren Sie Aufnahmen vor der Deinstallation.

![Qsip Box und Qsip Plus | Android-Telefonanlage und SIP-Softphone](docs/intl.png)

## Funktionen von Qsip Box

- Ein Hauptgerät und bis zu acht WLAN-Gäste. Eindeutige Nummern mit 1–8 Ziffern ohne führende Null. Acht Registrierungen und drei unabhängige Gespräche wurden simuliert. Keine Warteschlange.
- Bis zu fünf SIP-Leitungen in einem aktiven IPv4-Netz. Pro Leitung lassen sich Anrufziel und ausgehende Berechtigung für Gäste einstellen. Leitung am Hauptgerät wählen oder der nationalen Rufnummer 91 bis 95 voranstellen. Anbietergebühren sind möglich.
- Nachrichten bleiben für die laufende Sitzung erhalten. Für Video zu zweit versucht Box zunächst WebRTC. Bei Bedarf kann das Hauptgerät Video mit geringerer Auflösung weiterleiten. App für Video im Vordergrund lassen. Einstellungen optional mit Android Keystore verschlüsseln.

## Funktionen von Qsip Plus

- Kontowahl, Halten, Vermitteln, DTMF, Zusammenführen zweier Gespräche, Mailbox, Nicht stören und Rufumleitung per SIP 302 bei Serverunterstützung.
- Telefonkontakte auswählen, Kontakte lokal speichern und zugängliche Anruflisten aus Android oder XML importieren. Einzelgespräche mit vorheriger Zustimmung aller als WAV aufnehmen. Dateien exportieren oder nach 7, 30 oder 90 Tagen automatisch löschen.
- Pegelanzeige für Mikrofon und Lautsprecher, Verstärkung, Echounterdrückung, Rauschminderung und Stilleerkennung je nach Gerät und Codec.

## Erster Anruf mit zwei Geräten

1. Alle Geräte mit demselben vertrauenswürdigen privaten WLAN verbinden. In Box unter Einrichten die Nebenstellen verwalten. Das Hauptgerät ist mit einem Stern markiert. Gäste hinzufügen und ohne Anbieter starten.
2. Im Gastprofil einen einmaligen QR-Code erstellen und privat teilen oder als PNG speichern. Auf dem zweiten Handy mit Qsip Box 0.7.0 scannen oder das Bild aus der Galerie öffnen.
3. Der Gast erreicht sofort die Zentrale. Kontakte zu freigegebenen Gästen erlauben oder die Verbindung trennen. Danach ist ein neuer Code nötig. Lokale SIP-Daten in Plus separat von Hand eintragen.

Unter erweiterten Einstellungen die direkte Zentrale ohne Amtsleitung oder externen Vermittler starten. Sprache, Video und Chat benötigen eine erreichbare Telefonadresse über TCP 5100. Netzfilter, NAT oder Adresswechsel können die Verbindung verhindern.

![Qsip Box · Erster Anruf mit zwei Geräten](docs/direct.png)

## Kann ich eine NGN-Leitung nutzen?

Der Anbieter muss direkte SIP-Registrierung über den gewählten Zugang erlauben. Bei FD- oder TD-Routern WLAN verwenden. Reine Mobilfunkdaten bedienen nur die Nebenstelle des Hauptgeräts. Box bündelt keine getrennten Anbieternetze. Prüfen Sie den Anschluss mit Ihrem Anbieter.

## Datenschutz und Grenzen

**Box überträgt SIP über UDP und RTP-Audio unverschlüsselt. Nur im vertrauenswürdigen LAN nutzen und keine Ports ins Internet freigeben.** Der Chat nutzt TLS über das vertrauenswürdige Hauptgerät. Ende-zu-Ende-Verschlüsselung ist nicht garantiert. Plus nutzt standardmäßig TLS und SRTP mit kompatiblen Servern und unterstützt Zertifikatsprofile der Administration. Anruflisten und Aufnahmen sind nicht separat verschlüsselt.

Internet-Roaming, Sprachmenüs, Warteschlangen, Offline-Zustellung, Notrufe und Anbietervideo fehlen in dieser Version. Die Tests nutzten simulierten Verkehr. Reale Geräte, Betreiberleitungen und direkte WebRTC-Verbindungen sind noch ungeprüft.

## Benachrichtigungen und Updates

In Box unter Einrichten oder in Plus unter Optionen → Erweitert den Punkt Benachrichtigungen und Updates öffnen. Manuell prüfen oder die tägliche Prüfung aktivieren. GitHub erhält Verbindungsdaten wie die IP-Adresse. Kontodaten und Nachrichten werden nicht übermittelt. Installation von Hand.

Antippen öffnet den Chat. Der Nachrichtentext bleibt verborgen. Mit der Home-Taste läuft die Sitzung im Hintergrund weiter. Erzwungener Stopp, Neustart, Energiesparen oder Netzwechsel können sie unterbrechen.

## Technik und Mitarbeit

Beide Apps nutzen PJSIP. Box unterstützt je nach Build G.711 A-law und μ-law, G.722 und Opus. Plus bietet zusätzlich iLBC, GSM und Speex. Die Codec-Wahl hängt auch von der Gegenstelle ab. Für Fehlerberichte Gerätemodell, Android-Version, Netztyp und Schritte zur Reproduktion angeben. Passwörter, Codes und persönliche Daten entfernen.

[GitHub Issues](https://github.com/trade110/QsipBox/issues) · [Qsip Box](pbx.c) · [Qsip Plus](mobile/) · [Android](BUILD.md) · [SIP](tests/interop-results.txt) · [Tests](tests/results-0.7.txt) · [Security](SECURITY.md) · [QR](DIRECTORY.md)

GPL v2 [COPYING](COPYING) · Vazirmatn [OFL](assets/OFL.txt) · [PJPROJECT 2.17, OpenSSL 3.5.5, Opus 1.5.2](vendor-src/SHA256SUMS)
