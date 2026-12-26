package com.estem.projetrecapcours.controleur;

import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.vue.AfficheurDetailProduit;
import com.estem.projetrecapcours.vue.ConfigureurLecteurYoutube;

/**
 * Controleur MVC de la page de detail d'un produit.
 * Responsabilite unique : charger le produit selectionne et declencher l'affichage video + fiche.
 */
public final class ControleurDetailProduit {

    private final SourceArticles sourceArticles;
    private final AfficheurDetailProduit afficheurDetail;
    private final ConfigureurLecteurYoutube lecteurYoutube;

    public ControleurDetailProduit(
            SourceArticles sourceArticles,
            AfficheurDetailProduit afficheurDetail,
            ConfigureurLecteurYoutube lecteurYoutube
    ) {
        this.sourceArticles = sourceArticles;
        this.afficheurDetail = afficheurDetail;
        this.lecteurYoutube = lecteurYoutube;
    }

    public boolean chargerProduit(String identifiantArticle) {
        Article article = sourceArticles.trouverParIdentifiant(identifiantArticle);
        if (article == null) {
            return false;
        }
        afficheurDetail.afficher(article);
        lecteurYoutube.chargerVideo(article.obtenirIdentifiantVideoYoutube());
        return true;
    }

    public void mettreEnPause() {
        lecteurYoutube.mettreEnPause();
    }

    public void reprendre() {
        lecteurYoutube.reprendre();
    }

    public void libererRessources() {
        lecteurYoutube.detruire();
    }
}
