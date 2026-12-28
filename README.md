# Produits électroniques (Android Java + XML)

Application Android native de catalogue e-commerce développée en Java et XML. Elle affiche des produits électroniques récupérés en direct depuis l'API MicroMagma, propose la recherche, le filtrage par catégorie, le tri, une fiche produit détaillée ainsi que des interactions utilisateur persistées localement.

## Fonctionnalités

- Affichage du catalogue en grille responsive (`RecyclerView` et `GridLayoutManager`) : 2 colonnes sur téléphone et 3 colonnes sur tablette (`sw600dp`).
- Chargement des données réelles depuis l'API MicroMagma (`https://micromagma.ma/api/products/criteria`) sans catalogue simulé : analyse des réponses paginées (`content`), recherche plein texte (`search`) avec repli par marque (`brandName`), support des bornes de prix (`minPrice`, `maxPrice`) et des images `imageUrl`.
- Recherche en direct sur le catalogue avec délai de temporisation (`400 ms`) pour limiter les requêtes réseau, bouton d'effacement et prise en charge de la touche recherche du clavier.
- Filtrage par catégorie via une feuille inférieure (`BottomSheetDialog`) : Smartphones (`smartphones`), Tablettes (`tablettes`), Watches (`smartwatches`), PCs & Macs (`laptops`), Consoles (`consoles`), TV (`tv`).
- Tri des produits affichés : prix croissant, prix décroissant et mieux notés.
- Chargement et mise en cache des images produits en `fitCenter` avec `Glide`.
- Partage d'un produit (nom, prix et lien MicroMagma) via l'intention système Android `ACTION_SEND`.
- Écran de détail produit comprenant : boutons retour et partage, grande image du produit, nom, prix, note moyenne si disponible, boutons J'aime et Je n'aime pas, lecteur YouTube 16:9 lorsque le produit possède un identifiant vidéo, aperçu, caractéristiques techniques dynamiques (libellé à gauche, valeur à droite) et liste des commentaires.
- Interactions J'aime et Je n'aime pas exclusives avec mise à jour immédiate des compteurs et animations de 300 ms : agrandissement du cœur rouge pour J'aime (`OvershootInterpolator`) et légère rotation du pouce noir pour Je n'aime pas.
- Ajout de commentaire via une boîte de dialogue (`MaterialAlertDialogBuilder`) limitée à 280 caractères, avec compteur en direct, désactivation du bouton Publier lorsque le champ est vide et affichage des avis du plus récent au plus ancien.
- Sauvegarde locale des J'aime, Je n'aime pas et commentaires de l'utilisateur via `SharedPreferences`.
- Gestion explicite des états d'interface : indicateur de chargement centré, message « Aucun produit trouvé », message « Impossible de charger les produits » avec bouton « Réessayer », message lorsqu'il n'y a aucun commentaire, et masquage automatique des données absentes (note, vidéo, aperçu ou caractéristiques).

## Interface et charte graphique

L'application utilise exclusivement un thème clair sans dégradés :

- Fond des écrans : `#F1F1F1`
- Surfaces (cartes, barre de recherche, fenêtres) : `#FFFFFF`
- Texte principal : `#161616`
- Texte secondaire (prix, dates, icônes inactives) : `#6B6B6B`
- Accent principal (filtre et actions principales) : `#F0541E`
- J'aime actif : `#E8202A`
- Étoiles de notation : `#FFC107`

Typographie système Roboto (`sans-serif`, `sans-serif-medium`), grille d'espacement de 8 dp, cartes plates avec coins de 16 dp, barre de recherche de 28 dp, bouton filtre de 12 dp, fenêtres de 20 dp et zones tactiles d'au moins 48 dp.

## Architecture du projet

Le code Java suit une séparation claire des responsabilités dans le package `com.estem.projetrecapcours` :

