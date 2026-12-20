# Qsip Box et Qsip Plus | Standard téléphonique et téléphone SIP sur Android

[فارسی](README.fa.md) · [English](README.md) · [العربية](README.ar.md) · **Français** · [Deutsch](README.de.md) · [简体中文](README.zh.md) · [Русский](README.ru.md)

> **Conçu pour briser les monopoles dans le monde**

Installez Qsip Box sur le téléphone administrateur et Qsip Plus sur ceux des utilisateurs pour SIP, messages, voix et vidéo.

## Quelle application choisir ?

[Qsip Box 0.8.0 · Qsip Plus 0.9.0](DIRECTORY.md) · [راهنمای فارسی](DIRECT-0.8.fa.md)

## Télécharger les applications Android

[**Qsip Box 0.8.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/QsipBox-0.8.0-Plus.apk) · [**Qsip Plus 0.9.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/Qsip-0.9.0-Plus.apk) · [SHA-256](downloads/SHA256SUMS)

Dans Réglages, gérez les postes, les codecs audio et vidéo et les alertes silencieuses. Touchez Créer un QR à côté du poste invité. Démarrez le centre local si nécessaire. Le code est relu avant affichage.

![Qsip Box · Qsip Plus](docs/roles.png)

Versions expérimentales pour Android 8 ou ultérieur, ARM64 et WebView à jour. Plus et Intl peuvent cohabiter avec des données séparées. Exportez vos enregistrements avant toute désinstallation.

![Qsip Box et Qsip Plus | Standard téléphonique et téléphone SIP sur Android](docs/intl.png)

## Fonctions de Qsip Box

- Huit invités maximum. Trois places SIP, file comprise. Enregistrez le message vocal, choisissez les agents et composez le 700 via SIP.
- Enregistrez jusqu’à cinq lignes SIP sur un réseau IPv4 actif. Réglez la destination entrante et les droits de sortie des invités par ligne. Choisissez la ligne sur l’hôte ou composez un préfixe de 91 à 95 avant le numéro national. Des frais opérateur peuvent s’appliquer.
- Les messages restent disponibles pendant la session. Pour la vidéo à deux, Box tente WebRTC puis peut passer par l’hôte à résolution réduite. Gardez l’application au premier plan. Chiffrement facultatif des réglages via Android Keystore.

## Fonctions de Qsip Plus

- Sélection du compte, mise en attente, transfert, DTMF, fusion de deux appels, messagerie vocale, mode Ne pas déranger et renvoi SIP 302 si le serveur le permet.
- Sélection de contacts du téléphone, carnet local et import du journal accessible depuis Android ou XML. Avec l’accord préalable de tous, enregistrez un appel individuel au format WAV. Exportez les fichiers ou programmez leur suppression après 7, 30 ou 90 jours.
- Indicateurs de niveau du micro et du haut-parleur, réglage du gain, annulation d’écho, réduction du bruit et détection du silence selon l’appareil et le codec.

## Premier appel avec deux téléphones

1. Connectez les téléphones au même Wi-Fi privé de confiance. Dans les réglages de Box, ouvrez Gérer les postes. L’étoile indique l’hôte. Ajoutez les invités et démarrez en mode interne sans opérateur.
2. Dans Plus, ouvrez Équipe au-dessus du clavier puis scannez le QR unique ou choisissez son image.
3. L’invité peut joindre l’hôte immédiatement. Autorisez les échanges avec les invités approuvés ou déconnectez-le. Après déconnexion, créez une nouvelle invitation. Saisissez séparément les paramètres SIP locaux dans Plus.

Démarrez le centre direct dans les réglages avancés, sans ligne ni relais externe. Voix, vidéo et chat nécessitent une adresse joignable sur TCP 5100. Le filtrage, le NAT ou un changement d’adresse peuvent bloquer la connexion.

![Qsip Box · Premier appel avec deux téléphones](docs/direct.png)

## Puis-je raccorder une ligne NGN ?

L’opérateur doit autoriser l’enregistrement SIP direct sur cette connexion. Utilisez le Wi-Fi avec un routeur FD ou TD. Les données mobiles seules desservent le poste de l’hôte. Box ne combine pas plusieurs réseaux de fournisseurs. Testez votre ligne avec l’opérateur.

## Confidentialité et limites actuelles

**Dans Box, la signalisation SIP sur UDP et l’audio RTP circulent en clair. Utilisez un réseau local de confiance et n’exposez aucun port à Internet.** Le relais de discussion utilise TLS avec un hôte de confiance. Le chiffrement de bout en bout n’est pas garanti. Plus privilégie TLS et SRTP avec un serveur compatible et accepte les profils de certificat de l’administrateur. Journal et enregistrements sans chiffrement distinct.

Une adresse joignable est nécessaire. Les appareils réels et les liaisons opérateur restent à tester.

## Notifications et mises à jour

Dans Box, ouvrez les réglages. Dans Plus, ouvrez les réglages avancés. Choisissez Notifications et mises à jour. Vérifiez manuellement ou activez le contrôle quotidien facultatif. GitHub reçoit les métadonnées de connexion comme l’adresse IP, sans identifiants ni messages. Installation manuelle.

Touchez la notification pour ouvrir la conversation. Le texte du message reste masqué. Revenez à l’accueil pour conserver la session en arrière-plan. Un arrêt forcé, un redémarrage, l’économie d’énergie ou un changement de réseau peuvent l’interrompre.

## Technique et contributions

Les deux applications utilisent PJSIP. Box propose G.711 A-law et μ-law, G.722 et Opus si disponibles. Plus propose aussi iLBC, GSM et Speex. Le codec dépend de la compilation et du correspondant. Signalez le modèle, la version Android, le réseau et les étapes du problème. Retirez mots de passe, codes et données personnelles.

[GitHub Issues](https://github.com/trade110/QsipBox/issues) · [Qsip Box](pbx.c) · [Qsip Plus](mobile/) · [Android](BUILD.md) · [SIP](tests/interop-results.txt) · [Tests](tests/results-0.8.txt) · [Security](SECURITY.md) · [QR](DIRECTORY.md)

GPL v2 [COPYING](COPYING) · Vazirmatn [OFL](assets/OFL.txt) · [PJPROJECT 2.17, OpenSSL 3.5.5, Opus 1.5.2](vendor-src/SHA256SUMS)
