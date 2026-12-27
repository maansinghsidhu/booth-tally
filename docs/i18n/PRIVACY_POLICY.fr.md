# Politique de confidentialité — BoothTally

**Date d'entrée en vigueur :** 27 décembre 2026  
**Développeur :** Northfield Software LTD (Maani Singh)  
**Contact :** maanindersinghsidhu@gmail.com  
**Adresse :** 89 Queens Head Road, Birmingham, Royaume-Uni

## 1. Mode hors ligne prioritaire et absence de compte obligatoire
BoothTally fonctionne à 100 % hors ligne pour enregistrer les ventes, l'inventaire SKU, les frais de stand et les exports CSV. Aucune création de compte ni connexion n'est requise pour utiliser l'application principale.

## 2. Données stockées localement sur votre appareil
Les événements de marché, prix des SKU, coûts, niveaux de stock et registres de ventes sont stockés localement dans une base de données Room chiffrée et des préférences DataStore sur votre appareil.

## 3. Synchronisation cloud optionnelle et assistant IA (Pro)
- **Connexion Google facultative et synchronisation Cloud Firestore** : Activée uniquement si vous vous connectez explicitement avec Google dans les Paramètres. Les enregistrements synchronisés sont stockés dans Cloud Firestore sous votre ID utilisateur authentifié (`/users/{uid}/...`).
- **Conseiller Gemini** : N'envoie que des métriques anonymes de performance des SKU et une photo optionnelle du stand sélectionnée via le sélecteur de photos natif sans autorisation spéciale lors de l'appui sur "Analyser les performances sur le marché".
- **Google Play Billing** : Les abonnements et achats à vie sont traités en toute sécurité par Google Play. BoothTally ne voit ni ne stocke jamais les détails de votre carte bancaire.

## 4. Autorisations et publicités
BoothTally contient **zéro publicité**, **zéro traqueur tiers** et demande **zéro autorisation d'exécution sensible** (pas d'accès à la caméra, aux contacts ou à la localisation).

## 5. Suppression et contact
Vous pouvez vous déconnecter, effacer les données locales en vidant le stockage de l'application ou demander la suppression des données synchronisées dans le cloud à tout moment en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.
