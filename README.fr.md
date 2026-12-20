# Qsip Box et Qsip Plus | Standard téléphonique et téléphone SIP sur Android

[فارسی](README.fa.md) · [English](README.md) · [العربية](README.ar.md) · **Français** · [Deutsch](README.de.md) · [简体中文](README.zh.md) · [Русский](README.ru.md)

> **Conçu pour briser les monopoles dans le monde**

Transformez un téléphone Android en petit standard pour la maison ou le bureau. Sur le même Wi-Fi privé, un collègue peut appeler votre poste, envoyer un message ou lancer un appel vidéo. Essayez ces fonctions sans louer de serveur, acheter de ligne ni créer de compte en ligne.

## Quelle application choisir ?

**Qsip Box** héberge le standard au poste 200 et permet aux invités de discuter par texte ou vidéo. **Qsip Plus** gère la voix sur quatre comptes SIP au maximum, y compris les postes de systèmes Issabel ou Asterisk compatibles.

## Télécharger les applications Android

[**Qsip Box 0.4.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/QsipBox-0.4.0-Plus.apk) · [**Qsip Plus 0.7.0**](https://raw.githubusercontent.com/trade110/QsipBox/main/downloads/Qsip-0.7.0-Plus.apk) · [SHA-256](downloads/SHA256SUMS)

Versions expérimentales pour Android 8 ou ultérieur, ARM64 et WebView à jour. Plus et Intl peuvent cohabiter avec des données séparées. Exportez vos enregistrements avant toute désinstallation.

![Qsip Box et Qsip Plus | Standard téléphonique et téléphone SIP sur Android](docs/intl.png)

## Fonctions de Qsip Box

- Le poste 200 appartient à l’hôte. Les postes 201 et 202 utilisent le Wi-Fi. Trois appels indépendants ont fonctionné en simulation avec des lignes et destinations distinctes. Un poste occupé ne dispose pas de file d’attente.
- Enregistrez jusqu’à cinq lignes SIP sur un réseau IPv4 actif. Réglez la destination entrante et les droits de sortie des invités par ligne. Choisissez la ligne sur l’hôte ou composez un préfixe de 91 à 95 avant le numéro national. Des frais opérateur peuvent s’appliquer.
- Les messages restent disponibles pendant la session. Pour la vidéo à deux, Box tente WebRTC puis peut passer par l’hôte à résolution réduite. Gardez l’application au premier plan. Chiffrement facultatif des réglages via Android Keystore.

## Fonctions de Qsip Plus

- Sélection du compte, mise en attente, transfert, DTMF, fusion de deux appels, messagerie vocale, mode Ne pas déranger et renvoi SIP 302 si le serveur le permet.
- Sélection de contacts du téléphone, carnet local et import du journal accessible depuis Android ou XML. Avec l’accord préalable de tous, enregistrez un appel individuel au format WAV. Exportez les fichiers ou programmez leur suppression après 7, 30 ou 90 jours.
- Indicateurs de niveau du micro et du haut-parleur, réglage du gain, annulation d’écho, réduction du bruit et détection du silence selon l’appareil et le codec.

## Premier appel avec deux téléphones

1. Reliez les deux téléphones à un Wi-Fi privé autorisant les échanges entre appareils. Sur le premier, ouvrez les réglages de Box, activez les postes Wi-Fi, laissez les lignes opérateur désactivées et démarrez le standard.
2. Dans Plus sur le second, utilisez un compte de test séparé. Autorisez l’ancien mode UDP dans Sécurité pour cet essai privé uniquement. Entrez l’IPv4 affichée par Box, le port UDP 5098, le poste 201 et son mot de passe SIP. Lisez l’avertissement sur l’absence de chiffrement. Appelez le 200 puis rappelez le 201 depuis l’hôte.
3. Pour le texte et la vidéo, ouvrez Box sur le second téléphone sans lancer un deuxième standard. Collez le code privé du poste 201 fourni dans la discussion de l’hôte. Gardez ce code secret. L’accès au chat est indépendant du compte SIP.

![Qsip Box · Premier appel avec deux téléphones](docs/preview.png)

## Puis-je raccorder une ligne NGN ?

L’opérateur doit autoriser l’enregistrement SIP direct sur cette connexion. Utilisez le Wi-Fi avec un routeur FD ou TD. Les données mobiles seules desservent le poste 200. Box ne combine pas plusieurs réseaux de fournisseurs. Testez votre ligne avec l’opérateur.

## Confidentialité et limites actuelles

**Dans Box, la signalisation SIP sur UDP et l’audio RTP circulent en clair. Utilisez un réseau local de confiance et n’exposez aucun port à Internet.** Le relais de discussion utilise TLS avec un hôte de confiance. Le chiffrement de bout en bout n’est pas garanti. Plus privilégie TLS et SRTP avec un serveur compatible et accepte les profils de certificat de l’administrateur. Journal et enregistrements sans chiffrement distinct.

Itinérance Internet, activation sécurisée par QR, serveur vocal interactif, files d’attente, livraison hors ligne, urgences et vidéo opérateur ne sont pas disponibles. Les essais utilisent des flux simulés. Téléphones physiques, lignes réelles et WebRTC direct restent à valider.

## Notifications et mises à jour

Dans Box, ouvrez les réglages. Dans Plus, ouvrez les réglages avancés. Choisissez Notifications et mises à jour. Vérifiez manuellement ou activez le contrôle quotidien facultatif. GitHub reçoit les métadonnées de connexion comme l’adresse IP, sans identifiants ni messages. Installation manuelle.

Touchez la notification pour ouvrir la conversation. Le texte du message reste masqué. Revenez à l’accueil pour conserver la session en arrière-plan. Un arrêt forcé, un redémarrage, l’économie d’énergie ou un changement de réseau peuvent l’interrompre.

## Technique et contributions

Les deux applications utilisent PJSIP. Box propose G.711 A-law et μ-law, G.722 et Opus si disponibles. Plus propose aussi iLBC, GSM et Speex. Le codec dépend de la compilation et du correspondant. Signalez le modèle, la version Android, le réseau et les étapes du problème. Retirez mots de passe, codes et données personnelles.

[GitHub Issues](https://github.com/trade110/QsipBox/issues) · [Qsip Box](pbx.c) · [Qsip Plus](mobile/) · [Android](BUILD.md) · [SIP](tests/interop-results.txt) · [Tests](tests/results.txt) · [Security](SECURITY.md) · [QR](examples/pairing_demo.py)

GPL v2 [COPYING](COPYING) · Vazirmatn [OFL](assets/OFL.txt) · [PJPROJECT 2.17, OpenSSL 3.5.5, Opus 1.5.2](vendor-src/SHA256SUMS)
