package com.estem.projetrecapcours.vue;

import android.content.Context;
import android.graphics.Typeface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;

import androidx.core.content.ContextCompat;

import com.estem.projetrecapcours.R;
import com.estem.projetrecapcours.contrats.EcouteurSelectionArticle;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits.EtatInteraction;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptateur ListView affichant chaque appareil dans une CardView avec zone d'interactions.
 * Responsabilite unique : lier les donnees produit, like, dislike, commentaire et animations.
 */
public final class AdaptateurListeArticles extends BaseAdapter {

    private final Context contexte;
    private final LayoutInflater gonfleur;
    private final EcouteurSelectionArticle ecouteurSelection;
    private final GestionnaireInteractionsProduits gestionnaireInteractions;
    private final View vueRacineAnimation;
    private final List<Article> articles;
    private final int couleurLikeActif;
    private final int couleurMarine;
    private final int couleurSecondaire;

    public AdaptateurListeArticles(
            Context contexte,
            GestionnaireInteractionsProduits gestionnaireInteractions,
            View vueRacineAnimation,
            EcouteurSelectionArticle ecouteurSelection
    ) {
        this.contexte = contexte;
        this.gonfleur = LayoutInflater.from(contexte);
        this.gestionnaireInteractions = gestionnaireInteractions;
        this.vueRacineAnimation = vueRacineAnimation;
        this.ecouteurSelection = ecouteurSelection;
        this.articles = new ArrayList<>();
        this.couleurLikeActif = ContextCompat.getColor(contexte, R.color.couleur_like_rouge);
        this.couleurMarine = ContextCompat.getColor(contexte, R.color.couleur_bleu_marine);
        this.couleurSecondaire = ContextCompat.getColor(contexte, R.color.couleur_texte_secondaire);
    }

    public void definirArticles(List<Article> nouveauxArticles) {
        this.articles.clear();
        if (nouveauxArticles != null) {
            this.articles.addAll(nouveauxArticles);
        }
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return articles.size();
    }

    @Override
    public Article getItem(int position) {
        return articles.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public boolean areAllItemsEnabled() {
        return false;
    }

    @Override
    public boolean isEnabled(int position) {
        return false;
    }

    @Override
    public View getView(int position, View vueConvertie, ViewGroup parent) {
        View vueLigne = vueConvertie;
        PorteurVueArticle porteur;

        if (vueLigne == null) {
            vueLigne = gonfleur.inflate(R.layout.element_carte_article, parent, false);
            porteur = new PorteurVueArticle(vueLigne);
            vueLigne.setTag(porteur);
        } else {
            porteur = (PorteurVueArticle) vueLigne.getTag();
        }

        final Article article = getItem(position);
        porteur.imageArticle.setImageResource(article.obtenirRessourceImage());
        porteur.texteTitre.setText(article.obtenirTitre());
        porteur.texteCaracteristique.setText(article.obtenirCaracteristiqueCourte());
        porteur.textePrix.setText(article.obtenirPrix());

        // Reinitialise toute transformation residue liee au recyclage de la ListView
        porteur.iconeLike.animate().cancel();
        porteur.iconeLike.setScaleX(1f);
        porteur.iconeLike.setScaleY(1f);
        porteur.iconeDislike.animate().cancel();
        porteur.iconeDislike.setScaleX(1f);
        porteur.iconeDislike.setScaleY(1f);
        porteur.iconeDislike.setRotation(0f);
        porteur.iconeDislike.setTranslationY(0f);

        afficherInteractions(porteur, gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant()));

        porteur.zoneContenu.setOnClickListener(vue -> {
            if (ecouteurSelection != null) {
                ecouteurSelection.surSelectionArticle(article);
            }
        });

        porteur.boutonLike.setOnClickListener(vue -> {
            boolean devientAime = gestionnaireInteractions.basculerLike(article.obtenirIdentifiant());
            afficherInteractions(porteur, gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant()));
            if (devientAime) {
                AnimateurParticulesAction.animerLike(porteur.iconeLike, vueRacineAnimation);
            }
        });

        porteur.boutonDislike.setOnClickListener(vue -> {
            boolean devientDesapprouve = gestionnaireInteractions.basculerDislike(article.obtenirIdentifiant());
            afficherInteractions(porteur, gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant()));
            if (devientDesapprouve) {
                AnimateurParticulesAction.animerDislike(porteur.iconeDislike, vueRacineAnimation);
            }
        });

        porteur.boutonCommentaire.setOnClickListener(vue ->
                DialogueCommentaire.afficher(
                        contexte,
                        article,
                        gestionnaireInteractions,
                        () -> afficherInteractions(
                                porteur,
                                gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant())
                        )
                )
        );

        return vueLigne;
    }

    private void afficherInteractions(PorteurVueArticle porteur, EtatInteraction etat) {
        porteur.iconeLike.setImageResource(
                etat.estAime() ? R.drawable.icone_coeur_ballon_rouge : R.drawable.icone_coeur_ballon_blanc
        );
        porteur.texteCompteurLike.setText(String.valueOf(etat.obtenirNombreLikes()));
        porteur.texteCompteurLike.setTextColor(etat.estAime() ? couleurLikeActif : couleurSecondaire);

        porteur.iconeDislike.setImageResource(
                etat.estDesapprouve() ? R.drawable.icone_pouce_bas_actif : R.drawable.icone_pouce_bas
        );
        porteur.texteCompteurDislike.setText(String.valueOf(etat.obtenirNombreDislikes()));
        porteur.texteCompteurDislike.setTextColor(etat.estDesapprouve() ? couleurMarine : couleurSecondaire);
        porteur.texteCompteurDislike.setTypeface(null, etat.estDesapprouve() ? Typeface.BOLD : Typeface.NORMAL);

        porteur.texteCompteurCommentaire.setText(String.valueOf(etat.obtenirNombreCommentaires()));
    }
}
