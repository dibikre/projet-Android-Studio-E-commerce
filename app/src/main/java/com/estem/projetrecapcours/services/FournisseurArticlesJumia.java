package com.estem.projetrecapcours.services;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.ParseurJumia.AvisJumia;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Source de donnees reelle connectee a Jumia Maroc (d'apres SKILLS/jumia/).
 * Charge les catalogues, recherches, fiches techniques et avis verifies sans aucune donnee mock.
 */
public final class FournisseurArticlesJumia implements SourceArticles {

    public interface EcouteurChargementCatalogue {
        void surSucces(List<Article> articles);
        void surErreur(Exception erreur);
    }

    public interface EcouteurChargementDetail {
        void surDetailCharge(Article article, List<AvisJumia> avis);
    }

    public static final String CATEGORIE_ELECTRONIQUE = "Électronique";
    public static final String CATEGORIE_TELEPHONES = "Téléphones & Tablettes";
    public static final String CATEGORIE_ELECTROMENAGER = "Électroménager";
    public static final String CATEGORIE_INFORMATIQUE = "Informatique";

    private static final int DELAI_CONNEXION_MS = 10000;
    private static final int DELAI_LECTURE_MS = 12000;
    private static final String USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36";

    private static final Map<String, String> URLS_CATEGORIES = new LinkedHashMap<>();
    static {
        URLS_CATEGORIES.put(CATEGORIE_ELECTRONIQUE, ParseurJumia.BASE_URL + "/electronique/");
        URLS_CATEGORIES.put(CATEGORIE_TELEPHONES, ParseurJumia.BASE_URL + "/telephone-tablette/");
        URLS_CATEGORIES.put(CATEGORIE_ELECTROMENAGER, ParseurJumia.BASE_URL + "/maison-bureau-electromenager/");
        URLS_CATEGORIES.put(CATEGORIE_INFORMATIQUE, ParseurJumia.BASE_URL + "/informatique/");
    }

    private static volatile FournisseurArticlesJumia instance;
    private final ExecutorService executeur = Executors.newCachedThreadPool();
    private final Handler gestionnairePrincipal = new Handler(Looper.getMainLooper());
    private final Map<String, Article> cacheProduits = new LinkedHashMap<>();

    public static FournisseurArticlesJumia obtenirInstance() {
        if (instance == null) {
            synchronized (FournisseurArticlesJumia.class) {
                if (instance == null) {
                    instance = new FournisseurArticlesJumia();
                }
            }
        }
        return instance;
    }

    private FournisseurArticlesJumia() {
        // Singleton
    }

    public List<String> obtenirCategories() {
        return new ArrayList<>(URLS_CATEGORIES.keySet());
    }

    public void chargerCatalogueAsync(
            String categorie,
            String requeteRecherche,
            EcouteurChargementCatalogue ecouteur
    ) {
        executeur.execute(() -> {
            try {
                String urlCible;
                String categorieLabel;
                if (requeteRecherche != null && !requeteRecherche.trim().isEmpty()) {
                    urlCible = ParseurJumia.BASE_URL + "/catalog/?q=" + Uri.encode(requeteRecherche.trim());
                    categorieLabel = "";
                } else if (categorie != null && URLS_CATEGORIES.containsKey(categorie)) {
                    urlCible = URLS_CATEGORIES.get(categorie);
                    categorieLabel = categorie;
                } else {
                    urlCible = URLS_CATEGORIES.get(CATEGORIE_ELECTRONIQUE);
                    categorieLabel = CATEGORIE_ELECTRONIQUE;
                }

                // Tente d'abord JSON (header Accept: application/json vu dans SKILLS/jumia/common.js)
                String corps = executerGet(urlCible, "application/json");
                List<Article> articles = ParseurJumia.analyserCatalogue(corps, categorieLabel);

                // Repli HTML complet si la reponse JSON n'expose pas le tableau products
                if (articles.isEmpty()) {
                    String html = executerGet(urlCible, "text/html");
                    articles = ParseurJumia.analyserCatalogue(html, categorieLabel);
                }

                synchronized (cacheProduits) {
                    for (Article article : articles) {
                        cacheProduits.put(article.obtenirIdentifiant(), article);
                    }
                }

                List<Article> resultatFinal = articles;
                gestionnairePrincipal.post(() -> ecouteur.surSucces(resultatFinal));
            } catch (Exception e) {
                gestionnairePrincipal.post(() -> ecouteur.surErreur(e));
            }
        });
    }

    public void chargerDetailAsync(Article base, EcouteurChargementDetail ecouteur) {
        if (base == null) {
            return;
        }
        executeur.execute(() -> {
            Article enrichi = base;
            List<AvisJumia> avis = new ArrayList<>();
            try {
                if (!base.obtenirUrlProduit().isEmpty()) {
                    String htmlDetail = executerGet(base.obtenirUrlProduit(), "text/html");
                    enrichi = ParseurJumia.enrichirDepuisPageDetail(base, htmlDetail);
                    synchronized (cacheProduits) {
                        cacheProduits.put(enrichi.obtenirIdentifiant(), enrichi);
                    }
                }
            } catch (Exception ignore) {
                // Conserve les infos de base si la fiche detaillee est inaccessible
            }

            try {
                if (!base.obtenirSku().isEmpty()) {
                    String urlAvis = ParseurJumia.BASE_URL
                            + "/catalog/productratingsreviews/sku/"
                            + Uri.encode(base.obtenirSku()) + "/";
                    String htmlAvis = executerGet(urlAvis, "text/html");
                    avis = ParseurJumia.analyserAvis(htmlAvis);
                }
            } catch (Exception ignore) {
                // Aucun avis supplementaire disponible
            }

            Article articleFinal = enrichi;
            List<AvisJumia> avisFinaux = avis;
            gestionnairePrincipal.post(() -> ecouteur.surDetailCharge(articleFinal, avisFinaux));
        });
    }

    private String executerGet(String urlTexte, String acceptHeader) throws IOException {
        HttpURLConnection connexion = (HttpURLConnection) new URL(urlTexte).openConnection();
        connexion.setRequestMethod("GET");
        connexion.setConnectTimeout(DELAI_CONNEXION_MS);
        connexion.setReadTimeout(DELAI_LECTURE_MS);
        connexion.setInstanceFollowRedirects(true);
        connexion.setRequestProperty("User-Agent", USER_AGENT);
        connexion.setRequestProperty("Accept", acceptHeader);
        connexion.setRequestProperty("Accept-Language", "fr-MA,fr;q=0.9");

        int code = connexion.getResponseCode();
        InputStream flux = (code >= 200 && code < 300)
                ? connexion.getInputStream()
                : connexion.getErrorStream();
        if (code < 200 || code >= 300) {
            if (flux != null) {
                flux.close();
            }
            connexion.disconnect();
            throw new IOException("HTTP " + code + " pour " + urlTexte);
        }

        StringBuilder contenu = new StringBuilder();
        try (BufferedReader lecteur = new BufferedReader(new InputStreamReader(flux, StandardCharsets.UTF_8))) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                contenu.append(ligne).append('\n');
            }
        } finally {
            connexion.disconnect();
        }
        return contenu.toString();
    }

    @Override
    public List<Article> recupererArticles() {
        synchronized (cacheProduits) {
            return new ArrayList<>(cacheProduits.values());
        }
    }

    @Override
    public Article trouverParIdentifiant(String identifiant) {
        if (identifiant == null || identifiant.trim().isEmpty()) {
            return null;
        }
        synchronized (cacheProduits) {
            return cacheProduits.get(identifiant.trim());
        }
    }
}
