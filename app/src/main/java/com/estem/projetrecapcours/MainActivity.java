package com.estem.projetrecapcours;

import android.graphics.Typeface;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.inputmethod.EditorInfo;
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

import com.estem.projetrecapcours.controleur.ControleurAccueil;
import com.estem.projetrecapcours.controleur.ControleurAccueil.EcouteurEtatListe;
import com.estem.projetrecapcours.controleur.ControleurAccueil.ModeTri;
import com.estem.projetrecapcours.services.FournisseurArticlesMicromagma;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.estem.projetrecapcours.vue.AdaptateurListeArticles;
import com.estem.projetrecapcours.vue.DecorateurGrilleArticles;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

/**
 * Ecran principal en grille alimente en direct par l'API MicroMagma.
 */
public class MainActivity extends AppCompatActivity implements EcouteurEtatListe {

    private static final long DELAI_DEBOUNCE_RECHERCHE_MS = 400L;

    private ControleurAccueil controleurAccueil;
    private RecyclerView grilleArticles;
    private ProgressBar indicateurChargement;
    private TextView texteAucunResultat;
    private View conteneurErreur;
    private TextView texteTitreEntete;
    private TextView texteTriActif;
    private EditText champRecherche;
    private final Handler gestionnaireRecherche = new Handler(Looper.getMainLooper());
    private Runnable tacheRechercheEnAttente;
    private boolean ignorerProchaineRecherche;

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
        texteTitreEntete = findViewById(R.id.texte_titre_entete);
        texteTriActif = findViewById(R.id.texte_tri_actif);
        champRecherche = findViewById(R.id.champ_recherche);

        controleurAccueil = creerControleurAccueil();
        configurerBarreSuperieure();
        configurerRecherche();
        configurerFiltre();
        configurerTri();

        findViewById(R.id.bouton_reessayer).setOnClickListener(vue -> controleurAccueil.chargerArticles(this));
        controleurAccueil.chargerArticles(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (controleurAccueil != null && grilleArticles.getAdapter() != null) {
            grilleArticles.getAdapter().notifyDataSetChanged();
        }
    }

    @Override
    protected void onDestroy() {
        if (tacheRechercheEnAttente != null) {
            gestionnaireRecherche.removeCallbacks(tacheRechercheEnAttente);
        }
        super.onDestroy();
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
        FournisseurArticlesMicromagma sourceMicromagma = FournisseurArticlesMicromagma.obtenirInstance();
        GestionnaireInteractionsProduits gestionnaireInteractions =
                GestionnaireInteractionsProduits.obtenirInstance(this);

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

        return new ControleurAccueil(this, sourceMicromagma, adaptateur);
    }

    private void configurerBarreSuperieure() {
        View.OnClickListener bientotDisponible = vue ->
                Toast.makeText(this, R.string.bientot_disponible, Toast.LENGTH_SHORT).show();

        findViewById(R.id.bouton_menu).setOnClickListener(bientotDisponible);
        findViewById(R.id.bouton_panier).setOnClickListener(bientotDisponible);
        findViewById(R.id.bouton_avatar).setOnClickListener(bientotDisponible);
    }

    private void configurerRecherche() {
        ImageButton boutonEffacer = findViewById(R.id.bouton_effacer_recherche);

        boutonEffacer.setOnClickListener(vue -> {
            if (tacheRechercheEnAttente != null) {
                gestionnaireRecherche.removeCallbacks(tacheRechercheEnAttente);
            }
            if (!champRecherche.getText().toString().isEmpty()) {
                ignorerProchaineRecherche = true;
                champRecherche.setText("");
            }
            texteTitreEntete.setText(controleurAccueil.obtenirCategorieActive());
            controleurAccueil.definirRecherche("", this);
        });

        champRecherche.setOnEditorActionListener((vue, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                if (tacheRechercheEnAttente != null) {
                    gestionnaireRecherche.removeCallbacks(tacheRechercheEnAttente);
                }
                String requete = champRecherche.getText().toString().trim();
                texteTitreEntete.setText(requete.isEmpty() ? controleurAccueil.obtenirCategorieActive() : requete);
                controleurAccueil.definirRecherche(requete, this);
                return true;
            }
            return false;
        });

        champRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Rien avant modification
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String requete = s != null ? s.toString() : "";
                boutonEffacer.setVisibility(requete.isEmpty() ? View.GONE : View.VISIBLE);

                if (ignorerProchaineRecherche) {
                    ignorerProchaineRecherche = false;
                    return;
                }
                if (tacheRechercheEnAttente != null) {
                    gestionnaireRecherche.removeCallbacks(tacheRechercheEnAttente);
                }
                tacheRechercheEnAttente = () -> {
                    String propre = requete.trim();
                    texteTitreEntete.setText(propre.isEmpty() ? controleurAccueil.obtenirCategorieActive() : propre);
                    controleurAccueil.definirRecherche(propre, MainActivity.this);
                };
                gestionnaireRecherche.postDelayed(tacheRechercheEnAttente, DELAI_DEBOUNCE_RECHERCHE_MS);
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

        List<String> categories = controleurAccueil.obtenirCategoriesDisponibles();
        for (String categorie : categories) {
            ajouterOptionCategorie(conteneur, feuille, categorie);
        }

        feuille.setContentView(vueFeuille);
        feuille.show();
    }

    private void ajouterOptionCategorie(
            LinearLayout conteneur,
            BottomSheetDialog feuille,
            String categorie
    ) {
        View ligne = LayoutInflater.from(this).inflate(R.layout.element_categorie_filtre, conteneur, false);
        TextView texteNom = ligne.findViewById(R.id.texte_nom_categorie);
        ImageView iconeCoche = ligne.findViewById(R.id.icone_categorie_selectionnee);

        boolean estActive = categorie.equals(controleurAccueil.obtenirCategorieActive());
        texteNom.setText(categorie);
        texteNom.setTextColor(ContextCompat.getColor(
                this,
                estActive ? R.color.accent : R.color.texte_principal
        ));
        texteNom.setTypeface(Typeface.create(estActive ? "sans-serif-medium" : "sans-serif", Typeface.NORMAL));
        iconeCoche.setVisibility(estActive ? View.VISIBLE : View.GONE);

        ligne.setOnClickListener(vue -> {
            if (tacheRechercheEnAttente != null) {
                gestionnaireRecherche.removeCallbacks(tacheRechercheEnAttente);
            }
            if (!champRecherche.getText().toString().isEmpty()) {
                ignorerProchaineRecherche = true;
                champRecherche.setText("");
            }
            texteTitreEntete.setText(categorie);
            controleurAccueil.definirCategorie(categorie, this);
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
                        surResultats(controleurAccueil.definirModeTri(ModeTri.PRIX_CROISSANT));
                        return true;
                    case 2:
                        texteTriActif.setText(R.string.tri_prix_decroissant);
                        surResultats(controleurAccueil.definirModeTri(ModeTri.PRIX_DECROISSANT));
                        return true;
                    case 3:
                        texteTriActif.setText(R.string.tri_mieux_notes);
                        surResultats(controleurAccueil.definirModeTri(ModeTri.MIEUX_NOTES));
                        return true;
                    default:
                        return false;
                }
            });
            menu.show();
        });
    }

    @Override
    public void surChargement() {
        indicateurChargement.setVisibility(View.VISIBLE);
        grilleArticles.setVisibility(View.GONE);
        texteAucunResultat.setVisibility(View.GONE);
        conteneurErreur.setVisibility(View.GONE);
    }

    @Override
    public void surResultats(int nombreResultats) {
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

    @Override
    public void surErreur() {
        indicateurChargement.setVisibility(View.GONE);
        grilleArticles.setVisibility(View.GONE);
        texteAucunResultat.setVisibility(View.GONE);
        conteneurErreur.setVisibility(View.VISIBLE);
    }
}