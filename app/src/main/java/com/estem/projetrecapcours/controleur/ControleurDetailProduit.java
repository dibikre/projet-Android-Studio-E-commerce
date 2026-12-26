package com.estem.projetrecapcours.controleur;

import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.FournisseurArticlesJumia;
import com.estem.projetrecapcours.services.ParseurJumia.AvisJumia;
import com.estem.projetrecapcours.vue.AfficheurDetailProduit;
import com.estem.projetrecapcours.vue.ConfigureurLecteurYoutube;

import java.util.List;

/**
 * Controleur MVC de la page detail produit, enrichi en direct depuis Jumia Maroc.
 */
public final class ControleurDetailProduit {

    public interface EcouteurDetailEnrichi {
        void surDetailCharge(Article article, List<AvisJumia> avisJumia);
    }

    private final FournisseurArticlesJumia sourceJumia;
    private final AfficheurDetailProduit afficheurDetail;
    private final ConfigureurLecteurYoutube lecteurYoutube;
    private Article articleActif;

    public ControleurDetailProduit(
            FournisseurArticlesJumia sourceJumia,
            AfficheurDetailProduit afficheurDetail,
            ConfigureurLecteurYoutube lecteurYoutube
    ) {
        this.sourceJumia = sourceJumia;
        this.afficheurDetail = afficheurDetail;
        this.lecteurYoutube = lecteurYoutube;
    }

    public boolean chargerProduit(String identifiantArticle, EcouteurDetailEnrichi ecouteur) {
        Article article = sourceJumia.trouverParIdentifiant(identifiantArticle);
        if (article == null) {
            return false;
        }
        this.articleActif = article;
        afficheurDetail.afficher(article);
        if (!article.obtenirIdentifiantVideoYoutube().isEmpty()) {
            lecteurYoutube.chargerVideo(article.obtenirIdentifiantVideoYoutube());
        }

        sourceJumia.chargerDetailAsync(article, (enrichi, avis) -> {
            this.articleActif = enrichi;
            afficheurDetail.afficher(enrichi);
            if (ecouteur != null) {
                ecouteur.surDetailCharge(enrichi, avis);
            }
        });
        return true;
    }

    public Article obtenirArticleActif() {
        return articleActif;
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
