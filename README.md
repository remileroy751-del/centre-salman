# Centre Salman Al Farissy — Application Android

Application mobile Android (Kotlin + Jetpack Compose) pour le Centre Salman Al Farissy :
plateforme d'éducation islamique et académique, de la crèche à l'université.

## ✨ Fonctionnalités incluses

- **Splash screen** : le logo s'affiche en grand pendant 5 secondes à l'ouverture,
  avec la photo de la mosquée (fournie) en arrière-plan, légèrement floutée et
  assombrie pour rester lisible.
- **Première ouverture** : proposition de **Se connecter** ou **S'inscrire**.
- **Deux parcours d'inscription** :
  - **Parent / Tuteur** : crée un compte puis inscrit un ou plusieurs enfants
    (crèche, primaire, secondaire, ou même université). Chaque enfant reçoit un
    **code d'accès personnel** (utilisé aussi par le parent pour le suivre).
  - **Étudiant d'université** : s'inscrit **lui-même** (uniquement possible au
    niveau université), choisit sa filière et son université, et devient son
    propre tuteur.
- **Tableau de bord parent** : liste des enfants inscrits, accès rapide à
  l'espace de chacun.
- **Espace apprenant** : cours par niveau, évaluations hebdomadaires en QCM
  (chronométrées, corrigées automatiquement), notes et bulletin, paiements
  (frais d'inscription et de scolarité, devise configurable : XOF / EUR / USD).
- **Design** inspiré des couleurs du logo : vert profond, bleu marine (hijab),
  or (accents), fond crème.
- **Sécurité** : mots de passe hachés avec PBKDF2-HMAC-SHA256 (sel aléatoire,
  120 000 itérations) — aucun mot de passe n'est stocké en clair.
- **Données locales** : Room (SQLite) + DataStore, entièrement fonctionnel
  hors-ligne pour cette première version (aucun serveur requis).

> ℹ️ Cette version utilise une base de données **locale** (sur l'appareil).
> Pour un vrai centre avec plusieurs appareils/utilisateurs, il faudra brancher
> un backend (API + base de données serveur) à la place du `Repository` local
> — l'architecture (Repository/DAO) a été pensée pour rendre cette évolution
> simple plus tard.

## 📁 Structure du projet

```
app/
  src/main/java/com/salmanalfarissy/centre/
    data/              → Entités Room, DAO, Repository, hachage mot de passe
    ui/theme/          → Couleurs, typographie (palette du logo)
    ui/navigation/      → Routes et graphe de navigation
    ui/screens/         → Tous les écrans (Splash, Login, Register, Dashboard, ...)
  src/main/res/         → Icônes, logo, thèmes XML
.github/workflows/       → Compilation automatique de l'APK via GitHub Actions
```

## 🚀 Compiler l'APK via GitHub (sans installer Android Studio)

1. Créez un nouveau dépôt GitHub (public ou privé).
2. Poussez tout le contenu de ce dossier à la racine du dépôt :
   ```bash
   git init
   git add .
   git commit -m "Première version - Centre Salman Al Farissy"
   git branch -M main
   git remote add origin https://github.com/VOTRE-COMPTE/VOTRE-DEPOT.git
   git push -u origin main
   ```
3. Allez dans l'onglet **Actions** de votre dépôt GitHub : le workflow
   **"Compiler l'APK - Centre Salman Al Farissy"** se lance automatiquement.
4. Une fois terminé (icône verte ✅), ouvrez le run et téléchargez l'artefact
   **`CentreSalmanAlFarissy-debug`** (ou `-release-unsigned`) : c'est votre
   fichier `.apk` à installer sur un téléphone Android.

> Le workflow compile aussi bien une version **debug** (installable directement)
> qu'une version **release non signée** (à signer vous-même avant publication
> sur le Play Store, avec `apksigner` ou Android Studio).

## 🛠️ Compiler en local (optionnel, avec Android Studio)

1. Ouvrez le dossier du projet dans **Android Studio** (Koala ou plus récent).
2. Laissez Gradle synchroniser (téléchargement automatique des dépendances).
3. Cliquez sur **Run ▶** ou **Build > Build Bundle(s)/APK(s) > Build APK(s)**.

## 🔧 Prochaines étapes suggérées

- Brancher un vrai backend (API REST ou Firebase) pour synchroniser les
  comptes, cours et notes entre plusieurs appareils.
- Ajouter un espace **Administration** (créer les cours, importer les
  questions de QCM, gérer les niveaux/filières).
- Intégrer un vrai moyen de paiement (Mobile Money, carte bancaire) à la place
  de la simulation actuelle des paiements.
- Ajouter les notifications push (rappel d'évaluation hebdomadaire, résultats).
