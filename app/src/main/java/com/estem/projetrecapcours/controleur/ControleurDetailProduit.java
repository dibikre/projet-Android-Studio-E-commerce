package com.estem.projetrecapcours.controleur;

import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.FournisseurArticlesMicromagma;
import com.estem.projetrecapcours.services.ParseurMicromagma.AvisMicromagma;
import com.estem.projetrecapcours.vue.AfficheurDetailProduit;
import com.estem.projetrecapcours.vue.ConfigureurLecteurYoutube;

import java.util.List;

/**
 * Controleur MVC de la page detail produit, enrichi en direct depuis MicroMagma.
 */
public final class ControleurDetailProduit {

    public interface EcouteurDetailEnrichi {
        void surDetailCharge(Article article, List<AvisMicromagma> avisMicromagma);
    }

    private final FournisseurArticlesMicromagma sourceMicromagma;
    private final AfficheurDetailProduit afficheurDetail;
    private final ConfigureurLecteurYoutube lecteurYoutube;
    private Article articleActif;

    public ControleurDetailProduit(
            FournisseurArticlesMicromagma sourceMicromagma,
            AfficheurDetailProduit afficheurDetail,
            ConfigureurLecteurYoutube lecteurYoutube
    ) {
        this.sourceMicromagma = sourceMicromagma;
        this.afficheurDetail = afficheurDetail;
        this.lecteurYoutube = lecteurYoutube;
    }

    public boolean chargerProduit(String identifiantArticle, EcouteurDetailEnrichi ecouteur) {
        Article article = sourceMicromagma.trouverParIdentifiant(identifiantArticle);
        if (article == null) {
            return false;
        }
        this.articleActif = article;
        afficheurDetail.afficher(article);
        if (!article.obtenirIdentifiantVideoYoutube().isEmpty()) {
            lecteurYoutube.chargerVideo(article.obtenirIdentifiantVideoYoutube());
        }

        sourceMicromagma.chargerDetailAsync(article, (enrichi, avis) -> {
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
