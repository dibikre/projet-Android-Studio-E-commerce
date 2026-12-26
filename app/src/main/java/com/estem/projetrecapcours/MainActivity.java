package com.estem.projetrecapcours;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.estem.projetrecapcours.contrats.FormateurDate;
import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.controleur.ControleurAccueil;
import com.estem.projetrecapcours.controleur.ControleurAccueil.ModeTri;
import com.estem.projetrecapcours.services.FormateurDateFrancais;
import com.estem.projetrecapcours.services.FournisseurArticlesSimules;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.estem.projetrecapcours.vue.AdaptateurListeArticles;
import com.estem.projetrecapcours.vue.DecorateurGrilleArticles;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

/**
 * Ecran principal en grille (2 colonnes mobile, 3 tablette) conforme a DESIGN.md.
 */
public class MainActivity extends AppCompatActivity {

    private ControleurAccueil controleurAccueil;
    private RecyclerView grilleArticles;
    private ProgressBar indicateurChargement;
    private TextView texteAucunResultat;
    private View conteneurErreur;
    private TextView texteTriActif;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        appliquerMargesSysteme();

        grilleArticles = findViewById(R.id.grille_articles);
        indicateurChargement = findViewById(R.id.indicateur_chargement);
        texteAucunResultat = findViewById(R.id.texte_aucun_resultat);
        conteneurErreur = findViewById(R.id.conteneur_erreur);
        texteTriActif = findViewById(R.id.texte_tri_actif);

        controleurAccueil = creerControleurAccueil();
        configurerBarreSuperieure();
        configurerRecherche();
        configurerFiltre();
        configurerTri();

