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
import com.estem.projetrecapcours.modele.Article.Caracteristique;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits.Commentaire;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits.EtatInteraction;
import com.estem.projetrecapcours.services.ParseurMicromagma.AvisMicromagma;

import java.util.ArrayList;
import java.util.List;

/**
 * Remplit la fiche detaillee du produit avec les donnees de l'API MicroMagma
 * et masque tout element dont la donnee est absente (DESIGN.md).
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
    private final View titreSectionVideo;
    private final View carteVideoYoutube;
    private final View carteApercu;
    private final TextView texteDescription;
    private final View carteSpecifications;
    private final LinearLayout conteneurSpecifications;
    private final TextView texteTitreCommentaires;
    private final TextView texteAucunCommentaire;
    private final LinearLayout conteneurCommentaires;
    private final int couleurCoeur;
    private final int couleurTextePrincipal;
    private final int couleurTexteSecondaire;
    private final int couleurSeparateur;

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
        this.titreSectionVideo = vueRacine.findViewById(R.id.titre_section_video);
        this.carteVideoYoutube = vueRacine.findViewById(R.id.carte_video_youtube);
        this.carteApercu = vueRacine.findViewById(R.id.carte_apercu);
        this.texteDescription = vueRacine.findViewById(R.id.texte_description_detail);
        this.carteSpecifications = vueRacine.findViewById(R.id.carte_specifications);
        this.conteneurSpecifications = vueRacine.findViewById(R.id.conteneur_specifications_detail);
        this.texteTitreCommentaires = vueRacine.findViewById(R.id.texte_titre_commentaires_detail);
        this.texteAucunCommentaire = vueRacine.findViewById(R.id.texte_aucun_commentaire_detail);
        this.conteneurCommentaires = vueRacine.findViewById(R.id.conteneur_commentaires_detail);
        this.couleurCoeur = ContextCompat.getColor(contexte, R.color.coeur);
        this.couleurTextePrincipal = ContextCompat.getColor(contexte, R.color.texte_principal);
        this.couleurTexteSecondaire = ContextCompat.getColor(contexte, R.color.texte_secondaire);
        this.couleurSeparateur = ContextCompat.getColor(contexte, R.color.separateur);
    }

    public void afficher(Article article) {
        Glide.with(imageProduit)
                .load(article.obtenirUrlImage())
                .fitCenter()
                .into(imageProduit);

        texteTitre.setText(article.obtenirTitre());
        textePrix.setText(article.obtenirPrix());
        AfficheurEtoiles.afficher(conteneurEtoiles, etoiles, article.obtenirNoteMoyenne());

        boolean aVideo = !article.obtenirIdentifiantVideoYoutube().isEmpty();
        titreSectionVideo.setVisibility(aVideo ? View.VISIBLE : View.GONE);
        carteVideoYoutube.setVisibility(aVideo ? View.VISIBLE : View.GONE);

        String description = article.obtenirDescription().trim();
        if (description.isEmpty()) {
            carteApercu.setVisibility(View.GONE);
        } else {
            carteApercu.setVisibility(View.VISIBLE);
            texteDescription.setText(description);
        }

        afficherSpecifications(construireListeSpecs(article));
    }

    private List<Caracteristique> construireListeSpecs(Article article) {
        List<Caracteristique> specs = new ArrayList<>(article.obtenirCaracteristiques());
        if (specs.isEmpty()) {
            if (!article.obtenirCategorie().isEmpty()) {
                specs.add(new Caracteristique(contexte.getString(R.string.libelle_categorie), article.obtenirCategorie()));
            }
            if (!article.obtenirMarque().isEmpty()) {
                specs.add(new Caracteristique(contexte.getString(R.string.libelle_marque), article.obtenirMarque()));
            }
            if (!article.obtenirSku().isEmpty()) {
                specs.add(new Caracteristique("SKU", article.obtenirSku()));
            }
        }
        return specs;
    }

    private void afficherSpecifications(List<Caracteristique> specs) {
        conteneurSpecifications.removeAllViews();
        if (specs.isEmpty()) {
            carteSpecifications.setVisibility(View.GONE);
            return;
        }
        carteSpecifications.setVisibility(View.VISIBLE);
        LayoutInflater gonfleur = LayoutInflater.from(contexte);
        int hauteurSep = Math.max(1, Math.round(contexte.getResources().getDisplayMetrics().density));

        for (int i = 0; i < specs.size(); i++) {
            Caracteristique spec = specs.get(i);
            View ligne = gonfleur.inflate(R.layout.element_caracteristique, conteneurSpecifications, false);
            TextView libelle = ligne.findViewById(R.id.texte_libelle_spec);
            TextView valeur = ligne.findViewById(R.id.texte_valeur_spec);
            libelle.setText(spec.obtenirLibelle());
            valeur.setText(spec.obtenirValeur());
            conteneurSpecifications.addView(ligne);

            if (i < specs.size() - 1) {
                View sep = new View(contexte);
                sep.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        hauteurSep
                ));
                sep.setBackgroundColor(couleurSeparateur);
                conteneurSpecifications.addView(sep);
            }
        }
    }

    public void afficherInteractions(EtatInteraction etat, List<AvisMicromagma> avisMicromagma) {
        if (etat == null) {
            return;
        }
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

        afficherCommentaires(etat.obtenirCommentaires(), avisMicromagma);
    }

    private void afficherCommentaires(List<Commentaire> commentairesLocaux, List<AvisMicromagma> avisMicromagma) {
        conteneurCommentaires.removeAllViews();
        List<Commentaire> tous = new ArrayList<>();
        if (commentairesLocaux != null) {
            tous.addAll(commentairesLocaux);
        }
        if (avisMicromagma != null) {
            for (AvisMicromagma avis : avisMicromagma) {
                tous.add(new Commentaire(avis.auteur, avis.date, avis.texte));
            }
        }

        int total = tous.size();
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
        int hauteurSep = Math.max(1, Math.round(contexte.getResources().getDisplayMetrics().density));

        for (int i = 0; i < total; i++) {
            Commentaire commentaire = tous.get(i);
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
                View sep = new View(contexte);
                sep.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        hauteurSep
                ));
                sep.setBackgroundColor(couleurSeparateur);
                conteneurCommentaires.addView(sep);
            }
        }
    }
}
