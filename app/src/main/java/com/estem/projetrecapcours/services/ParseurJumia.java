package com.estem.projetrecapcours.services;

import android.text.Html;

import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.modele.Article.Caracteristique;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parseur des reponses reelles Jumia Maroc (format JSON Accept: application/json
 * ou HTML contenant window.__STORE__, JSON-LD et descriptif technique,
 * d'apres les gabarits SKILLS/jumia/).
 */
public final class ParseurJumia {

    public static final String BASE_URL = "https://www.jumia.ma";

    private static final Pattern MOTIF_STORE = Pattern.compile(
            "window\\.__STORE__\\s*=\\s*(\\{.*?\\});\\s*(?:</script>|var |window\\.)",
            Pattern.DOTALL
    );
    private static final Pattern MOTIF_LD_JSON = Pattern.compile(
            "<script[^>]*type=\"application/ld\\+json\"[^>]*>(.*?)</script>",
            Pattern.DOTALL
    );
    private static final Pattern MOTIF_SPEC_LI = Pattern.compile(
            "<li[^>]*class=\"[^\"]*-pvxs[^\"]*\"[^>]*>\\s*<span[^>]*class=\"[^\"]*-b[^\"]*\"[^>]*>(.*?)</span>\\s*:\\s*(.*?)</li>",
            Pattern.DOTALL
    );
    private static final Pattern MOTIF_AVIS_BLOC = Pattern.compile(
            "<article[^>]*class=\"[^\"]*-pvs[^\"]*\"[^>]*>(.*?)</article>",
            Pattern.DOTALL
    );
    private static final Pattern MOTIF_AVIS_TITRE = Pattern.compile(
            "<h3[^>]*>(.*?)</h3>",
            Pattern.DOTALL
    );
    private static final Pattern MOTIF_AVIS_CORPS = Pattern.compile(
            "<p[^>]*class=\"[^\"]*-pvs[^\"]*\"[^>]*>(.*?)</p>",
            Pattern.DOTALL
    );
    private static final Pattern MOTIF_AVIS_META = Pattern.compile(
            "<div[^>]*class=\"[^\"]*-pvs[^\"]*\"[^>]*>\\s*<span[^>]*>(.*?)</span>\\s*<span[^>]*>(.*?)</span>",
            Pattern.DOTALL
    );

    /**
     * Avis client verifie extrait de /catalog/productratingsreviews/sku/{SKU}/.
     */
    public static final class AvisJumia {
        public final String auteur;
        public final String date;
        public final String texte;

        public AvisJumia(String auteur, String date, String texte) {
            this.auteur = auteur;
            this.date = date;
            this.texte = texte;
        }
    }

    private ParseurJumia() {
        // Utilitaire statique
    }

    public static List<Article> analyserCatalogue(String reponse, String categorieParDefaut) {
        if (reponse == null || reponse.trim().isEmpty()) {
            return new ArrayList<>();
        }
        String brut = reponse.trim();

        // 1. Cas JSON direct (Accept: application/json)
        if (brut.startsWith("{")) {
            List<Article> depuisJson = analyserJsonRacine(brut, categorieParDefaut);
            if (!depuisJson.isEmpty()) {
                return depuisJson;
            }
        }

        // 2. Cas HTML avec window.__STORE__
        String storeJson = extraireStoreJson(brut);
        if (storeJson != null) {
            List<Article> depuisStore = analyserJsonRacine(storeJson, categorieParDefaut);
            if (!depuisStore.isEmpty()) {
                return depuisStore;
            }
        }

        // 3. Repli HTML sur JSON-LD ItemList / Product
        return analyserLdJsonCatalogue(brut, categorieParDefaut);
    }

    private static List<Article> analyserJsonRacine(String jsonTexte, String categorieParDefaut) {
        List<Article> resultat = new ArrayList<>();
        try {
            JSONObject racine = new JSONObject(jsonTexte);
            JSONArray produits = racine.optJSONArray("products");
            if (produits == null) {
                JSONObject viewData = racine.optJSONObject("viewData");
                if (viewData != null) {
                    produits = viewData.optJSONArray("products");
                }
            }
            if (produits == null) {
                return resultat;
            }

            for (int i = 0; i < produits.length(); i++) {
                JSONObject obj = produits.optJSONObject(i);
                if (obj == null) {
                    continue;
                }
                Article article = convertirProduitJson(obj, categorieParDefaut);
                if (article != null) {
                    resultat.add(article);
                }
            }
        } catch (Exception ignore) {
            // Format inattendu, retourne ce qui a pu etre extrait
        }
        return resultat;
    }

    private static Article convertirProduitJson(JSONObject obj, String categorieParDefaut) {
        String id = obj.optString("id", obj.optString("sku", "")).trim();
        String sku = obj.optString("sku", id).trim();
        String titre = obj.optString("displayName", obj.optString("name", "")).trim();
        if (titre.isEmpty()) {
            return null;
        }
        if (id.isEmpty()) {
            id = sku.isEmpty() ? titre : sku;
        }

        String marque = obj.optString("brand", "").trim();
        String categorie = extraireCategorie(obj, categorieParDefaut);
        String urlRelative = obj.optString("url", "").trim();
        String urlProduit = normaliserUrl(urlRelative);
        String image = normaliserImage(obj.optString("image", "").trim());

        String prix = "";
        double prixNumerique = Double.MAX_VALUE;
        JSONObject prices = obj.optJSONObject("prices");
        if (prices != null) {
            prix = prices.optString("price", "").trim();
            prixNumerique = analyserDouble(prices.optString("rawPrice", ""));
        }
        if (prix.isEmpty()) {
            JSONObject displayPrices = obj.optJSONObject("displayPrices");
            if (displayPrices != null) {
                prix = displayPrices.optString("price", "").trim();
            }
        }
        if (prixNumerique == Double.MAX_VALUE && !prix.isEmpty()) {
            prixNumerique = extrairePrixTexte(prix);
        }

        float noteMoyenne = -1f;
        int nombreAvis = 0;
        JSONObject rating = obj.optJSONObject("rating");
        if (rating != null) {
            int total = rating.optInt("totalRatings", 0);
            double moyenne = rating.optDouble("average", -1.0);
            if (total > 0 && moyenne >= 0.0) {
                noteMoyenne = (float) moyenne;
                nombreAvis = total;
            }
        }

        return new Article(
                id,
                sku,
                image,
                urlProduit,
                titre,
                categorie,
                prix,
                prixNumerique,
                marque,
                noteMoyenne,
                nombreAvis,
                "",
                "",
                new ArrayList<>()
        );
    }

    private static List<Article> analyserLdJsonCatalogue(String html, String categorieParDefaut) {
        List<Article> resultat = new ArrayList<>();
        Matcher m = MOTIF_LD_JSON.matcher(html);
        while (m.find()) {
            String bloc = m.group(1);
            if (bloc == null) {
                continue;
            }
            try {
                JSONObject obj = new JSONObject(bloc.trim());
                JSONArray graph = obj.optJSONArray("@graph");
                if (graph != null) {
                    for (int i = 0; i < graph.length(); i++) {
                        JSONObject item = graph.optJSONObject(i);
                        if (item != null && "Product".equals(item.optString("@type"))) {
                            Article a = convertirProduitLdJson(item, categorieParDefaut);
                            if (a != null) {
                                resultat.add(a);
                            }
                        }
                    }
                } else if ("ItemList".equals(obj.optString("@type"))) {
                    JSONArray elements = obj.optJSONArray("itemListElement");
                    if (elements != null) {
                        for (int i = 0; i < elements.length(); i++) {
                            JSONObject elem = elements.optJSONObject(i);
                            JSONObject produit = elem != null ? elem.optJSONObject("item") : null;
                            if (produit != null) {
                                Article a = convertirProduitLdJson(produit, categorieParDefaut);
                                if (a != null) {
                                    resultat.add(a);
                                }
                            }
                        }
                    }
                }
            } catch (Exception ignore) {
                // Ignore les blocs JSON-LD non exploitables
            }
        }
        return resultat;
    }

    private static Article convertirProduitLdJson(JSONObject obj, String categorieParDefaut) {
        String titre = nettoyerHtml(obj.optString("name", ""));
        if (titre.isEmpty()) {
            return null;
        }
        String sku = obj.optString("sku", "").trim();
        String url = normaliserUrl(obj.optString("url", ""));
        String description = nettoyerHtml(obj.optString("description", ""));
        String categorie = obj.optString("category", categorieParDefaut).trim();

        String marque = "";
        JSONObject brand = obj.optJSONObject("brand");
        if (brand != null) {
            marque = brand.optString("name", "").trim();
        }

        String image = "";
        JSONObject imageObj = obj.optJSONObject("image");
        if (imageObj != null) {
            JSONArray contentUrls = imageObj.optJSONArray("contentUrl");
            if (contentUrls != null && contentUrls.length() > 0) {
                image = contentUrls.optString(0, "");
            }
        } else {
            image = obj.optString("image", "");
        }

        String prix = "";
        double prixNumerique = Double.MAX_VALUE;
        JSONObject offers = obj.optJSONObject("offers");
        if (offers != null) {
            String raw = offers.optString("price", "").trim();
            String devise = offers.optString("priceCurrency", "MAD").trim();
            if (!raw.isEmpty()) {
                prixNumerique = analyserDouble(raw);
                prix = raw + ("MAD".equalsIgnoreCase(devise) ? " Dhs" : " " + devise);
            }
        }

        return new Article(
                sku.isEmpty() ? titre : sku,
                sku,
                normaliserImage(image),
                url,
                titre,
                categorie.isEmpty() ? categorieParDefaut : categorie,
                prix,
                prixNumerique,
                marque,
                -1f,
                0,
                description,
                "",
                new ArrayList<>()
        );
    }

    public static Article enrichirDepuisPageDetail(Article base, String htmlDetail) {
        if (base == null || htmlDetail == null || htmlDetail.isEmpty()) {
            return base;
        }

        String description = "";
        String categorie = base.obtenirCategorie();
        String marque = base.obtenirMarque();

        // 1. JSON-LD Product
        Matcher mLd = MOTIF_LD_JSON.matcher(htmlDetail);
        while (mLd.find()) {
            String bloc = mLd.group(1);
            if (bloc == null) {
                continue;
            }
            try {
                JSONObject obj = new JSONObject(bloc.trim());
                JSONArray graph = obj.optJSONArray("@graph");
                JSONObject produit = null;
                if (graph != null) {
                    for (int i = 0; i < graph.length(); i++) {
                        JSONObject item = graph.optJSONObject(i);
                        if (item != null && "Product".equals(item.optString("@type"))) {
                            produit = item;
                            break;
                        }
                    }
                } else if ("Product".equals(obj.optString("@type"))) {
                    produit = obj;
                }
                if (produit != null) {
                    description = nettoyerHtml(produit.optString("description", ""));
                    String catLd = produit.optString("category", "").trim();
                    if (!catLd.isEmpty()) {
                        categorie = catLd;
                    }
                    JSONObject brandObj = produit.optJSONObject("brand");
                    if (brandObj != null && !brandObj.optString("name", "").trim().isEmpty()) {
                        marque = brandObj.optString("name").trim();
                    }
                    break;
                }
            } catch (Exception ignore) {
                // Passe au bloc suivant
            }
        }

        // 2. Descriptif technique (<ul class="-pvm -mvxs -phxl -lsn"><li class="-pvxs"><span class="-b">Cle</span>: Valeur</li></ul>)
        List<Caracteristique> specs = new ArrayList<>();
        if (!categorie.isEmpty()) {
            specs.add(new Caracteristique("Catégorie", categorie));
        }
        if (!marque.isEmpty()) {
            specs.add(new Caracteristique("Marque", marque));
        }
        Matcher mSpec = MOTIF_SPEC_LI.matcher(htmlDetail);
        while (mSpec.find()) {
            String libelle = nettoyerHtml(mSpec.group(1));
            String valeur = nettoyerHtml(mSpec.group(2));
            if (!libelle.isEmpty() && !valeur.isEmpty()) {
                specs.add(new Caracteristique(libelle, valeur));
            }
        }

        return base.avecDetails(description, categorie, marque, specs);
    }

    public static List<AvisJumia> analyserAvis(String htmlAvis) {
        List<AvisJumia> avis = new ArrayList<>();
        if (htmlAvis == null || htmlAvis.isEmpty()) {
            return avis;
        }
        Matcher mBloc = MOTIF_AVIS_BLOC.matcher(htmlAvis);
        while (mBloc.find()) {
            String bloc = mBloc.group(1);
            if (bloc == null) {
                continue;
            }
            Matcher mTitre = MOTIF_AVIS_TITRE.matcher(bloc);
            Matcher mCorps = MOTIF_AVIS_CORPS.matcher(bloc);
            Matcher mMeta = MOTIF_AVIS_META.matcher(bloc);

            String titre = mTitre.find() ? nettoyerHtml(mTitre.group(1)) : "";
            String corps = mCorps.find() ? nettoyerHtml(mCorps.group(1)) : "";
            String texte = !corps.isEmpty() ? corps : titre;
            if (texte.isEmpty()) {
                continue;
            }

            String date = "";
            String auteur = "Client vérifié";
            if (mMeta.find()) {
                date = nettoyerHtml(mMeta.group(1));
                String brutAuteur = nettoyerHtml(mMeta.group(2)).replaceFirst("^par\\s+", "");
                if (!brutAuteur.isEmpty()) {
                    auteur = brutAuteur;
                }
            }
            avis.add(new AvisJumia(auteur, date, texte));
        }
        return avis;
    }

    private static String extraireStoreJson(String html) {
        Matcher m = MOTIF_STORE.matcher(html);
        if (m.find()) {
            return m.group(1);
        }
        int idx = html.indexOf("window.__STORE__=");
        if (idx < 0) {
            idx = html.indexOf("window.__STORE__ =");
        }
        if (idx < 0) {
            return null;
        }
        int debut = html.indexOf('{', idx);
        if (debut < 0) {
            return null;
        }
        int fin = html.indexOf(";</script>", debut);
        if (fin < 0) {
            return null;
        }
        return html.substring(debut, fin).trim();
    }

    private static String extraireCategorie(JSONObject obj, String categorieParDefaut) {
        JSONArray cats = obj.optJSONArray("categories");
        if (cats != null && cats.length() > 0) {
            String derniere = cats.optString(cats.length() - 1, "").trim();
            if (!derniere.isEmpty()) {
                return derniere;
            }
        }
        return categorieParDefaut != null ? categorieParDefaut : "";
    }

    private static String normaliserUrl(String url) {
        if (url == null || url.trim().isEmpty()) {
            return "";
        }
        String propre = url.trim();
        if (propre.startsWith("http://") || propre.startsWith("https://")) {
            return propre;
        }
        if (propre.startsWith("/")) {
            return BASE_URL + propre;
        }
        return BASE_URL + "/" + propre;
    }

    private static String normaliserImage(String url) {
        if (url == null || url.trim().isEmpty()) {
            return "";
        }
        return url.trim().replace("/300x300/", "/520x520/");
    }

    private static double analyserDouble(String valeur) {
        if (valeur == null || valeur.trim().isEmpty()) {
            return Double.MAX_VALUE;
        }
        try {
            return Double.parseDouble(valeur.trim().replace(",", "."));
        } catch (NumberFormatException ignore) {
            return Double.MAX_VALUE;
        }
    }

    private static double extrairePrixTexte(String prixTexte) {
        String chiffres = prixTexte.replaceAll("[^0-9.,]", "").replace(",", ".");
        if (chiffres.isEmpty()) {
            return Double.MAX_VALUE;
        }
        return analyserDouble(chiffres);
    }

    private static String nettoyerHtml(String brut) {
        if (brut == null) {
            return "";
        }
        return Html.fromHtml(brut, Html.FROM_HTML_MODE_LEGACY).toString().trim();
    }
}
