# BoothTally — POS de foire artisanale et suivi de rentabilité en direct

**Enregistrez chaque vente hors ligne. Voyez vos frais de stand s'amortir en direct.**

BoothTally est une application Android conçue spécifiquement pour les créateurs, céramistes, ciriers, bijoutiers et marchands de marchés travaillant dans des zones sans réseau cellulaire.

## Fonctionnalités clés
- **Pavé tactile à un pouce** : Matrice de tuiles SKU tactiles à fort contraste avec décrémentation de stock atomique et annulation en 1 appui.
- **Thermomètre de rentabilité en direct** : Jauge Compose `Canvas` personnalisée suivant les jalons de `Frais et voyage couverts` -> `COGS couvert` -> `Zone de profit net`.
- **Niveau gratuit 100% hors ligne** : Zéro connexion obligatoire, zéro publicité, lancement à froid instantané, répartition Espèces, Carte et Venmo, alertes de stock bas et export CSV/texte.
- **Niveau Pro (Google Play Billing v8)** :
  - **Conseiller de réapprovisionnement et prix Gemini 2.5 Flash** (analyse la vitesse de vente et une photo optionnelle du stand, avec solution de secours hors ligne).
  - **Connexion Google facultative et synchronisation cloud multi-appareil** entre assistants.
  - **PDF de P&L de saison et taxes prêt pour le comptable**.
- **Superpouvoirs natifs Android** : Widget d'écran d'accueil/verrouillage Jetpack Glance + raccourcis d'application.

## Compilation et vérification
La CI Cloud exécute `./gradlew spotlessCheck detekt lintDebug testDebugUnitTest` et KVM Maestro E2E sur GitHub Actions.