        findViewById(R.id.bouton_reessayer).setOnClickListener(vue -> chargerCatalogue());
        chargerCatalogue();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (controleurAccueil != null && grilleArticles.getAdapter() != null) {
            afficherResultats(controleurAccueil.actualiserAffichage());
        }
    }

    private void appliquerMargesSysteme() {
        View vueRacine = findViewById(R.id.main);
        ViewCompat.setOnApplyWindowInsetsListener(vueRacine, (vue, marges) -> {
            Insets barresSysteme = marges.getInsets(WindowInsetsCompat.Type.systemBars());
            vue.setPadding(
                    barresSysteme.left,
                    barresSysteme.top,
                    barresSysteme.right,
                    barresSysteme.bottom
            );
            return marges;
        });
    }

    private ControleurAccueil creerControleurAccueil() {
        FormateurDate formateurDate = new FormateurDateFrancais(getString(R.string.date_inconnue));
        SourceArticles sourceArticles = new FournisseurArticlesSimules(formateurDate);
        GestionnaireInteractionsProduits gestionnaireInteractions =
                GestionnaireInteractionsProduits.obtenirInstance();

        AdaptateurListeArticles adaptateur = new AdaptateurListeArticles(
                this,
                gestionnaireInteractions,
                article -> {
                    if (controleurAccueil != null) {
                        controleurAccueil.ouvrirDetailProduit(article);
                    }
                }
        );

        int colonnes = getResources().getInteger(R.integer.colonnes_grille);
        int espaceCartes = getResources().getDimensionPixelSize(R.dimen.espace_cartes);
        int margeEcran = getResources().getDimensionPixelSize(R.dimen.marge_ecran);

        grilleArticles.setLayoutManager(new GridLayoutManager(this, colonnes));
        grilleArticles.setHasFixedSize(true);
        grilleArticles.addItemDecoration(new DecorateurGrilleArticles(colonnes, espaceCartes, margeEcran));
        grilleArticles.setAdapter(adaptateur);

        return new ControleurAccueil(this, sourceArticles, adaptateur, gestionnaireInteractions);
    }

    private void chargerCatalogue() {
        afficherChargement();
        try {
            int nombreResultats = controleurAccueil.chargerArticles();
            afficherResultats(nombreResultats);
        } catch (RuntimeException exception) {
            afficherErreur();
        }
    }

    private void configurerBarreSuperieure() {
        View.OnClickListener bientotDisponible = vue ->
                Toast.makeText(this, R.string.bientot_disponible, Toast.LENGTH_SHORT).show();

        findViewById(R.id.bouton_menu).setOnClickListener(bientotDisponible);
        findViewById(R.id.bouton_panier).setOnClickListener(bientotDisponible);
        findViewById(R.id.bouton_avatar).setOnClickListener(bientotDisponible);
    }

    private void configurerRecherche() {
        EditText champRecherche = findViewById(R.id.champ_recherche);
        ImageButton boutonEffacer = findViewById(R.id.bouton_effacer_recherche);

        boutonEffacer.setOnClickListener(vue -> champRecherche.setText(""));

        champRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Rien avant modification
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String requete = s != null ? s.toString() : "";
                boutonEffacer.setVisibility(requete.isEmpty() ? View.GONE : View.VISIBLE);
                afficherResultats(controleurAccueil.definirRecherche(requete));
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Rien apres modification
            }
        });
    }

    private void configurerFiltre() {
        findViewById(R.id.bouton_filtre).setOnClickListener(vue -> afficherFeuilleFiltres());
    }

    private void afficherFeuilleFiltres() {
        BottomSheetDialog feuille = new BottomSheetDialog(
                this,
                R.style.Widget_ProjetRecapCours_BottomSheetDialog
        );
        View vueFeuille = LayoutInflater.from(this).inflate(R.layout.feuille_filtres, null);
        LinearLayout conteneur = vueFeuille.findViewById(R.id.conteneur_categories_filtre);

        ajouterOptionCategorie(conteneur, feuille, getString(R.string.filtre_tous), ControleurAccueil.FILTRE_TOUS);

        List<String> categories = controleurAccueil.obtenirCategoriesDisponibles();
        for (String categorie : categories) {
            ajouterOptionCategorie(conteneur, feuille, categorie, categorie);
        }

        feuille.setContentView(vueFeuille);
        feuille.show();
    }

    private void ajouterOptionCategorie(
            LinearLayout conteneur,
            BottomSheetDialog feuille,
            String libelle,
            String valeurCategorie
    ) {
        View ligne = LayoutInflater.from(this).inflate(R.layout.element_categorie_filtre, conteneur, false);
        TextView texteNom = ligne.findViewById(R.id.texte_nom_categorie);
        ImageView iconeCoche = ligne.findViewById(R.id.icone_categorie_selectionnee);

        boolean estActive = valeurCategorie.equals(controleurAccueil.obtenirCategorieActive());
        texteNom.setText(libelle);
        texteNom.setTextColor(ContextCompat.getColor(
                this,
                estActive ? R.color.accent : R.color.texte_principal
        ));
        texteNom.setTypeface(Typeface.create(estActive ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        iconeCoche.setVisibility(estActive ? View.VISIBLE : View.GONE);

        ligne.setOnClickListener(vue -> {
            afficherResultats(controleurAccueil.definirCategorie(valeurCategorie));
            feuille.dismiss();
        });

        conteneur.addView(ligne);
    }

    private void configurerTri() {
        View boutonTrier = findViewById(R.id.bouton_trier);
        boutonTrier.setOnClickListener(vue -> {
            PopupMenu menu = new PopupMenu(this, boutonTrier);
            menu.getMenu().add(0, 1, 0, R.string.tri_prix_croissant);
            menu.getMenu().add(0, 2, 1, R.string.tri_prix_decroissant);
            menu.getMenu().add(0, 3, 2, R.string.tri_mieux_notes);

            menu.setOnMenuItemClickListener(item -> {
                switch (item.getItemId()) {
                    case 1:
                        texteTriActif.setText(R.string.tri_prix_croissant);
                        afficherResultats(controleurAccueil.definirModeTri(ModeTri.PRIX_CROISSANT));
                        return true;
                    case 2:
                        texteTriActif.setText(R.string.tri_prix_decroissant);
                        afficherResultats(controleurAccueil.definirModeTri(ModeTri.PRIX_DECROISSANT));
                        return true;
                    case 3:
                        texteTriActif.setText(R.string.tri_mieux_notes);
                        afficherResultats(controleurAccueil.definirModeTri(ModeTri.MIEUX_NOTES));
                        return true;
                    default:
                        return false;
                }
            });
            menu.show();
        });
    }

    private void afficherChargement() {
        indicateurChargement.setVisibility(View.VISIBLE);
        grilleArticles.setVisibility(View.GONE);
        texteAucunResultat.setVisibility(View.GONE);
        conteneurErreur.setVisibility(View.GONE);
    }

    private void afficherResultats(int nombreResultats) {
        indicateurChargement.setVisibility(View.GONE);
        conteneurErreur.setVisibility(View.GONE);
        if (nombreResultats == 0) {
            grilleArticles.setVisibility(View.GONE);
            texteAucunResultat.setVisibility(View.VISIBLE);
        } else {
            texteAucunResultat.setVisibility(View.GONE);
            grilleArticles.setVisibility(View.VISIBLE);
        }
    }

    private void afficherErreur() {
        indicateurChargement.setVisibility(View.GONE);
        grilleArticles.setVisibility(View.GONE);
        texteAucunResultat.setVisibility(View.GONE);
        conteneurErreur.setVisibility(View.VISIBLE);
    }
}