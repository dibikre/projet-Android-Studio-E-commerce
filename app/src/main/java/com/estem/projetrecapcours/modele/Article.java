package com.estem.projetrecapcours.modele;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Modele immuable (ou enrichissable via copie) representant un produit reel issu de MicroMagma.
 */
public final class Article {

    /**
     * Paire cle/valeur issue du descriptif technique MicroMagma (ex. Reference, Couleurs, Prix minimum).
     */
    public static final class Caracteristique {
        private final String libelle;
        private final String valeur;

        public Caracteristique(String libelle, String valeur) {
            this.libelle = libelle != null ? libelle.trim() : "";
            this.valeur = valeur != null ? valeur.trim() : "";
        }

        public String obtenirLibelle() {
            return libelle;
        }

        public String obtenirValeur() {
            return valeur;
        }
    }

    private final String identifiant;
    private final String sku;
    private final String urlImage;
    private final String urlProduit;
    private final String titre;
    private final String categorie;
    private final String prix;
    private final double prixNumerique;
    private final String marque;
    private final float noteMoyenne;
    private final int nombreAvis;
    private final String description;
    private final String identifiantVideoYoutube;
    private final List<Caracteristique> caracteristiques;

    public Article(
            String identifiant,
            String sku,
            String urlImage,
            String urlProduit,
            String titre,
            String categorie,
            String prix,
            double prixNumerique,
            String marque,
            float noteMoyenne,
            int nombreAvis,
            String description,
            String identifiantVideoYoutube,
            List<Caracteristique> caracteristiques
    ) {
        this.identifiant = valeurSure(identifiant);
        this.sku = valeurSure(sku);
        this.urlImage = valeurSure(urlImage);
        this.urlProduit = valeurSure(urlProduit);
        this.titre = valeurSure(titre);
        this.categorie = valeurSure(categorie);
        this.prix = valeurSure(prix);
        this.prixNumerique = prixNumerique;
        this.marque = valeurSure(marque);
        this.noteMoyenne = noteMoyenne;
        this.nombreAvis = Math.max(0, nombreAvis);
        this.description = valeurSure(description);
        this.identifiantVideoYoutube = valeurSure(identifiantVideoYoutube);
        this.caracteristiques = caracteristiques != null
                ? Collections.unmodifiableList(new ArrayList<>(caracteristiques))
                : Collections.emptyList();
    }

    public Article avecDetails(
            String nouvelleDescription,
            String nouvelleCategorie,
            String nouvelleMarque,
            List<Caracteristique> nouvellesCaracteristiques
    ) {
        String desc = (nouvelleDescription != null && !nouvelleDescription.trim().isEmpty())
                ? nouvelleDescription.trim() : this.description;
        String cat = (nouvelleCategorie != null && !nouvelleCategorie.trim().isEmpty())
                ? nouvelleCategorie.trim() : this.categorie;
        String mrq = (nouvelleMarque != null && !nouvelleMarque.trim().isEmpty())
                ? nouvelleMarque.trim() : this.marque;
        List<Caracteristique> specs = (nouvellesCaracteristiques != null && !nouvellesCaracteristiques.isEmpty())
                ? nouvellesCaracteristiques : this.caracteristiques;
        return new Article(
                identifiant, sku, urlImage, urlProduit, titre, cat, prix,
                prixNumerique, mrq, noteMoyenne, nombreAvis, desc, identifiantVideoYoutube, specs
        );
    }

    private String valeurSure(String valeur) {
        return valeur != null ? valeur.trim() : "";
    }

    public String obtenirIdentifiant() {
        return identifiant;
    }

    public String obtenirSku() {
        return sku;
    }

    public String obtenirUrlImage() {
        return urlImage;
    }

    public String obtenirUrlProduit() {
        return urlProduit;
    }

    public String obtenirTitre() {
        return titre;
    }

    public String obtenirCategorie() {
        return categorie;
    }

    public String obtenirPrix() {
        return prix;
    }

    public double obtenirPrixNumerique() {
        return prixNumerique;
    }

    public String obtenirMarque() {
        return marque;
    }

    public float obtenirNoteMoyenne() {
        return noteMoyenne;
    }

    public int obtenirNombreAvis() {
        return nombreAvis;
    }

    public String obtenirDescription() {
        return description;
    }

    public String obtenirIdentifiantVideoYoutube() {
        return identifiantVideoYoutube;
    }

    public List<Caracteristique> obtenirCaracteristiques() {
        return caracteristiques;
    }
}