- `MainActivity.java` : écran principal en grille, barre supérieure, recherche, feuille de filtres, menu de tri et états d'affichage.
- `ActiviteDetailProduit.java` : écran de détail produit, partage, interactions synchronisées, lecteur vidéo et ajout de commentaire.
- `modele/Article.java` : modèle de produit (identifiant, SKU, URL d'image, URL produit, titre, catégorie, prix, marque, note, nombre d'avis, description, vidéo éventuelle et caractéristiques techniques).
- `contrats/` : interfaces de découplage (`SourceArticles`, `EcouteurSelectionArticle`, `FormateurDate`).
- `controleur/` : logique applicative (`ControleurAccueil`, `ControleurDetailProduit`).
- `services/` :
  - `FournisseurArticlesMicromagma.java` : requêtes HTTPS asynchrones vers l'API MicroMagma (`/api/products/criteria`) et mise en cache mémoire.
  - `ParseurMicromagma.java` : extraction des produits paginés, couleurs, prix minimum, caractéristiques techniques et avis éventuels.
  - `GestionnaireInteractionsProduits.java` : persistance locale des interactions utilisateur avec `SharedPreferences`.
  - `ConstructeurHtmlYoutube.java` : génération sécurisée de l'intégration HTML YouTube.
  - `FormateurDateFrancais.java` : formatage des dates ISO en français.
- `vue/` :
  - `AdaptateurListeArticles.java` et `PorteurVueArticle.java` : adaptateur `RecyclerView` et `ViewHolder` des cartes produits.
  - `AfficheurDetailProduit.java` : remplissage dynamique de la fiche produit et des commentaires.
  - `DialogueCommentaire.java` : popup d'ajout d'avis.
  - `AnimateurParticulesAction.java` : animations des boutons J'aime et Je n'aime pas.
  - `AfficheurEtoiles.java` : rendu des notes en étoiles.
  - `DecorateurGrilleArticles.java` : espacement uniforme de la grille.
  - `PartageProduit.java` : partage système Android.
  - `ConfigureurLecteurYoutube.java` : configuration du `WebView` vidéo.

Les ressources Android se trouvent dans `app/src/main/res/` :

- `layout/` : écrans principal et détail, carte produit, feuille de filtres, ligne de catégorie, ligne de caractéristique, élément de commentaire et popup d'avis.
- `drawable/` : icônes vectorielles Material (contour et remplies) et formes de fond.
- `values/` et `values-sw600dp/` : couleurs, dimensions, chaînes en français, thèmes et nombre de colonnes responsive.

## Prérequis techniques

- Android Studio (compatible avec Android Gradle Plugin 8.10.1)
- Java 11
- SDK Android : `compileSdk` 36, `minSdk` 27, `targetSdk` 35
- Connexion Internet sur l'émulateur ou l'appareil (permission `android.permission.INTERNET` déclarée dans `AndroidManifest.xml`)

## Bibliothèques utilisées

- AndroidX AppCompat `1.8.0`
- Google Material Components `1.14.0`
- AndroidX Activity `1.13.0`
- AndroidX ConstraintLayout `2.2.2`
- AndroidX RecyclerView `1.4.0`
- Glide `4.16.0`

## Installation et lancement

1. Cloner le dépôt puis ouvrir le dossier racine dans Android Studio.
2. Lancer la synchronisation Gradle afin de télécharger les dépendances déclarées dans `gradle/libs.versions.toml` et `app/build.gradle.kts`.
3. Sélectionner un émulateur ou un appareil physique connecté à Internet (Android 8.1 minimum, API 27).
4. Cliquer sur Exécuter dans Android Studio pour compiler et démarrer l'application.

## Limites connues

- Les boutons de la barre supérieure (menu, panier et profil) affichent pour le moment le message « Bientôt disponible ».
- Le chargement du catalogue et des fiches repose sur la disponibilité de l'API publique `https://micromagma.ma/api/products/criteria` ; en l'absence de réseau ou si l'API renvoie une erreur, l'écran d'erreur avec le bouton « Réessayer » s'affiche.
- Les J'aime, Je n'aime pas et commentaires ajoutés depuis l'application sont stockés uniquement sur l'appareil via `SharedPreferences`.
