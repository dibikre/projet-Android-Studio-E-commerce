package com.estem.projetrecapcours.vue;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.estem.projetrecapcours.R;

/**
 * Conserve les references des vues d'une carte produit (motif ViewHolder).
 * Responsabilite unique : eviter les appels repetes a findViewById lors du defilement.
 */
final class PorteurVueArticle {

    final View zoneContenu;
    final ImageView imageArticle;
    final TextView texteTitre;
    final TextView texteCaracteristique;
    final TextView textePrix;
    final View boutonLike;
    final ImageView iconeLike;
    final TextView texteCompteurLike;
    final View boutonDislike;
    final ImageView iconeDislike;
    final TextView texteCompteurDislike;
    final View boutonCommentaire;
    final TextView texteCompteurCommentaire;

    PorteurVueArticle(View vueRacine) {
        this.zoneContenu = vueRacine.findViewById(R.id.zone_contenu_article);
        this.imageArticle = vueRacine.findViewById(R.id.image_article);
        this.texteTitre = vueRacine.findViewById(R.id.texte_titre_article);
        this.texteCaracteristique = vueRacine.findViewById(R.id.texte_caracteristique_article);
        this.textePrix = vueRacine.findViewById(R.id.texte_prix_article);
        this.boutonLike = vueRacine.findViewById(R.id.bouton_like);
        this.iconeLike = vueRacine.findViewById(R.id.icone_like_article);
        this.texteCompteurLike = vueRacine.findViewById(R.id.texte_compteur_like);
        this.boutonDislike = vueRacine.findViewById(R.id.bouton_dislike);
        this.iconeDislike = vueRacine.findViewById(R.id.icone_dislike_article);
        this.texteCompteurDislike = vueRacine.findViewById(R.id.texte_compteur_dislike);
        this.boutonCommentaire = vueRacine.findViewById(R.id.bouton_commentaire);
        this.texteCompteurCommentaire = vueRacine.findViewById(R.id.texte_compteur_commentaire);
    }
}
