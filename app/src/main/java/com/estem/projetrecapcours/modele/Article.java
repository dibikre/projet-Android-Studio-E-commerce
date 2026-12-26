package com.estem.projetrecapcours.modele;

import androidx.annotation.DrawableRes;

/**
 * Modele immuable representant un appareil electro-menager ou electronique.
 * Responsabilite unique : transporter les donnees de liste et de fiche detaillee.
 */
public final class Article {

    private final String identifiant;
    @DrawableRes
    private final int ressourceImage;
    private final String titre;
    private final String datePublication;
    private final String identifiantVideoYoutube;
    private final String description;
    private final String categorie;
    private final String prix;
    private final String caracteristiqueCourte;
    private final String marque;
    private final String puissance;
    private final String capacite;
    private final String garantie;

    public Article(
            String identifiant,
            @DrawableRes int ressourceImage,
            String titre,
            String datePublication,
            String identifiantVideoYoutube,
            String description,
            String categorie,
            String prix,
            String caracteristiqueCourte,
            String marque,
            String puissance,
            String capacite,
            String garantie
    ) {
        this.identifiant = valeurSure(identifiant);
        this.ressourceImage = ressourceImage;
        this.titre = valeurSure(titre);
        this.datePublication = valeurSure(datePublication);
        this.identifiantVideoYoutube = valeurSure(identifiantVideoYoutube);
        this.description = valeurSure(description);
        this.categorie = valeurSure(categorie);
        this.prix = valeurSure(prix);
        this.caracteristiqueCourte = valeurSure(caracteristiqueCourte);
        this.marque = valeurSure(marque);
        this.puissance = valeurSure(puissance);
        this.capacite = valeurSure(capacite);
        this.garantie = valeurSure(garantie);
    }

    private String valeurSure(String valeur) {
        return valeur != null ? valeur : "";
    }

    public String obtenirIdentifiant() {
        return identifiant;
    }

    @DrawableRes
    public int obtenirRessourceImage() {
        return ressourceImage;
    }

    public String obtenirTitre() {
        return titre;
    }

    public String obtenirDatePublication() {
        return datePublication;
    }

    public String obtenirIdentifiantVideoYoutube() {
        return identifiantVideoYoutube;
    }

    public String obtenirDescription() {
        return description;
    }

    public String obtenirCategorie() {
        return categorie;
    }

    public String obtenirPrix() {
        return prix;
    }

    public String obtenirCaracteristiqueCourte() {
        return caracteristiqueCourte;
    }

    public String obtenirMarque() {
        return marque;
    }

    public String obtenirPuissance() {
        return puissance;
    }

    public String obtenirCapacite() {
        return capacite;
    }

    public String obtenirGarantie() {
        return garantie;
    }
}
