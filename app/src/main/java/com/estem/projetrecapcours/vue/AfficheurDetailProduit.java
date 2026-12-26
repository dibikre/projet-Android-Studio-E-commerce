package com.estem.projetrecapcours.vue;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.bumptech.glide.Glide;
import com.estem.projetrecapcours.R;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits.Commentaire;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits.EtatInteraction;

import java.util.List;

/**
 * Remplit la fiche detaillee du produit conforme a l'ordre de DESIGN.md.
 * Masque automatiquement les donnees absentes (note, apercu, caracteristiques).
 */
public final class AfficheurDetailProduit {

    private final Context contexte;
    private final ImageView imageProduit;
    private final TextView texteTitre;
    private final TextView textePrix;
    private final View conteneurEtoiles;
    private final ImageView[] etoiles;
    private final ImageView iconeLike;
    private final TextView texteCompteurLike;
    private final ImageView iconeDislike;
    private final TextView texteCompteurDislike;
    private final View carteApercu;
    private final TextView texteDescription;
    private final View carteSpecifications;
    private final View ligneCategorie;
    private final View sepCategorie;
    private final TextView texteCategorie;
    private final View ligneMarque;
    private final View sepMarque;
    private final TextView texteMarque;
    private final View lignePuissance;
    private final View sepPuissance;
    private final TextView textePuissance;
    private final View ligneCapacite;
    private final View sepCapacite;
    private final TextView texteCapacite;
    private final View ligneGarantie;
    private final TextView texteGarantie;
    private final TextView texteTitreCommentaires;
    private final TextView texteAucunCommentaire;
    private final LinearLayout conteneurCommentaires;
    private final int couleurCoeur;
    private final int couleurTextePrincipal;
    private final int couleurTexteSecondaire;

    public AfficheurDetailProduit(View vueRacine) {
        this.contexte = vueRacine.getContext();
        this.imageProduit = vueRacine.findViewById(R.id.image_detail_produit);
        this.texteTitre = vueRacine.findViewById(R.id.texte_titre_detail);
        this.textePrix = vueRacine.findViewById(R.id.texte_prix_detail);
        this.conteneurEtoiles = vueRacine.findViewById(R.id.conteneur_etoiles_detail);
        this.etoiles = new ImageView[]{
                vueRacine.findViewById(R.id.etoile_detail_1),
                vueRacine.findViewById(R.id.etoile_detail_2),
                vueRacine.findViewById(R.id.etoile_detail_3),
                vueRacine.findViewById(R.id.etoile_detail_4),
                vueRacine.findViewById(R.id.etoile_detail_5)
        };
        this.iconeLike = vueRacine.findViewById(R.id.icone_like_detail);
        this.texteCompteurLike = vueRacine.findViewById(R.id.texte_compteur_like_detail);
        this.iconeDislike = vueRacine.findViewById(R.id.icone_dislike_detail);
        this.texteCompteurDislike = vueRacine.findViewById(R.id.texte_compteur_dislike_detail);
        this.carteApercu = vueRacine.findViewById(R.id.carte_apercu);
        this.texteDescription = vueRacine.findViewById(R.id.texte_description_detail);
        this.carteSpecifications = vueRacine.findViewById(R.id.carte_specifications);
        this.ligneCategorie = vueRacine.findViewById(R.id.ligne_categorie);
        this.sepCategorie = vueRacine.findViewById(R.id.sep_categorie);
        this.texteCategorie = vueRacine.findViewById(R.id.texte_categorie_detail);
        this.ligneMarque = vueRacine.findViewById(R.id.ligne_marque);
        this.sepMarque = vueRacine.findViewById(R.id.sep_marque);
        this.texteMarque = vueRacine.findViewById(R.id.texte_marque_detail);
        this.lignePuissance = vueRacine.findViewById(R.id.ligne_puissance);
        this.sepPuissance = vueRacine.findViewById(R.id.sep_puissance);
        this.textePuissance = vueRacine.findViewById(R.id.texte_puissance_detail);
        this.ligneCapacite = vueRacine.findViewById(R.id.ligne_capacite);
        this.sepCapacite = vueRacine.findViewById(R.id.sep_capacite);
        this.texteCapacite = vueRacine.findViewById(R.id.texte_capacite_detail);
        this.ligneGarantie = vueRacine.findViewById(R.id.ligne_garantie);
        this.texteGarantie = vueRacine.findViewById(R.id.texte_garantie_detail);
        this.texteTitreCommentaires = vueRacine.findViewById(R.id.texte_titre_commentaires_detail);
        this.texteAucunCommentaire = vueRacine.findViewById(R.id.texte_aucun_commentaire_detail);
        this.conteneurCommentaires = vueRacine.findViewById(R.id.conteneur_commentaires_detail);
        this.couleurCoeur = ContextCompat.getColor(contexte, R.color.coeur);
        this.couleurTextePrincipal = ContextCompat.getColor(contexte, R.color.texte_principal);
        this.couleurTexteSecondaire = ContextCompat.getColor(contexte, R.color.texte_secondaire);
    }

