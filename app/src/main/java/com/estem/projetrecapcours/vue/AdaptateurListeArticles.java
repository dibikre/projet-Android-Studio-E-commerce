package com.estem.projetrecapcours.vue;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.estem.projetrecapcours.R;
import com.estem.projetrecapcours.contrats.EcouteurSelectionArticle;
import com.estem.projetrecapcours.modele.Article;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits.EtatInteraction;

import java.util.ArrayList;
import java.util.List;

/**
 * Adaptateur RecyclerView affichant les produits reels de l'API MicroMagma avec Glide,
 * partage, notes reelles (masquees si absentes) et interactions utilisateur persistees.
 */
public final class AdaptateurListeArticles extends RecyclerView.Adapter<PorteurVueArticle> {

    private final Context contexte;
    private final LayoutInflater gonfleur;
    private final EcouteurSelectionArticle ecouteurSelection;
    private final GestionnaireInteractionsProduits gestionnaireInteractions;
    private final List<Article> articles;
    private final int couleurCoeur;
    private final int couleurTextePrincipal;
    private final int couleurTexteSecondaire;

    public AdaptateurListeArticles(
            Context contexte,
            GestionnaireInteractionsProduits gestionnaireInteractions,
            EcouteurSelectionArticle ecouteurSelection
    ) {
        this.contexte = contexte;
        this.gonfleur = LayoutInflater.from(contexte);
        this.gestionnaireInteractions = gestionnaireInteractions;
        this.ecouteurSelection = ecouteurSelection;
        this.articles = new ArrayList<>();
        this.couleurCoeur = ContextCompat.getColor(contexte, R.color.coeur);
        this.couleurTextePrincipal = ContextCompat.getColor(contexte, R.color.texte_principal);
        this.couleurTexteSecondaire = ContextCompat.getColor(contexte, R.color.texte_secondaire);
    }

    public void definirArticles(List<Article> nouveauxArticles) {
        this.articles.clear();
        if (nouveauxArticles != null) {
            this.articles.addAll(nouveauxArticles);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public PorteurVueArticle onCreateViewHolder(@NonNull ViewGroup parent, int typeVue) {
        View vue = gonfleur.inflate(R.layout.element_carte_article, parent, false);
        return new PorteurVueArticle(vue);
    }

    @Override
    public void onBindViewHolder(@NonNull PorteurVueArticle porteur, int position) {
        final Article article = articles.get(position);
        porteur.texteTitre.setText(article.obtenirTitre());
        porteur.textePrix.setText(article.obtenirPrix());

        Glide.with(porteur.imageArticle)
                .load(article.obtenirUrlImage())
                .fitCenter()
                .into(porteur.imageArticle);

        AnimateurParticulesAction.reinitialiser(porteur.iconeLike, porteur.iconeDislike);
        afficherInteractions(porteur, article, gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant()));

        porteur.carteArticle.setOnClickListener(vue -> {
            if (ecouteurSelection != null) {
                ecouteurSelection.surSelectionArticle(article);
            }
        });

        porteur.boutonPartager.setOnClickListener(vue -> PartageProduit.partager(contexte, article));

        porteur.boutonLike.setOnClickListener(vue -> {
            boolean devientAime = gestionnaireInteractions.basculerLike(article.obtenirIdentifiant());
            afficherInteractions(porteur, article, gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant()));
            if (devientAime) {
                AnimateurParticulesAction.animerLike(porteur.iconeLike);
            }
        });

        porteur.boutonDislike.setOnClickListener(vue -> {
            boolean devientDesapprouve = gestionnaireInteractions.basculerDislike(article.obtenirIdentifiant());
            afficherInteractions(porteur, article, gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant()));
            if (devientDesapprouve) {
                AnimateurParticulesAction.animerDislike(porteur.iconeDislike);
            }
        });

        porteur.boutonCommentaire.setOnClickListener(vue ->
                DialogueCommentaire.afficher(
                        contexte,
                        article,
                        gestionnaireInteractions,
                        () -> afficherInteractions(
                                porteur,
                                article,
                                gestionnaireInteractions.obtenirEtat(article.obtenirIdentifiant())
                        )
                )
        );
    }

    @Override
    public int getItemCount() {
        return articles.size();
    }

    private void afficherInteractions(PorteurVueArticle porteur, Article article, EtatInteraction etat) {
        porteur.iconeLike.setImageResource(
                etat.estAime() ? R.drawable.icone_coeur_rempli : R.drawable.icone_coeur_contour
        );
        porteur.texteCompteurLike.setText(String.valueOf(etat.obtenirNombreLikes()));
        porteur.texteCompteurLike.setTextColor(etat.estAime() ? couleurCoeur : couleurTexteSecondaire);

        porteur.iconeDislike.setImageResource(
                etat.estDesapprouve() ? R.drawable.icone_pouce_bas_actif : R.drawable.icone_pouce_bas
        );
        porteur.texteCompteurDislike.setText(String.valueOf(etat.obtenirNombreDislikes()));
        porteur.texteCompteurDislike.setTextColor(
                etat.estDesapprouve() ? couleurTextePrincipal : couleurTexteSecondaire
        );

        int totalCommentaires = article.obtenirNombreAvis() + etat.obtenirNombreCommentaires();
        porteur.texteCompteurCommentaire.setText(String.valueOf(totalCommentaires));
        AfficheurEtoiles.afficher(porteur.conteneurEtoiles, porteur.etoiles, article.obtenirNoteMoyenne());
    }
}
