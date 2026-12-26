package com.estem.projetrecapcours.controleur;

import android.content.Context;
import android.content.Intent;

import com.estem.projetrecapcours.ActiviteDetailProduit;
import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.vue.AdaptateurListeArticles;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Controleur MVC de la page d'accueil.
 * Responsabilite unique : charger, filtrer le catalogue et naviguer vers la fiche produit.
 */
public final class ControleurAccueil {

    public static final String CLE_IDENTIFIANT_ARTICLE = "cle_identifiant_article";
    public static final String FILTRE_TOUS = "";

    private final Context contexte;
    private final SourceArticles sourceArticles;
    private final AdaptateurListeArticles adaptateurListeArticles;
    private final List<Article> tousLesArticles;
    private String categorieActive = FILTRE_TOUS;
    private String requeteRecherche = "";

    public ControleurAccueil(
            Context contexte,
            SourceArticles sourceArticles,
            AdaptateurListeArticles adaptateurListeArticles
    ) {
        this.contexte = contexte;
        this.sourceArticles = sourceArticles;
        this.adaptateurListeArticles = adaptateurListeArticles;
        this.tousLesArticles = new ArrayList<>();
    }

    public int chargerArticles() {
        tousLesArticles.clear();
        List<Article> articles = sourceArticles.recupererArticles();
        if (articles != null) {
            tousLesArticles.addAll(articles);
        }
        return appliquerFiltres();
    }

    public int definirCategorie(String categorie) {
        this.categorieActive = categorie != null ? categorie : FILTRE_TOUS;
        return appliquerFiltres();
    }

    public int definirRecherche(String requete) {
        this.requeteRecherche = requete != null ? requete.trim() : "";
        return appliquerFiltres();
    }

    private int appliquerFiltres() {
        String requeteNormalisee = normaliser(requeteRecherche);
        List<Article> filtres = new ArrayList<>();

        for (Article article : tousLesArticles) {
            boolean correspondCategorie = categorieActive.isEmpty()
                    || categorieActive.equalsIgnoreCase(article.obtenirCategorie());
            boolean correspondRecherche = requeteNormalisee.isEmpty()
                    || normaliser(article.obtenirTitre()).contains(requeteNormalisee)
                    || normaliser(article.obtenirCaracteristiqueCourte()).contains(requeteNormalisee)
                    || normaliser(article.obtenirMarque()).contains(requeteNormalisee)
                    || normaliser(article.obtenirCategorie()).contains(requeteNormalisee);

            if (correspondCategorie && correspondRecherche) {
                filtres.add(article);
            }
        }

        adaptateurListeArticles.definirArticles(filtres);
        return filtres.size();
    }

    private String normaliser(String texte) {
        if (texte == null || texte.isEmpty()) {
            return "";
        }
        String sansAccents = Normalizer.normalize(texte, Normalizer.Form.NFD)
                .replaceAll("\\p{InCombiningDiacriticalMarks}+", "");
        return sansAccents.toLowerCase(Locale.FRENCH);
    }

    public void ouvrirDetailProduit(Article article) {
        if (article == null || article.obtenirIdentifiant().isEmpty()) {
            return;
        }
        Intent intention = new Intent(contexte, ActiviteDetailProduit.class);
        intention.putExtra(CLE_IDENTIFIANT_ARTICLE, article.obtenirIdentifiant());
        contexte.startActivity(intention);
    }
}