    public void afficher(Article article) {
        Glide.with(imageProduit)
                .load(article.obtenirRessourceImage())
                .fitCenter()
                .into(imageProduit);

        texteTitre.setText(article.obtenirTitre());
        textePrix.setText(article.obtenirPrix());

        String description = article.obtenirDescription().trim();
        if (description.isEmpty()) {
            carteApercu.setVisibility(View.GONE);
        } else {
            carteApercu.setVisibility(View.VISIBLE);
            texteDescription.setText(description);
        }

        boolean aCategorie = afficherLigneSpec(ligneCategorie, sepCategorie, texteCategorie, article.obtenirCategorie());
        boolean aMarque = afficherLigneSpec(ligneMarque, sepMarque, texteMarque, article.obtenirMarque());
        boolean aPuissance = afficherLigneSpec(lignePuissance, sepPuissance, textePuissance, article.obtenirPuissance());
        boolean aCapacite = afficherLigneSpec(ligneCapacite, sepCapacite, texteCapacite, article.obtenirCapacite());
        boolean aGarantie = afficherLigneSpec(ligneGarantie, null, texteGarantie, article.obtenirGarantie());

        carteSpecifications.setVisibility(
                (aCategorie || aMarque || aPuissance || aCapacite || aGarantie) ? View.VISIBLE : View.GONE
        );

        // Masque le dernier separateur si la ligne garantie est absente
        if (!aGarantie) {
            if (aCapacite) {
                sepCapacite.setVisibility(View.GONE);
            } else if (aPuissance) {
                sepPuissance.setVisibility(View.GONE);
            } else if (aMarque) {
                sepMarque.setVisibility(View.GONE);
            } else if (aCategorie) {
                sepCategorie.setVisibility(View.GONE);
            }
        }
    }

    private boolean afficherLigneSpec(View ligne, View separateur, TextView champValeur, String valeur) {
        boolean presente = valeur != null && !valeur.trim().isEmpty();
        ligne.setVisibility(presente ? View.VISIBLE : View.GONE);
        if (separateur != null) {
            separateur.setVisibility(presente ? View.VISIBLE : View.GONE);
        }
        if (presente) {
            champValeur.setText(valeur.trim());
        }
        return presente;
    }

    public void afficherInteractions(EtatInteraction etat) {
        if (etat == null) {
            return;
        }
        AfficheurEtoiles.afficher(conteneurEtoiles, etoiles, etat.obtenirNoteSurCinq());

        iconeLike.setImageResource(
                etat.estAime() ? R.drawable.icone_coeur_rempli : R.drawable.icone_coeur_contour
        );
        texteCompteurLike.setText(String.valueOf(etat.obtenirNombreLikes()));
        texteCompteurLike.setTextColor(etat.estAime() ? couleurCoeur : couleurTexteSecondaire);

        iconeDislike.setImageResource(
                etat.estDesapprouve() ? R.drawable.icone_pouce_bas_actif : R.drawable.icone_pouce_bas
        );
        texteCompteurDislike.setText(String.valueOf(etat.obtenirNombreDislikes()));
        texteCompteurDislike.setTextColor(
                etat.estDesapprouve() ? couleurTextePrincipal : couleurTexteSecondaire
        );

        afficherCommentaires(etat.obtenirCommentaires());
    }

    private void afficherCommentaires(List<Commentaire> commentaires) {
        conteneurCommentaires.removeAllViews();
        int total = commentaires != null ? commentaires.size() : 0;
        texteTitreCommentaires.setText(
                total > 0
                        ? contexte.getString(R.string.section_commentaires) + " (" + total + ")"
                        : contexte.getString(R.string.section_commentaires)
        );

        if (total == 0) {
            texteAucunCommentaire.setVisibility(View.VISIBLE);
            conteneurCommentaires.setVisibility(View.GONE);
            return;
        }

        texteAucunCommentaire.setVisibility(View.GONE);
        conteneurCommentaires.setVisibility(View.VISIBLE);
        LayoutInflater gonfleur = LayoutInflater.from(contexte);
        int hauteurSeparateur = Math.max(1, Math.round(contexte.getResources().getDisplayMetrics().density));
        int couleurSeparateur = ContextCompat.getColor(contexte, R.color.separateur);

        for (int i = 0; i < total; i++) {
            Commentaire commentaire = commentaires.get(i);
            View vueItem = gonfleur.inflate(R.layout.element_commentaire, conteneurCommentaires, false);

            TextView texteInitiale = vueItem.findViewById(R.id.texte_initiale_auteur);
            TextView texteAuteur = vueItem.findViewById(R.id.texte_auteur_commentaire);
            TextView texteDate = vueItem.findViewById(R.id.texte_date_commentaire);
            TextView texteCorps = vueItem.findViewById(R.id.texte_corps_commentaire);

            texteInitiale.setText(commentaire.obtenirInitiale());
            texteAuteur.setText(commentaire.obtenirAuteur());
            texteDate.setText(commentaire.obtenirDate());
            texteCorps.setText(commentaire.obtenirTexte());

            conteneurCommentaires.addView(vueItem);

            if (i < total - 1) {
                View ligne = new View(contexte);
                LinearLayout.LayoutParams parametres = new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        hauteurSeparateur
                );
                ligne.setLayoutParams(parametres);
                ligne.setBackgroundColor(couleurSeparateur);
                conteneurCommentaires.addView(ligne);
            }
        }
    }
}
