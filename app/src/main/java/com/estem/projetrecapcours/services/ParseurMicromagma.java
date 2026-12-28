package com.estem.projetrecapcours.services;

import android.text.Html;

import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.modele.Article.Caracteristique;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Parseur des reponses JSON de l'API MicroMagma (https://micromagma.ma/api/products/criteria).
 */
public final class ParseurMicromagma {

    public static final String BASE_URL = "https://micromagma.ma";
    public static final String API_BASE_URL = BASE_URL + "/api";
    public static final String STORAGE_BASE_URL = "https://storage.micromagma.ma/micromagma/";

    private static final Pattern MOTIF_SUFFIXE_PRIX = Pattern.compile("\\s*[|–-]\\s*PRIX\\s*$", Pattern.CASE_INSENSITIVE);
    private static final Pattern MOTIF_LD_JSON = Pattern.compile(
            "<script[^>]*type=\"application/ld\\+json\"[^>]*>(.*?)</script>",
            Pattern.DOTALL
    );
    private static final Pattern MOTIF_YOUTUBE_ID = Pattern.compile(
            "(?:youtube\\.com/(?:watch\\?v=|embed/|shorts/)|youtu\\.be/)([A-Za-z0-9_-]{11})"
    );

    private static final Map<String, String> LIBELLES_FAMILLES = new LinkedHashMap<>();
    static {
        LIBELLES_FAMILLES.put("smartphones", "Smartphones");
        LIBELLES_FAMILLES.put("tablettes", "Tablettes");
        LIBELLES_FAMILLES.put("smartwatches", "Watches");
        LIBELLES_FAMILLES.put("laptops", "PCs & Macs");
        LIBELLES_FAMILLES.put("consoles", "Consoles");
        LIBELLES_FAMILLES.put("tv", "TV");
    }

    /**
     * Avis client recupere depuis MicroMagma si expose par l'API.
     */
    public static final class AvisMicromagma {
        public final String auteur;
        public final String date;
        public final String texte;

        public AvisMicromagma(String auteur, String date, String texte) {
            this.auteur = auteur;
            this.date = date;
            this.texte = texte;
        }
    }

    private ParseurMicromagma() {
        // Utilitaire statique
    }

