package com.estem.projetrecapcours.services;

import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.ParseurMicromagma.AvisMicromagma;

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
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Source de donnees reelle connectee a l'API MicroMagma (https://micromagma.ma/api/products/criteria).
 */
public final class FournisseurArticlesMicromagma implements SourceArticles {

    public interface EcouteurChargementCatalogue {
        void surSucces(List<Article> articles);
        void surErreur(Exception erreur);
    }

    public interface EcouteurChargementDetail {
        void surDetailCharge(Article article, List<AvisMicromagma> avis);
    }

    public static final String CATEGORIE_SMARTPHONES = "Smartphones";
    public static final String CATEGORIE_TABLETTES = "Tablettes";
    public static final String CATEGORIE_WATCHES = "Watches";
    public static final String CATEGORIE_LAPTOPS = "PCs & Macs";
    public static final String CATEGORIE_CONSOLES = "Consoles";
    public static final String CATEGORIE_TV = "TV";

    private static final int TAILLE_PAGE = 20;
    private static final int TAILLE_MARQUES = 20;
    private static final int DELAI_CONNEXION_MS = 10000;
    private static final int DELAI_LECTURE_MS = 12000;
    private static final String USER_AGENT =
            "Mozilla/5.0 (Linux; Android 14) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36";

    private static final Map<String, String> FAMILLES_CATEGORIES = new LinkedHashMap<>();
    static {
        FAMILLES_CATEGORIES.put(CATEGORIE_SMARTPHONES, "smartphones");
        FAMILLES_CATEGORIES.put(CATEGORIE_TABLETTES, "tablettes");
        FAMILLES_CATEGORIES.put(CATEGORIE_WATCHES, "smartwatches");
        FAMILLES_CATEGORIES.put(CATEGORIE_LAPTOPS, "laptops");
        FAMILLES_CATEGORIES.put(CATEGORIE_CONSOLES, "consoles");
        FAMILLES_CATEGORIES.put(CATEGORIE_TV, "tv");
    }

    private static volatile FournisseurArticlesMicromagma instance;
    private final ExecutorService executeur = Executors.newCachedThreadPool();
    private final Handler gestionnairePrincipal = new Handler(Looper.getMainLooper());
    private final Map<String, Article> cacheProduits = new LinkedHashMap<>();
    private final AtomicInteger idRequeteCatalogue = new AtomicInteger(0);

    public static FournisseurArticlesMicromagma obtenirInstance() {
        if (instance == null) {
            synchronized (FournisseurArticlesMicromagma.class) {
                if (instance == null) {
                    instance = new FournisseurArticlesMicromagma();
                }
            }
        }
        return instance;
    }

    private FournisseurArticlesMicromagma() {
        // Singleton
    }

    public List<String> obtenirCategories() {
        return new ArrayList<>(FAMILLES_CATEGORIES.keySet());
    }

    public void chargerCatalogueAsync(
            String categorie,
            String requeteRecherche,
            EcouteurChargementCatalogue ecouteur
    ) {
        chargerCatalogueAsync(categorie, requeteRecherche, null, null, ecouteur);
    }

    public void chargerCatalogueAsync(
            String categorie,
            String requeteRecherche,
            Integer minPrice,
            Integer maxPrice,
            EcouteurChargementCatalogue ecouteur
    ) {
        final int idRequete = idRequeteCatalogue.incrementAndGet();
        executeur.execute(() -> {
            try {
                List<Article> articles = new ArrayList<>();
                String terme = requeteRecherche != null ? requeteRecherche.trim() : "";

                if (!terme.isEmpty()) {
                    Exception erreurRecherche = null;
                    // Recherche principale utilisee par micromagma.ma (SKILLS/root-T3NPIJJZ.js)
                    try {
                        String urlRecherche = construireUrlCriteria(
                                null, terme, null, minPrice, maxPrice, 0
                        );
                        String corps = executerGet(urlRecherche, "application/json");
                        articles = ParseurMicromagma.analyserCatalogue(corps, "");
                    } catch (Exception e) {
                        erreurRecherche = e;
                    }

                    // Repli sur brandName si search est vide ou en erreur
                    if (articles.isEmpty()) {
                        try {
                            String urlMarque = construireUrlCriteria(
                                    null, null, terme, minPrice, maxPrice, 0
                            );
                            String corpsMarque = executerGet(urlMarque, "application/json");
                            articles = ParseurMicromagma.analyserCatalogue(corpsMarque, "");
                        } catch (Exception e) {
                            if (erreurRecherche != null) {
                                throw erreurRecherche;
                            }
                            throw e;
                        }
                    }
                } else {
                    String categorieFinale = (categorie != null && FAMILLES_CATEGORIES.containsKey(categorie))
                            ? categorie
                            : CATEGORIE_SMARTPHONES;
                    String familyAlias = FAMILLES_CATEGORIES.get(categorieFinale);
                    String urlCategorie = construireUrlCriteria(
                            familyAlias, null, null, minPrice, maxPrice, 0
                    );
                    String corps = executerGet(urlCategorie, "application/json");
                    articles = ParseurMicromagma.analyserCatalogue(corps, categorieFinale);
                }

                // Ignore les reponses obsoletes si une recherche plus recente a ete lancee
                if (idRequete != idRequeteCatalogue.get()) {
                    return;
                }

                synchronized (cacheProduits) {
                    for (Article article : articles) {
                        cacheProduits.put(article.obtenirIdentifiant(), article);
                    }
                }

                List<Article> resultatFinal = articles;
                gestionnairePrincipal.post(() -> {
                    if (idRequete == idRequeteCatalogue.get()) {
                        ecouteur.surSucces(resultatFinal);
                    }
                });
            } catch (Exception e) {
                if (idRequete == idRequeteCatalogue.get()) {
                    gestionnairePrincipal.post(() -> {
                        if (idRequete == idRequeteCatalogue.get()) {
                            ecouteur.surErreur(e);
                        }
                    });
                }
            }
        });
    }

