package com.estem.projetrecapcours.services;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Conserve l'etat en memoire des mentions J'aime, Je n'aime pas et commentaires
 * avec des donnees mock de depart pour chaque produit.
 * Responsabilite unique : gerer les compteurs et interactions utilisateur des cartes.
 */
public final class GestionnaireInteractionsProduits {

    /**
     * Etat mutable interne d'un produit.
     */
    public static final class EtatInteraction {
        private int nombreLikes;
        private int nombreDislikes;
        private boolean estAime;
        private boolean estDesapprouve;
        private final List<String> commentaires;

        EtatInteraction(int nombreLikes, int nombreDislikes, List<String> commentairesInitiaux) {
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

        public List<String> obtenirCommentaires() {
            return Collections.unmodifiableList(commentaires);
        }
    }

    private final Map<String, EtatInteraction> etatsParProduit = new HashMap<>();

    public GestionnaireInteractionsProduits() {
        initialiserDonneesSimulees();
    }

    private void initialiserDonneesSimulees() {
        enregistrer("prod_01", 128, 3, "Très bel écran OLED et excellente autonomie.", "La finition titane est vraiment réussie.");
        enregistrer("prod_02", 94, 4, "Le format pliable est pratique pour travailler.");
        enregistrer("prod_03", 76, 2, "Très silencieux dans la chambre.");
        enregistrer("prod_04", 53, 5, "Rafraîchit rapidement le bureau.");
        enregistrer("prod_05", 41, 1);
        enregistrer("prod_06", 67, 2, "Gain de temps appréciable sur le repassage.");
        enregistrer("prod_07", 89, 3, "Grand volume et design inox propre.");
        enregistrer("prod_08", 62, 2);
        enregistrer("prod_09", 48, 1);
        enregistrer("prod_10", 57, 2);
        enregistrer("prod_11", 112, 4, "Bonne puissance d'aspiration sur les tapis.");
        enregistrer("prod_12", 84, 3, "Cartographie très précise.");
        enregistrer("prod_13", 95, 2, "Crème épaisse et température parfaite.");
        enregistrer("prod_14", 39, 1);
        enregistrer("prod_15", 51, 2);
        enregistrer("prod_16", 104, 3, "Cuisson rapide avec très peu d'huile.");
        enregistrer("prod_17", 46, 1);
        enregistrer("prod_18", 73, 2);
        enregistrer("prod_19", 68, 2);
        enregistrer("prod_20", 142, 4, "Qualité d'image impressionnante en 4K.");
    }

    private void enregistrer(String idProduit, int likes, int dislikes, String... commentairesInitiaux) {
        List<String> liste = new ArrayList<>();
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
            etat = new EtatInteraction(12, 0, null);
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

    public void ajouterCommentaire(String idProduit, String commentaire) {
        if (commentaire == null) {
            return;
        }
        String propre = commentaire.trim();
        if (propre.isEmpty()) {
            return;
        }
        obtenirEtat(idProduit).commentaires.add(0, propre);
    }
}