    public static List<Article> analyserCatalogue(String jsonReponse, String categorieParDefaut) {
        List<Article> resultat = new ArrayList<>();
        if (jsonReponse == null || jsonReponse.trim().isEmpty()) {
            return resultat;
        }
        String brut = jsonReponse.trim();
        try {
            JSONArray produits;
            if (brut.startsWith("[")) {
                produits = new JSONArray(brut);
            } else {
                JSONObject racine = new JSONObject(brut);
                produits = racine.optJSONArray("content");
                if (produits == null) {
                    produits = racine.optJSONArray("products");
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
            // Reponse inattendue : retourne les elements valides deja extraits
        }
        return resultat;
    }

    private static Article convertirProduitJson(JSONObject obj, String categorieParDefaut) {
        String nomBrut = chainePropre(obj, "name");
        if (nomBrut.isEmpty()) {
            nomBrut = chainePropre(obj, "title");
        }
        String titre = nettoyerTitre(nomBrut);
        if (titre.isEmpty()) {
            return null;
        }

        String id = obj.isNull("id") ? "" : String.valueOf(obj.opt("id")).trim();
        String reference = chainePropre(obj, "reference");
        String alias = chainePropre(obj, "alias");
        String sku = !reference.isEmpty() ? reference : (!alias.isEmpty() ? alias : id);
        if (id.isEmpty()) {
            id = !sku.isEmpty() ? sku : titre;
        }

        String familyAlias = chainePropre(obj, "familyAlias");
        String categorie = formaterCategorie(familyAlias, categorieParDefaut);
        String marque = extraireMarque(obj);

        double prixNumerique = obj.isNull("price") ? Double.MAX_VALUE : obj.optDouble("price", Double.MAX_VALUE);
        double minPrice = obj.isNull("minPrice") ? -1.0 : obj.optDouble("minPrice", -1.0);
        if (Double.isNaN(prixNumerique) || prixNumerique <= 0.0) {
            if (!Double.isNaN(minPrice) && minPrice > 0.0) {
                prixNumerique = minPrice;
            } else {
                prixNumerique = Double.MAX_VALUE;
            }
        }
        String prixFormate = formaterPrix(prixNumerique);

        String urlImage = chainePropre(obj, "imageUrl");
        if (urlImage.isEmpty()) {
            String image = chainePropre(obj, "image");
            if (!image.isEmpty()) {
                urlImage = image.startsWith("http://") || image.startsWith("https://")
                        ? image
                        : STORAGE_BASE_URL + image;
            }
        }

        String urlProduit = construireUrlProduit(familyAlias, id, alias);

        float noteMoyenne = -1f;
        int nombreAvis = 0;
        if (!obj.isNull("rate")) {
            double rate = obj.optDouble("rate", -1.0);
            if (!Double.isNaN(rate) && rate > 0.0) {
                noteMoyenne = (float) Math.min(5.0, rate);
            }
        }
        if (!obj.isNull("rateCount")) {
            nombreAvis = Math.max(0, obj.optInt("rateCount", 0));
        }

        String description = nettoyerHtml(chainePropre(obj, "description"));
        String youtubeId = extraireYoutubeId(obj);

        List<Caracteristique> specs = new ArrayList<>();
        if (!categorie.isEmpty()) {
            specs.add(new Caracteristique("Catégorie", categorie));
        }
        if (!marque.isEmpty()) {
            specs.add(new Caracteristique("Marque", marque));
        }
        if (!reference.isEmpty()) {
            specs.add(new Caracteristique("Référence", reference));
        }
        if (!Double.isNaN(minPrice) && minPrice > 0.0 && minPrice < prixNumerique) {
            specs.add(new Caracteristique("Prix minimum", formaterPrix(minPrice)));
        }
        String couleurs = extraireCouleurs(obj);
        if (!couleurs.isEmpty()) {
            specs.add(new Caracteristique("Couleurs", couleurs));
        }

        return new Article(
                id,
                sku,
                urlImage,
                urlProduit,
                titre,
                categorie,
                prixFormate,
                prixNumerique,
                marque,
                noteMoyenne,
                nombreAvis,
                description,
                youtubeId,
                specs
        );
    }

    public static Article enrichirDepuisJsonDetail(Article base, String jsonDetail) {
        if (base == null || jsonDetail == null || jsonDetail.trim().isEmpty()) {
            return base;
        }
        try {
            JSONObject obj = new JSONObject(jsonDetail.trim());
            String description = nettoyerHtml(chainePropre(obj, "description"));
            if (description.isEmpty()) {
                description = nettoyerHtml(chainePropre(obj, "shortDescription"));
            }
            if (description.isEmpty()) {
                description = nettoyerHtml(chainePropre(obj, "resume"));
            }

            String familyAlias = chainePropre(obj, "familyAlias");
            String categorie = formaterCategorie(familyAlias, base.obtenirCategorie());
            String marque = extraireMarque(obj);
            if (marque.isEmpty()) {
                marque = base.obtenirMarque();
            }

            String youtubeId = extraireYoutubeId(obj);
            if (youtubeId.isEmpty()) {
                youtubeId = base.obtenirIdentifiantVideoYoutube();
            }

            List<Caracteristique> specs = new ArrayList<>();
            Map<String, String> vus = new LinkedHashMap<>();

            for (Caracteristique existing : base.obtenirCaracteristiques()) {
                if (!existing.obtenirLibelle().isEmpty() && !existing.obtenirValeur().isEmpty()) {
                    vus.put(existing.obtenirLibelle(), existing.obtenirValeur());
                }
            }
            if (!categorie.isEmpty()) {
                vus.put("Catégorie", categorie);
            }
            if (!marque.isEmpty()) {
                vus.put("Marque", marque);
            }
            String reference = chainePropre(obj, "reference");
            if (!reference.isEmpty()) {
                vus.put("Référence", reference);
            }
            String couleurs = extraireCouleurs(obj);
            if (!couleurs.isEmpty()) {
                vus.put("Couleurs", couleurs);
            }

            // Extraction de la fiche technique reelle MicroMagma ("fields") et fallbacks
            ajouterSpecsDepuisObjetOuTableau(obj.opt("fields"), vus);
            ajouterSpecsDepuisObjetOuTableau(obj.opt("specifications"), vus);
            ajouterSpecsDepuisObjetOuTableau(obj.opt("technicalSheet"), vus);
            ajouterSpecsDepuisObjetOuTableau(obj.opt("characteristics"), vus);
            ajouterSpecsDepuisObjetOuTableau(obj.opt("features"), vus);
            ajouterSpecsDepuisObjetOuTableau(obj.opt("attributes"), vus);

            for (Map.Entry<String, String> entree : vus.entrySet()) {
                specs.add(new Caracteristique(entree.getKey(), entree.getValue()));
            }

            String finalDesc = !description.isEmpty() ? description : base.obtenirDescription();
            return new Article(
                    base.obtenirIdentifiant(),
                    !reference.isEmpty() ? reference : base.obtenirSku(),
                    base.obtenirUrlImage(),
                    base.obtenirUrlProduit(),
                    base.obtenirTitre(),
                    categorie,
                    base.obtenirPrix(),
                    base.obtenirPrixNumerique(),
                    marque,
                    base.obtenirNoteMoyenne(),
                    base.obtenirNombreAvis(),
                    finalDesc,
                    youtubeId,
                    specs
            );
        } catch (Exception ignore) {
            return base;
        }
    }

    public static Article enrichirDepuisHtmlDetail(Article base, String htmlDetail) {
        if (base == null || htmlDetail == null || htmlDetail.isEmpty()) {
            return base;
        }
        String description = "";
        String categorie = base.obtenirCategorie();
        String marque = base.obtenirMarque();

        Matcher mLd = MOTIF_LD_JSON.matcher(htmlDetail);
        while (mLd.find()) {
            String bloc = mLd.group(1);
            if (bloc == null) {
                continue;
            }
            try {
                JSONObject obj = new JSONObject(bloc.trim());
                JSONObject produit = null;
                JSONArray graph = obj.optJSONArray("@graph");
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
                    String desc = nettoyerHtml(produit.optString("description", ""));
                    if (!desc.isEmpty()) {
                        description = desc;
                    }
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
                // Passe au bloc JSON-LD suivant
            }
        }

        return base.avecDetails(description, categorie, marque, base.obtenirCaracteristiques());
    }

    public static List<AvisMicromagma> analyserAvis(String jsonReponse) {
        List<AvisMicromagma> avis = new ArrayList<>();
        if (jsonReponse == null || jsonReponse.trim().isEmpty()) {
            return avis;
        }
        String brut = jsonReponse.trim();
        try {
            JSONArray tab;
            if (brut.startsWith("[")) {
                tab = new JSONArray(brut);
            } else {
                JSONObject obj = new JSONObject(brut);
                tab = obj.optJSONArray("content");
                if (tab == null) {
                    tab = obj.optJSONArray("comments");
                }
                if (tab == null) {
                    tab = obj.optJSONArray("reviews");
                }
            }
            if (tab == null) {
                return avis;
            }
            FormateurDateFrancais formateurDate = new FormateurDateFrancais("Date inconnue");
            for (int i = 0; i < tab.length(); i++) {
                JSONObject item = tab.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String texte = chainePropre(item, "comment");
                if (texte.isEmpty()) {
                    texte = chainePropre(item, "content");
                }
                if (texte.isEmpty()) {
                    texte = chainePropre(item, "text");
                }
                if (texte.isEmpty()) {
                    texte = chainePropre(item, "review");
                }
                texte = nettoyerHtml(texte);
                if (texte.isEmpty()) {
                    continue;
                }

                String auteur = chainePropre(item, "author");
                if (auteur.isEmpty()) {
                    auteur = chainePropre(item, "userName");
                }
                if (auteur.isEmpty()) {
                    auteur = chainePropre(item, "fullName");
                }
                if (auteur.isEmpty()) {
                    auteur = "Client vérifié";
                }

                String dateBrute = chainePropre(item, "createdAt");
                if (dateBrute.isEmpty()) {
                    dateBrute = chainePropre(item, "date");
                }
                String date = dateBrute.isEmpty() ? "" : formateurDate.formater(dateBrute);
                avis.add(new AvisMicromagma(auteur, date, texte));
            }
        } catch (Exception ignore) {
            // Aucun avis exploitable
        }
        return avis;
    }

    private static void ajouterSpecsDepuisObjetOuTableau(Object source, Map<String, String> vus) {
        if (source == null) {
            return;
        }
        if (source instanceof JSONArray) {
            JSONArray tab = (JSONArray) source;
            for (int i = 0; i < tab.length(); i++) {
                JSONObject item = tab.optJSONObject(i);
                if (item == null) {
                    continue;
                }
                String cle = chainePropre(item, "label");
                if (cle.isEmpty()) {
                    cle = chainePropre(item, "name");
                }
                if (cle.isEmpty()) {
                    cle = chainePropre(item, "key");
                }
                String val = chainePropre(item, "value");
                if (!cle.isEmpty() && !val.isEmpty()) {
                    vus.put(cle, nettoyerHtml(val));
                }
            }
        } else if (source instanceof JSONObject) {
            JSONObject obj = (JSONObject) source;
            Iterator<String> cles = obj.keys();
            while (cles.hasNext()) {
                String cle = cles.next();
                if (!obj.isNull(cle)) {
                    Object val = obj.opt(cle);
                    if (val instanceof String || val instanceof Number || val instanceof Boolean) {
                        String texteVal = String.valueOf(val).trim();
                        if (!texteVal.isEmpty()) {
                            vus.put(cle, nettoyerHtml(texteVal));
                        }
                    }
                }
            }
        }
    }

    private static String formaterCategorie(String familyAlias, String categorieParDefaut) {
        if (familyAlias != null && !familyAlias.trim().isEmpty()) {
            String cle = familyAlias.trim().toLowerCase(Locale.ROOT);
            String libelle = LIBELLES_FAMILLES.get(cle);
            if (libelle != null) {
                return libelle;
            }
            return familyAlias.trim().substring(0, 1).toUpperCase(Locale.FRENCH)
                    + familyAlias.trim().substring(1);
        }
        return categorieParDefaut != null ? categorieParDefaut : "";
    }

    private static String construireUrlProduit(String familyAlias, String id, String alias) {
        if (familyAlias.isEmpty() || id.isEmpty() || alias.isEmpty()) {
            return "";
        }
        return BASE_URL + "/" + familyAlias + "/item/" + id + "-" + alias;
    }

    private static String extraireMarque(JSONObject obj) {
        if (obj.isNull("brand")) {
            return chainePropre(obj, "brandName");
        }
        Object brand = obj.opt("brand");
        if (brand instanceof JSONObject) {
            return chainePropre((JSONObject) brand, "name");
        }
        String texte = String.valueOf(brand).trim();
        return "null".equalsIgnoreCase(texte) ? "" : texte;
    }

    private static String extraireCouleurs(JSONObject obj) {
        JSONArray colors = obj.optJSONArray("colors");
        if (colors == null || colors.length() == 0) {
            return "";
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < colors.length(); i++) {
            if (colors.isNull(i)) {
                continue;
            }
            String couleur = colors.optString(i, "").trim();
            if (couleur.isEmpty()) {
                continue;
            }
            if (sb.length() > 0) {
                sb.append(", ");
            }
            sb.append(couleur);
        }
        return sb.toString();
    }

    private static String extraireYoutubeId(JSONObject obj) {
        String[] champs = {"youtubeId", "videoUrl", "video"};
        for (String champ : champs) {
            String brut = chainePropre(obj, champ);
            if (brut.isEmpty()) {
                continue;
            }
            if (brut.matches("^[A-Za-z0-9_-]{11}$")) {
                return brut;
            }
            Matcher m = MOTIF_YOUTUBE_ID.matcher(brut);
            if (m.find()) {
                return m.group(1);
            }
        }
        return "";
    }

    public static String formaterPrix(double prix) {
        if (Double.isNaN(prix) || prix <= 0.0 || prix == Double.MAX_VALUE) {
            return "";
        }
        DecimalFormatSymbols symboles = new DecimalFormatSymbols(Locale.FRANCE);
        symboles.setGroupingSeparator(' ');
        symboles.setDecimalSeparator(',');
        boolean entier = Math.abs(prix - Math.rint(prix)) < 0.005;
        DecimalFormat format = new DecimalFormat(entier ? "#,##0" : "#,##0.00", symboles);
        return format.format(prix) + " DH";
    }

    private static String nettoyerTitre(String nomBrut) {
        if (nomBrut == null) {
            return "";
        }
        return MOTIF_SUFFIXE_PRIX.matcher(nomBrut.trim()).replaceAll("").trim();
    }

    private static String chainePropre(JSONObject obj, String cle) {
        if (obj == null || cle == null || obj.isNull(cle)) {
            return "";
        }
        String valeur = obj.optString(cle, "").trim();
        return "null".equalsIgnoreCase(valeur) ? "" : valeur;
    }

    private static String nettoyerHtml(String brut) {
        if (brut == null || brut.isEmpty()) {
            return "";
        }
        return Html.fromHtml(brut, Html.FROM_HTML_MODE_LEGACY).toString().trim();
    }
}
