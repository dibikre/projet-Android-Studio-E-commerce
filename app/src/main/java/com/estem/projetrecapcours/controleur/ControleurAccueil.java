package com.estem.projetrecapcours.controleur;

import android.content.Context;
import android.content.Intent;

import com.estem.projetrecapcours.ActiviteDetailProduit;
import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.estem.projetrecapcours.vue.AdaptateurListeArticles;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Controleur MVC de l'ecran d'accueil : chargement, recherche, filtre par categorie et tri.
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

    private final Context contexte;
    private final SourceArticles sourceArticles;
    private final AdaptateurListeArticles adaptateurListeArticles;
    private final GestionnaireInteractionsProduits gestionnaireInteractions;
    private final List<Article> tousLesArticles;
    private String categorieActive = FILTRE_TOUS;
    private String requeteRecherche = "";
    private ModeTri modeTriActif = ModeTri.DEFAUT;

    public ControleurAccueil(
            Context contexte,
            SourceArticles sourceArticles,
            AdaptateurListeArticles adaptateurListeArticles,
            GestionnaireInteractionsProduits gestionnaireInteractions
    ) {
        this.contexte = contexte;
        this.sourceArticles = sourceArticles;
        this.adaptateurListeArticles = adaptateurListeArticles;
        this.gestionnaireInteractions = gestionnaireInteractions;
        this.tousLesArticles = new ArrayList<>();
    }

    public int chargerArticles() {
        tousLesArticles.clear();
        List<Article> articles = sourceArticles.recupererArticles();
        if (articles != null) {
            tousLesArticles.addAll(articles);
        }
        return appliquerFiltresEtTri();
    }

    public int definirCategorie(String categorie) {
        this.categorieActive = categorie != null ? categorie : FILTRE_TOUS;
        return appliquerFiltresEtTri();
    }

    public String obtenirCategorieActive() {
        return categorieActive;
    }

    public List<String> obtenirCategoriesDisponibles() {
        Set<String> categories = new LinkedHashSet<>();
        for (Article article : tousLesArticles) {
            String categorie = article.obtenirCategorie().trim();
            if (!categorie.isEmpty()) {
                categories.add(categorie);
            }
        }
        return new ArrayList<>(categories);
    }

    public int definirRecherche(String requete) {
        this.requeteRecherche = requete != null ? requete.trim() : "";
        return appliquerFiltresEtTri();
    }

    public int definirModeTri(ModeTri modeTri) {
        this.modeTriActif = modeTri != null ? modeTri : ModeTri.DEFAUT;
        return appliquerFiltresEtTri();
    }

    public int actualiserAffichage() {
        return appliquerFiltresEtTri();
    }

    private int appliquerFiltresEtTri() {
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

        trier(filtres);
        adaptateurListeArticles.definirArticles(filtres);
        return filtres.size();
    }

    private void trier(List<Article> liste) {
        switch (modeTriActif) {
            case PRIX_CROISSANT:
                Collections.sort(liste, (a, b) -> Double.compare(extrairePrix(a.obtenirPrix()), extrairePrix(b.obtenirPrix())));
                break;
            case PRIX_DECROISSANT:
                Collections.sort(liste, (a, b) -> Double.compare(extrairePrix(b.obtenirPrix()), extrairePrix(a.obtenirPrix())));
                break;
            case MIEUX_NOTES:
                Collections.sort(liste, (a, b) -> Float.compare(
                        gestionnaireInteractions.obtenirEtat(b.obtenirIdentifiant()).obtenirNoteSurCinq(),
                        gestionnaireInteractions.obtenirEtat(a.obtenirIdentifiant()).obtenirNoteSurCinq()
                ));
                break;
            case DEFAUT:
            default:
                break;
        }
    }

    private double extrairePrix(String prixTexte) {
        if (prixTexte == null || prixTexte.isEmpty()) {
            return Double.MAX_VALUE;
        }
        String chiffres = prixTexte.replaceAll("[^0-9.,]", "").replace(",", ".");
        if (chiffres.isEmpty()) {
            return Double.MAX_VALUE;
        }
        try {
            return Double.parseDouble(chiffres);
        } catch (NumberFormatException ignore) {
            return Double.MAX_VALUE;
        }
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