    public void chargerDetailAsync(Article base, EcouteurChargementDetail ecouteur) {
        if (base == null) {
            return;
        }
        executeur.execute(() -> {
            Article enrichi = base;
            List<AvisMicromagma> avis = new ArrayList<>();

            // 1. Tente l'endpoint JSON detail produit /api/products/{id} (inclut "fields" et "brand")
            try {
                if (!base.obtenirIdentifiant().isEmpty()) {
                    String urlApiDetail = ParseurMicromagma.API_BASE_URL
                            + "/products/"
                            + Uri.encode(base.obtenirIdentifiant());
                    String jsonDetail = executerGet(urlApiDetail, "application/json");
                    enrichi = ParseurMicromagma.enrichirDepuisJsonDetail(base, jsonDetail);
                    synchronized (cacheProduits) {
                        cacheProduits.put(enrichi.obtenirIdentifiant(), enrichi);
                    }
                }
            } catch (Exception ignore) {
                // Repli sur la page HTML ou les donnees de base du catalogue
            }

            // 2. Charge les vrais avis clients via /api/products/{id}/comments
            try {
                if (!base.obtenirIdentifiant().isEmpty()) {
                    String urlAvis = ParseurMicromagma.API_BASE_URL
                            + "/products/"
                            + Uri.encode(base.obtenirIdentifiant())
                            + "/comments";
                    String jsonAvis = executerGet(urlAvis, "application/json");
                    avis = ParseurMicromagma.analyserAvis(jsonAvis);
                }
            } catch (Exception ignore) {
                // Aucun avis disponible pour ce produit
            }

            // 3. Repli HTML JSON-LD si la description reste vide
            if (enrichi.obtenirDescription().isEmpty() && !base.obtenirUrlProduit().isEmpty()) {
                try {
                    String htmlDetail = executerGet(base.obtenirUrlProduit(), "text/html");
                    enrichi = ParseurMicromagma.enrichirDepuisHtmlDetail(enrichi, htmlDetail);
                    synchronized (cacheProduits) {
                        cacheProduits.put(enrichi.obtenirIdentifiant(), enrichi);
                    }
                } catch (Exception ignore) {
                    // Conserve les informations de base
                }
            }

            Article articleFinal = enrichi;
            List<AvisMicromagma> avisFinaux = avis;
            gestionnairePrincipal.post(() -> ecouteur.surDetailCharge(articleFinal, avisFinaux));
        });
    }

    private String construireUrlCriteria(
            String familyName,
            String search,
            String brandName,
            Integer minPrice,
            Integer maxPrice,
            int page
    ) {
        Uri.Builder builder = Uri.parse(ParseurMicromagma.API_BASE_URL + "/products/criteria")
                .buildUpon()
                .appendQueryParameter("page", String.valueOf(page))
                .appendQueryParameter("size", String.valueOf(TAILLE_PAGE))
                .appendQueryParameter("sizeBrands", String.valueOf(TAILLE_MARQUES));

        if (familyName != null && !familyName.trim().isEmpty()) {
            builder.appendQueryParameter("familyName", familyName.trim());
        }
        if (search != null && !search.trim().isEmpty()) {
            builder.appendQueryParameter("search", search.trim());
        }
        if (brandName != null && !brandName.trim().isEmpty()) {
            builder.appendQueryParameter("brandName", brandName.trim());
        }
        if (minPrice != null && minPrice >= 0) {
            builder.appendQueryParameter("minPrice", String.valueOf(minPrice));
        }
        if (maxPrice != null && maxPrice >= 0) {
            builder.appendQueryParameter("maxPrice", String.valueOf(maxPrice));
        }
        return builder.build().toString();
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
