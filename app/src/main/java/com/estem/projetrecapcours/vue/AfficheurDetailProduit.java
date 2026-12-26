package com.estem.projetrecapcours.vue;

import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;

import com.estem.projetrecapcours.R;
import com.estem.projetrecapcours.modele.Article;

/**
 * Remplit les informations textuelles et visuelles de la fiche detaillee du produit.
 * Responsabilite unique : afficher les donnees d'un produit sous la video.
 */
public final class AfficheurDetailProduit {

    private final ImageView imageProduit;
    private final TextView texteTitre;
    private final TextView textePrix;
    private final TextView texteDate;
    private final TextView texteDescription;
    private final TextView texteCategorie;
    private final TextView texteMarque;
    private final TextView textePuissance;
    private final TextView texteCapacite;
    private final TextView texteGarantie;

    public AfficheurDetailProduit(View vueRacine) {
        this.imageProduit = vueRacine.findViewById(R.id.image_detail_produit);
        this.texteTitre = vueRacine.findViewById(R.id.texte_titre_detail);
        this.textePrix = vueRacine.findViewById(R.id.texte_prix_detail);
        this.texteDate = vueRacine.findViewById(R.id.texte_date_detail);
        this.texteDescription = vueRacine.findViewById(R.id.texte_description_detail);
        this.texteCategorie = vueRacine.findViewById(R.id.texte_categorie_detail);
        this.texteMarque = vueRacine.findViewById(R.id.texte_marque_detail);
        this.textePuissance = vueRacine.findViewById(R.id.texte_puissance_detail);
        this.texteCapacite = vueRacine.findViewById(R.id.texte_capacite_detail);
        this.texteGarantie = vueRacine.findViewById(R.id.texte_garantie_detail);
    }

    public void afficher(Article article) {
        imageProduit.setImageResource(article.obtenirRessourceImage());
        texteTitre.setText(article.obtenirTitre());
        textePrix.setText(article.obtenirPrix());
        texteDate.setText(article.obtenirDatePublication());
        texteDescription.setText(article.obtenirDescription());
        texteCategorie.setText(article.obtenirCategorie());
        texteMarque.setText(article.obtenirMarque());
        textePuissance.setText(article.obtenirPuissance());
        texteCapacite.setText(article.obtenirCapacite());
        texteGarantie.setText(article.obtenirGarantie());
    }
}
