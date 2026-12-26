package com.estem.projetrecapcours;

import android.graphics.Typeface;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.estem.projetrecapcours.contrats.FormateurDate;
import com.estem.projetrecapcours.contrats.SourceArticles;
import com.estem.projetrecapcours.controleur.ControleurAccueil;
import com.estem.projetrecapcours.services.FormateurDateFrancais;
import com.estem.projetrecapcours.services.FournisseurArticlesSimules;
import com.estem.projetrecapcours.services.GestionnaireInteractionsProduits;
import com.estem.projetrecapcours.vue.AdaptateurListeArticles;

/**
 * Point d'entree de l'ecran d'accueil listant les 20 appareils avec recherche et filtres.
 * Responsabilite unique : assembler les dependances MVC et gerer les interactions d'ecran.
 */
public class MainActivity extends AppCompatActivity {

    private ControleurAccueil controleurAccueil;
    private TextView texteAucunResultat;
    private TextView[] pucesFiltres;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        appliquerMargesSysteme();

        texteAucunResultat = findViewById(R.id.texte_aucun_resultat);
        controleurAccueil = creerControleurAccueil();
        configurerRecherche();
        configurerFiltres();

        mettreAJourEtatVide(controleurAccueil.chargerArticles());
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
        GestionnaireInteractionsProduits gestionnaireInteractions = new GestionnaireInteractionsProduits();
        View vueRacine = findViewById(R.id.main);
        AdaptateurListeArticles adaptateur = new AdaptateurListeArticles(
                this,
                gestionnaireInteractions,
                vueRacine,
                article -> {
                    if (controleurAccueil != null) {
                        controleurAccueil.ouvrirDetailProduit(article);
                    }
                }
        );

        ListView listeArticles = findViewById(R.id.liste_articles);
        listeArticles.setAdapter(adaptateur);

        return new ControleurAccueil(this, sourceArticles, adaptateur);
    }

    private void configurerRecherche() {
        EditText champRecherche = findViewById(R.id.champ_recherche);
        ImageButton boutonEffacer = findViewById(R.id.bouton_effacer_recherche);

        boutonEffacer.setOnClickListener(vue -> champRecherche.setText(""));

        champRecherche.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
                // Rien a faire avant modification
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String requete = s != null ? s.toString() : "";
                boutonEffacer.setVisibility(requete.isEmpty() ? View.GONE : View.VISIBLE);
                mettreAJourEtatVide(controleurAccueil.definirRecherche(requete));
            }

            @Override
            public void afterTextChanged(Editable s) {
                // Rien a faire apres modification
            }
        });
    }

    private void configurerFiltres() {
        TextView filtreTous = findViewById(R.id.filtre_tous);
        TextView filtreSmartphones = findViewById(R.id.filtre_smartphones);
        TextView filtreClimatisation = findViewById(R.id.filtre_climatisation);
        TextView filtreRepassage = findViewById(R.id.filtre_repassage);

        pucesFiltres = new TextView[]{
                filtreTous,
                filtreSmartphones,
                filtreClimatisation,
                filtreRepassage
        };

        lierPuceFiltre(filtreTous, ControleurAccueil.FILTRE_TOUS);
        lierPuceFiltre(filtreSmartphones, FournisseurArticlesSimules.CATEGORIE_SMARTPHONES);
        lierPuceFiltre(filtreClimatisation, FournisseurArticlesSimules.CATEGORIE_CLIMATISATION);
        lierPuceFiltre(filtreRepassage, FournisseurArticlesSimules.CATEGORIE_REPASSAGE);
    }

    private void lierPuceFiltre(TextView puce, String categorie) {
        puce.setOnClickListener(vue -> {
            appliquerStyleFiltreActif(puce);
            mettreAJourEtatVide(controleurAccueil.definirCategorie(categorie));
        });
    }

    private void appliquerStyleFiltreActif(TextView puceActive) {
        int couleurBlanc = ContextCompat.getColor(this, R.color.couleur_surface);
        int couleurMarine = ContextCompat.getColor(this, R.color.couleur_bleu_marine);

        for (TextView puce : pucesFiltres) {
            boolean estActive = puce == puceActive;
            puce.setBackgroundResource(estActive ? R.drawable.fond_filtre_actif : R.drawable.fond_filtre_inactif);
            puce.setTextColor(estActive ? couleurBlanc : couleurMarine);
            puce.setTypeface(null, estActive ? Typeface.BOLD : Typeface.NORMAL);
        }
    }

    private void mettreAJourEtatVide(int nombreResultats) {
        texteAucunResultat.setVisibility(nombreResultats == 0 ? View.VISIBLE : View.GONE);
    }
}