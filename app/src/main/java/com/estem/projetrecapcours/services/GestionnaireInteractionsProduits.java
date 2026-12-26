package com.estem.projetrecapcours.services;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Conserve l'etat partage (mentions J'aime, Je n'aime pas et commentaires)
 * entre la grille d'accueil et la fiche produit detaillee.
 */
public final class GestionnaireInteractionsProduits {

    /**
     * Commentaire associe a un produit avec auteur, date lisible et texte.
     */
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

    /**
     * Etat mutable interne d'un produit.
     */
    public static final class EtatInteraction {
        private int nombreLikes;
        private int nombreDislikes;
        private boolean estAime;
        private boolean estDesapprouve;
        private final List<Commentaire> commentaires;

        EtatInteraction(int nombreLikes, int nombreDislikes, List<Commentaire> commentairesInitiaux) {
            this.nombreLikes = nombreLikes;
            this.nombreDislikes = nombreDislikes;
            this.commentaires = new ArrayList<>();
            if (commentairesInitiaux != null) {
                this.commentaires.addAll(commentairesInitiaux);
            }
        }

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

        /**
         * Calcule une note sur 5 a partir des votes existants uniquement.
         * Retourne -1f s'il n'existe aucun vote afin de masquer les etoiles.
         */
        public float obtenirNoteSurCinq() {
            int total = nombreLikes + nombreDislikes;
            if (total <= 0) {
                return -1f;
            }
            return 5f * ((float) nombreLikes / (float) total);
        }
    }

    private static volatile GestionnaireInteractionsProduits instance;
    private final Map<String, EtatInteraction> etatsParProduit = new HashMap<>();

    public static GestionnaireInteractionsProduits obtenirInstance() {
        if (instance == null) {
            synchronized (GestionnaireInteractionsProduits.class) {
                if (instance == null) {
                    instance = new GestionnaireInteractionsProduits();
                }
            }
        }
        return instance;
    }

    public GestionnaireInteractionsProduits() {
        initialiserDonneesSimulees();
    }

    private void initialiserDonneesSimulees() {
        enregistrer("prod_01", 128, 3,
                new Commentaire("Amine", "22 déc. 2026", "Très bel écran OLED et excellente autonomie."),
                new Commentaire("Salma", "21 déc. 2026", "La finition titane est vraiment réussie."));
        enregistrer("prod_02", 94, 4,
                new Commentaire("Youssef", "20 déc. 2026", "Le format pliable est pratique pour travailler."));
        enregistrer("prod_03", 76, 2,
                new Commentaire("Nadia", "19 déc. 2026", "Très silencieux dans la chambre."));
        enregistrer("prod_04", 53, 5,
                new Commentaire("Karim", "18 déc. 2026", "Rafraîchit rapidement le bureau."));
        enregistrer("prod_05", 41, 1);
        enregistrer("prod_06", 67, 2,
                new Commentaire("Imane", "16 déc. 2026", "Gain de temps appréciable sur le repassage."));
        enregistrer("prod_07", 89, 3,
                new Commentaire("Mehdi", "15 déc. 2026", "Grand volume et design inox propre."));
        enregistrer("prod_08", 62, 2);
        enregistrer("prod_09", 48, 1);
        enregistrer("prod_10", 57, 2);
        enregistrer("prod_11", 112, 4,
                new Commentaire("Hajar", "11 déc. 2026", "Bonne puissance d'aspiration sur les tapis."));
        enregistrer("prod_12", 84, 3,
                new Commentaire("Omar", "10 déc. 2026", "Cartographie très précise."));
        enregistrer("prod_13", 95, 2,
                new Commentaire("Kenza", "9 déc. 2026", "Crème épaisse et température parfaite."));
        enregistrer("prod_14", 39, 1);
        enregistrer("prod_15", 51, 2);
        enregistrer("prod_16", 104, 3,
                new Commentaire("Tarik", "6 déc. 2026", "Cuisson rapide avec très peu d'huile."));
        enregistrer("prod_17", 46, 1);
        enregistrer("prod_18", 73, 2);
        enregistrer("prod_19", 68, 2);
        enregistrer("prod_20", 142, 4,
                new Commentaire("Lina", "2 déc. 2026", "Qualité d'image impressionnante en 4K."));
    }

    private void enregistrer(String idProduit, int likes, int dislikes, Commentaire... commentairesInitiaux) {
        List<Commentaire> liste = new ArrayList<>();
        if (commentairesInitiaux != null) {
            Collections.addAll(liste, commentairesInitiaux);
        }
        etatsParProduit.put(idProduit, new EtatInteraction(likes, dislikes, liste));
    }

    public EtatInteraction obtenirEtat(String idProduit) {
        if (idProduit == null) {
            return new EtatInteraction(0, 0, null);
        }
        EtatInteraction etat = etatsParProduit.get(idProduit);
        if (etat == null) {
            etat = new EtatInteraction(0, 0, null);
            etatsParProduit.put(idProduit, etat);
        }
        return etat;
    }

    /**
     * Bascule l'etat Like du produit. Retourne true si le produit devient aime.
     */
    public boolean basculerLike(String idProduit) {
        EtatInteraction etat = obtenirEtat(idProduit);
        if (etat.estAime) {
            etat.estAime = false;
            etat.nombreLikes = Math.max(0, etat.nombreLikes - 1);
            return false;
        }
        etat.estAime = true;
        etat.nombreLikes++;
        if (etat.estDesapprouve) {
            etat.estDesapprouve = false;
            etat.nombreDislikes = Math.max(0, etat.nombreDislikes - 1);
        }
        return true;
    }

    /**
     * Bascule l'etat Dislike du produit. Retourne true si le produit devient desapprouve.
     */
    public boolean basculerDislike(String idProduit) {
        EtatInteraction etat = obtenirEtat(idProduit);
        if (etat.estDesapprouve) {
            etat.estDesapprouve = false;
            etat.nombreDislikes = Math.max(0, etat.nombreDislikes - 1);
            return false;
        }
        etat.estDesapprouve = true;
        etat.nombreDislikes++;
        if (etat.estAime) {
            etat.estAime = false;
            etat.nombreLikes = Math.max(0, etat.nombreLikes - 1);
        }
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
        obtenirEtat(idProduit).commentaires.add(0, new Commentaire(nomAuteur, dateDuJour, propre));
    }
}
