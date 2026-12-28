package com.estem.projetrecapcours.services;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Persiste uniquement les vraies interactions de l'utilisateur (J'aime, Je n'aime pas
 * et commentaires publies) via SharedPreferences. Aucune donnee mock pre-remplie.
 */
public final class GestionnaireInteractionsProduits {

    private static final String NOM_PREFERENCES = "interactions_produits_micromagma";
    private static final String CLE_LIKES = "likes";
    private static final String CLE_DISLIKES = "dislikes";
    private static final String CLE_COMMENTAIRES = "commentaires";

    public static final class Commentaire {
        private final String auteur;
        private final String date;
        private final String texte;

        public Commentaire(String auteur, String date, String texte) {
            this.auteur = auteur != null ? auteur.trim() : "";
            this.date = date != null ? date.trim() : "";
            this.texte = texte != null ? texte.trim() : "";
        }

        public String obtenirAuteur() {
            return auteur;
        }

        public String obtenirDate() {
            return date;
        }

        public String obtenirTexte() {
            return texte;
        }

        public String obtenirInitiale() {
            if (auteur.isEmpty()) {
                return "?";
            }
            return auteur.substring(0, 1).toUpperCase(Locale.FRENCH);
        }
    }

    public static final class EtatInteraction {
        private int nombreLikes;
        private int nombreDislikes;
        private boolean estAime;
        private boolean estDesapprouve;
        private final List<Commentaire> commentaires = new ArrayList<>();

        public int obtenirNombreLikes() {
            return nombreLikes;
        }

        public int obtenirNombreDislikes() {
            return nombreDislikes;
        }

        public boolean estAime() {
            return estAime;
        }

        public boolean estDesapprouve() {
            return estDesapprouve;
        }

        public int obtenirNombreCommentaires() {
            return commentaires.size();
        }

        public List<Commentaire> obtenirCommentaires() {
            return Collections.unmodifiableList(commentaires);
        }
    }

    private static volatile GestionnaireInteractionsProduits instance;
    private final Map<String, EtatInteraction> etatsParProduit = new HashMap<>();
    private SharedPreferences preferences;

    public static GestionnaireInteractionsProduits obtenirInstance(Context contexte) {
        if (instance == null) {
            synchronized (GestionnaireInteractionsProduits.class) {
                if (instance == null) {
                    instance = new GestionnaireInteractionsProduits(contexte.getApplicationContext());
                }
            }
        }
        return instance;
    }

    private GestionnaireInteractionsProduits(Context contexte) {
        this.preferences = contexte.getSharedPreferences(NOM_PREFERENCES, Context.MODE_PRIVATE);
    }

    public EtatInteraction obtenirEtat(String idProduit) {
        if (idProduit == null || idProduit.trim().isEmpty()) {
            return new EtatInteraction();
        }
        String cle = idProduit.trim();
        EtatInteraction etat = etatsParProduit.get(cle);
        if (etat == null) {
            etat = chargerDepuisPreferences(cle);
            etatsParProduit.put(cle, etat);
        }
        return etat;
    }

    public boolean basculerLike(String idProduit) {
        EtatInteraction etat = obtenirEtat(idProduit);
        if (etat.estAime) {
            etat.estAime = false;
            etat.nombreLikes = Math.max(0, etat.nombreLikes - 1);
            sauvegarder(idProduit, etat);
            return false;
        }
        etat.estAime = true;
        etat.nombreLikes++;
        if (etat.estDesapprouve) {
            etat.estDesapprouve = false;
            etat.nombreDislikes = Math.max(0, etat.nombreDislikes - 1);
        }
        sauvegarder(idProduit, etat);
        return true;
    }

    public boolean basculerDislike(String idProduit) {
        EtatInteraction etat = obtenirEtat(idProduit);
        if (etat.estDesapprouve) {
            etat.estDesapprouve = false;
            etat.nombreDislikes = Math.max(0, etat.nombreDislikes - 1);
            sauvegarder(idProduit, etat);
            return false;
        }
        etat.estDesapprouve = true;
        etat.nombreDislikes++;
        if (etat.estAime) {
            etat.estAime = false;
            etat.nombreLikes = Math.max(0, etat.nombreLikes - 1);
        }
        sauvegarder(idProduit, etat);
        return true;
    }

    public void ajouterCommentaire(String idProduit, String auteur, String texte) {
        if (texte == null) {
            return;
        }
        String propre = texte.trim();
        if (propre.isEmpty()) {
            return;
        }
        String dateDuJour = new SimpleDateFormat("d MMM yyyy", Locale.FRENCH).format(new Date());
        String nomAuteur = (auteur != null && !auteur.trim().isEmpty()) ? auteur.trim() : "Vous";
        EtatInteraction etat = obtenirEtat(idProduit);
        etat.commentaires.add(0, new Commentaire(nomAuteur, dateDuJour, propre));
        sauvegarder(idProduit, etat);
    }

    private EtatInteraction chargerDepuisPreferences(String idProduit) {
        EtatInteraction etat = new EtatInteraction();
        if (preferences == null) {
            return etat;
        }
        String brut = preferences.getString(idProduit, "");
        if (brut == null || brut.isEmpty()) {
            return etat;
        }
        try {
            JSONObject obj = new JSONObject(brut);
            etat.estAime = obj.optBoolean("estAime", false);
            etat.estDesapprouve = obj.optBoolean("estDesapprouve", false);
            etat.nombreLikes = obj.optInt(CLE_LIKES, etat.estAime ? 1 : 0);
            etat.nombreDislikes = obj.optInt(CLE_DISLIKES, etat.estDesapprouve ? 1 : 0);
            JSONArray tab = obj.optJSONArray(CLE_COMMENTAIRES);
            if (tab != null) {
                for (int i = 0; i < tab.length(); i++) {
                    JSONObject c = tab.optJSONObject(i);
                    if (c != null) {
                        etat.commentaires.add(new Commentaire(
                                c.optString("auteur", "Vous"),
                                c.optString("date", ""),
                                c.optString("texte", "")
                        ));
                    }
                }
            }
        } catch (Exception ignore) {
            // Reinitialise si corrompu
        }
        return etat;
    }

    private void sauvegarder(String idProduit, EtatInteraction etat) {
        if (preferences == null || idProduit == null) {
            return;
        }
        try {
            JSONObject obj = new JSONObject();
            obj.put("estAime", etat.estAime);
            obj.put("estDesapprouve", etat.estDesapprouve);
            obj.put(CLE_LIKES, etat.nombreLikes);
            obj.put(CLE_DISLIKES, etat.nombreDislikes);
            JSONArray tab = new JSONArray();
            for (Commentaire c : etat.commentaires) {
                JSONObject item = new JSONObject();
                item.put("auteur", c.obtenirAuteur());
                item.put("date", c.obtenirDate());
                item.put("texte", c.obtenirTexte());
                tab.put(item);
            }
            obj.put(CLE_COMMENTAIRES, tab);
            preferences.edit().putString(idProduit.trim(), obj.toString()).apply();
        } catch (Exception ignore) {
            // Ignore les erreurs de serialisation
        }
    }
}
