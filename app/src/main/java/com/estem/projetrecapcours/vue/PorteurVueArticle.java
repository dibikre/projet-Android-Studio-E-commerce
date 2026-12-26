package com.estem.projetrecapcours.vue;

import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.estem.projetrecapcours.R;
import com.google.android.material.card.MaterialCardView;

/**
 * Conserve les references des vues d'une carte produit dans le RecyclerView.
 */
public final class PorteurVueArticle extends RecyclerView.ViewHolder {

    final MaterialCardView carteArticle;
    final ImageButton boutonPartager;
    final ImageView imageArticle;
    final TextView texteTitre;
    final TextView textePrix;
    final View conteneurEtoiles;
    final ImageView[] etoiles;
    final View boutonLike;
    final ImageView iconeLike;
    final TextView texteCompteurLike;
    final View boutonDislike;
    final ImageView iconeDislike;
    final TextView texteCompteurDislike;
    final View boutonCommentaire;
    final TextView texteCompteurCommentaire;

    public PorteurVueArticle(@NonNull View vueRacine) {
        super(vueRacine);
        this.carteArticle = vueRacine.findViewById(R.id.carte_article);
        this.boutonPartager = vueRacine.findViewById(R.id.bouton_partager_carte);
        this.imageArticle = vueRacine.findViewById(R.id.image_article);
        this.texteTitre = vueRacine.findViewById(R.id.texte_titre_article);
        this.textePrix = vueRacine.findViewById(R.id.texte_prix_article);
        this.conteneurEtoiles = vueRacine.findViewById(R.id.conteneur_etoiles_carte);
        this.etoiles = new ImageView[]{
                vueRacine.findViewById(R.id.etoile_1),
                vueRacine.findViewById(R.id.etoile_2),
                vueRacine.findViewById(R.id.etoile_3),
                vueRacine.findViewById(R.id.etoile_4),
                vueRacine.findViewById(R.id.etoile_5)
        };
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
