package com.estem.projetrecapcours.controleur;

import android.content.Context;
import android.content.Intent;

import com.estem.projetrecapcours.ActiviteDetailProduit;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.FournisseurArticlesJumia;
import com.estem.projetrecapcours.services.FournisseurArticlesJumia.EcouteurChargementCatalogue;
import com.estem.projetrecapcours.vue.AdaptateurListeArticles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Controleur MVC de l'ecran d'accueil connecte en direct a Jumia Maroc.
 */
public final class ControleurAccueil {

    public static final String CLE_IDENTIFIANT_ARTICLE = "cle_identifiant_article";
    public static final String FILTRE_TOUS = "";

    public enum ModeTri {
        DEFAUT,
        PRIX_CROISSANT,
        PRIX_DECROISSANT,
        MIEUX_NOTES
    }

    public interface EcouteurEtatListe {
        void surChargement();
        void surResultats(int nombreResultats);
        void surErreur();
    }

    private final Context contexte;
    private final FournisseurArticlesJumia sourceJumia;
    private final AdaptateurListeArticles adaptateurListeArticles;
    private final List<Article> articlesActuels = new ArrayList<>();
    private String categorieActive = FournisseurArticlesJumia.CATEGORIE_ELECTRONIQUE;
    private String requeteRecherche = "";
    private ModeTri modeTriActif = ModeTri.DEFAUT;

    public ControleurAccueil(
            Context contexte,
            FournisseurArticlesJumia sourceJumia,
            AdaptateurListeArticles adaptateurListeArticles
    ) {
        this.contexte = contexte;
        this.sourceJumia = sourceJumia;
        this.adaptateurListeArticles = adaptateurListeArticles;
    }

    public void chargerArticles(EcouteurEtatListe ecouteur) {
        if (ecouteur != null) {
            ecouteur.surChargement();
        }
        sourceJumia.chargerCatalogueAsync(categorieActive, requeteRecherche, new EcouteurChargementCatalogue() {
            @Override
            public void surSucces(List<Article> articles) {
                articlesActuels.clear();
                if (articles != null) {
                    articlesActuels.addAll(articles);
                }
                int total = appliquerTriEtAfficher();
                if (ecouteur != null) {
                    ecouteur.surResultats(total);
                }
            }

            @Override
            public void surErreur(Exception erreur) {
                if (ecouteur != null) {
                    ecouteur.surErreur();
                }
            }
        });
    }

    public void definirCategorie(String categorie, EcouteurEtatListe ecouteur) {
        this.categorieActive = (categorie == null || categorie.isEmpty())
                ? FournisseurArticlesJumia.CATEGORIE_ELECTRONIQUE
                : categorie;
        this.requeteRecherche = "";
        chargerArticles(ecouteur);
    }

    public String obtenirCategorieActive() {
        return categorieActive;
    }

    public List<String> obtenirCategoriesDisponibles() {
        return sourceJumia.obtenirCategories();
    }

    public void definirRecherche(String requete, EcouteurEtatListe ecouteur) {
        this.requeteRecherche = requete != null ? requete.trim() : "";
        chargerArticles(ecouteur);
    }

    public int definirModeTri(ModeTri modeTri) {
        this.modeTriActif = modeTri != null ? modeTri : ModeTri.DEFAUT;
        return appliquerTriEtAfficher();
    }

    public int actualiserAffichage() {
        return appliquerTriEtAfficher();
    }

    private int appliquerTriEtAfficher() {
        List<Article> liste = new ArrayList<>(articlesActuels);
        switch (modeTriActif) {
            case PRIX_CROISSANT:
                Collections.sort(liste, (a, b) -> Double.compare(a.obtenirPrixNumerique(), b.obtenirPrixNumerique()));
                break;
            case PRIX_DECROISSANT:
                Collections.sort(liste, (a, b) -> Double.compare(b.obtenirPrixNumerique(), a.obtenirPrixNumerique()));
                break;
            case MIEUX_NOTES:
                Collections.sort(liste, (a, b) -> Float.compare(b.obtenirNoteMoyenne(), a.obtenirNoteMoyenne()));
                break;
            case DEFAUT:
            default:
                break;
        }
        adaptateurListeArticles.definirArticles(liste);
        return liste.size();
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
