package com.example.voitureapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * Ecran principal : liste des voitures (READ), recherche multi-champs, filtres
 * (favoris + marque), tri configurable, tableau de bord, mode selection multiple
 * (favoris / suppression groupee) et acces a l'ajout / detail / statistiques / parametres.
 */
public class MainActivity extends AppCompatActivity implements VoitureAdapter.OnVoitureActionListener {

    public static final String EXTRA_ID = "extra_id";

    private DatabaseHelper dbHelper;
    private Prefs prefs;
    private VoitureAdapter adapter;
    private RecyclerView recyclerView;
    private TextView emptyView;
    private TextView txtStats;
    private EditText editSearch;
    private SwipeRefreshLayout swipeRefresh;
    private ChipGroup chipGroupMarques;
    private View selectionBar;
    private TextView txtSelectionCount;

    private DatabaseHelper.SortOrder currentSort;
    private boolean favorisSeulement = false;
    private String marqueFiltre = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);
        prefs = new Prefs(this);
        currentSort = prefs.getDefaultSort();

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);
        txtStats = findViewById(R.id.txtStats);
        editSearch = findViewById(R.id.editSearch);
        swipeRefresh = findViewById(R.id.swipeRefresh);
        chipGroupMarques = findViewById(R.id.chipGroupMarques);
        selectionBar = findViewById(R.id.selectionBar);
        txtSelectionCount = findViewById(R.id.txtSelectionCount);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        Chip chipToutes = findViewById(R.id.chipToutes);
        Chip chipFavoris = findViewById(R.id.chipFavoris);
        ImageButton btnStats = findViewById(R.id.btnStats);
        ImageButton btnFermerSelection = findViewById(R.id.btnFermerSelection);
        MaterialButton btnSelectionFavoris = findViewById(R.id.btnSelectionFavoris);
        MaterialButton btnSelectionSupprimer = findViewById(R.id.btnSelectionSupprimer);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new VoitureAdapter(this);
        recyclerView.setAdapter(adapter);

        fabAdd.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, AddEditVoitureActivity.class)));
        btnStats.setOnClickListener(v -> startActivity(new Intent(MainActivity.this, StatsActivity.class)));

        swipeRefresh.setOnRefreshListener(() -> {
            chargerListe();
            swipeRefresh.setRefreshing(false);
        });

        editSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                chargerListe();
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });

        chipToutes.setOnClickListener(v -> {
            favorisSeulement = false;
            chargerListe();
        });
        chipFavoris.setOnClickListener(v -> {
            favorisSeulement = true;
            chargerListe();
        });

        btnFermerSelection.setOnClickListener(v -> quitterModeSelection());
        btnSelectionFavoris.setOnClickListener(v -> {
            List<Integer> ids = adapter.getSelectedIds();
            dbHelper.marquerFavorisGroupe(ids, true);
            Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
            quitterModeSelection();
        });
        btnSelectionSupprimer.setOnClickListener(v -> confirmerSuppressionGroupee());

        activerSwipeToDelete();
        chargerMarques();
    }

    @Override
    protected void onResume() {
        super.onResume();
        chargerMarques();
        chargerListe();
    }

    @Override
    public void onBackPressed() {
        if (adapter.isSelectionMode()) {
            quitterModeSelection();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.tri_nom) {
            currentSort = DatabaseHelper.SortOrder.NOM_ASC;
            chargerListe();
            return true;
        } else if (id == R.id.tri_recent) {
            currentSort = DatabaseHelper.SortOrder.RECENT;
            chargerListe();
            return true;
        } else if (id == R.id.tri_prix_asc) {
            currentSort = DatabaseHelper.SortOrder.PRIX_ASC;
            chargerListe();
            return true;
        } else if (id == R.id.tri_prix_desc) {
            currentSort = DatabaseHelper.SortOrder.PRIX_DESC;
            chargerListe();
            return true;
        } else if (id == R.id.tri_favoris) {
            currentSort = DatabaseHelper.SortOrder.FAVORIS_DABORD;
            chargerListe();
            return true;
        } else if (id == R.id.menu_stats) {
            startActivity(new Intent(this, StatsActivity.class));
            return true;
        } else if (id == R.id.menu_parametres) {
            startActivity(new Intent(this, SettingsActivity.class));
            return true;
        } else if (id == R.id.menu_apropos) {
            afficherAPropos();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void afficherAPropos() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.menu_apropos)
                .setMessage(R.string.apropos_text)
                .setPositiveButton(android.R.string.ok, null)
                .show();
    }

    /** Construit dynamiquement les chips de filtre par marque a partir des marques presentes en base */
    private void chargerMarques() {
        String marqueSelectionneeAvant = marqueFiltre;
        chipGroupMarques.removeAllViews();

        Chip chipToutesMarques = new Chip(this);
        chipToutesMarques.setText(getString(R.string.chip_toutes_marques));
        chipToutesMarques.setCheckable(true);
        chipToutesMarques.setChecked(marqueSelectionneeAvant == null);
        chipToutesMarques.setOnClickListener(v -> {
            marqueFiltre = null;
            chargerListe();
        });
        chipGroupMarques.addView(chipToutesMarques);

        List<String> marques = dbHelper.listerMarquesDistinctes();
        for (String marque : marques) {
            Chip chip = new Chip(this);
            chip.setText(marque);
            chip.setCheckable(true);
            chip.setChecked(marque.equals(marqueSelectionneeAvant));
            chip.setOnClickListener(v -> {
                marqueFiltre = marque;
                chargerListe();
            });
            chipGroupMarques.addView(chip);
        }
    }

    /** Recharge la liste selon la recherche, les filtres et le tri en cours, et met a jour le tableau de bord */
    private void chargerListe() {
        String texte = editSearch.getText().toString();
        List<Voiture> voitures = dbHelper.lister(texte, currentSort, favorisSeulement, marqueFiltre);
        adapter.setVoitures(voitures);

        boolean vide = voitures.isEmpty();
        emptyView.setVisibility(vide ? View.VISIBLE : View.GONE);
        recyclerView.setVisibility(vide ? View.GONE : View.VISIBLE);

        if (favorisSeulement && vide) {
            emptyView.setText(R.string.empty_favoris);
        } else if (texte != null && !texte.trim().isEmpty()) {
            emptyView.setText(R.string.empty_search);
        } else {
            emptyView.setText(R.string.empty_list);
        }

        int total = dbHelper.compterTout();
        double valeur = dbHelper.sommePrix();
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.FRANCE);
        txtStats.setText(getString(R.string.stats_summary, total, nf.format(valeur) + " Ar"));
    }

    /** Active le glisser pour supprimer avec restauration possible via Snackbar */
    private void activerSwipeToDelete() {
        ItemTouchHelper.SimpleCallback callback = new ItemTouchHelper.SimpleCallback(
                0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(@NonNull RecyclerView rv, @NonNull RecyclerView.ViewHolder vh, @NonNull RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public int getSwipeDirs(@NonNull RecyclerView recyclerView, @NonNull RecyclerView.ViewHolder viewHolder) {
                return adapter.isSelectionMode() ? 0 : super.getSwipeDirs(recyclerView, viewHolder);
            }

            @Override
            public void onSwiped(@NonNull RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getBindingAdapterPosition();
                Voiture supprimee = adapter.getVoitureAt(position);
                dbHelper.supprimer(supprimee.getIdvoit());
                chargerListe();

                Snackbar.make(recyclerView, R.string.msg_deleted, Snackbar.LENGTH_LONG)
                        .setAction(R.string.undo, v -> {
                            dbHelper.restaurer(supprimee);
                            chargerListe();
                            Toast.makeText(MainActivity.this, R.string.msg_restored, Toast.LENGTH_SHORT).show();
                        })
                        .show();
            }
        };
        new ItemTouchHelper(callback).attachToRecyclerView(recyclerView);
    }

    private void entrerModeSelection(Voiture depart) {
        adapter.setSelectionMode(true);
        adapter.toggleSelection(depart.getIdvoit());
        mettreAJourBarreSelection();
    }

    private void quitterModeSelection() {
        adapter.setSelectionMode(false);
        mettreAJourBarreSelection();
    }

    private void mettreAJourBarreSelection() {
        int count = adapter.getSelectionCount();
        if (adapter.isSelectionMode() && count > 0) {
            selectionBar.setVisibility(View.VISIBLE);
            txtSelectionCount.setText(getString(R.string.selection_count, count));
        } else if (adapter.isSelectionMode()) {
            // aucune selection restante : on sort automatiquement du mode
            quitterModeSelection();
        } else {
            selectionBar.setVisibility(View.GONE);
        }
    }

    private void confirmerSuppressionGroupee() {
        int count = adapter.getSelectionCount();
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_multi, count))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    dbHelper.supprimerGroupe(adapter.getSelectedIds());
                    Toast.makeText(this, getString(R.string.msg_deleted_multi, count), Toast.LENGTH_SHORT).show();
                    quitterModeSelection();
                    chargerListe();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onClick(Voiture voiture) {
        Intent intent = new Intent(this, DetailVoitureActivity.class);
        intent.putExtra(EXTRA_ID, voiture.getIdvoit());
        startActivity(intent);
    }

    @Override
    public void onEdit(Voiture voiture) {
        Intent intent = new Intent(this, AddEditVoitureActivity.class);
        intent.putExtra(EXTRA_ID, voiture.getIdvoit());
        startActivity(intent);
    }

    @Override
    public void onDelete(Voiture voiture) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_msg, voiture.getTitreComplet()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    dbHelper.supprimer(voiture.getIdvoit());
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    chargerListe();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    @Override
    public void onToggleFavori(Voiture voiture) {
        dbHelper.basculerFavori(voiture.getIdvoit(), !voiture.isFavori());
        chargerListe();
    }

    @Override
    public void onLongClick(Voiture voiture) {
        if (!adapter.isSelectionMode()) {
            entrerModeSelection(voiture);
        }
    }

    @Override
    public void onSelectionToggled(Voiture voiture) {
        adapter.toggleSelection(voiture.getIdvoit());
        mettreAJourBarreSelection();
    }
}
