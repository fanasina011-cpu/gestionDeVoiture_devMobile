package com.example.voitureapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Ecran de parametrage de l'application :
 * - Theme (clair / sombre / systeme), applique immediatement.
 * - Tri par defaut applique a l'ouverture de la liste.
 * - Export / import CSV (sauvegarde et restauration des donnees).
 * - Effacement complet des donnees (table VOITURE).
 * - Section a propos.
 */
public class SettingsActivity extends AppCompatActivity {

    private Prefs prefs;
    private DatabaseHelper dbHelper;
    private RadioGroup radioTheme;
    private AutoCompleteTextView editTri;

    private final String[] libellesTri = {
            "Nom (A → Z)", "Plus récentes", "Prix croissant", "Prix décroissant", "Favoris d'abord"
    };

    private final ActivityResultLauncher<String> importLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::importerDepuisUri);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        prefs = new Prefs(this);
        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        radioTheme = findViewById(R.id.radioTheme);
        editTri = findViewById(R.id.editTri);
        MaterialButton btnClearData = findViewById(R.id.btnClearData);
        MaterialButton btnExportCsv = findViewById(R.id.btnExportCsv);
        MaterialButton btnImportCsv = findViewById(R.id.btnImportCsv);

        ArrayAdapter<String> adapterTri = new ArrayAdapter<>(
                this, android.R.layout.simple_dropdown_item_1line, libellesTri);
        editTri.setAdapter(adapterTri);
        editTri.setText(libellesTri[prefs.getDefaultSort().ordinal()], false);
        editTri.setOnItemClickListener((parent, view, position, id) ->
                prefs.setDefaultSort(DatabaseHelper.SortOrder.values()[position]));

        switch (prefs.getTheme()) {
            case Prefs.THEME_LIGHT:
                radioTheme.check(R.id.radioClair);
                break;
            case Prefs.THEME_DARK:
                radioTheme.check(R.id.radioSombre);
                break;
            default:
                radioTheme.check(R.id.radioSysteme);
                break;
        }

        radioTheme.setOnCheckedChangeListener((group, checkedId) -> {
            int theme;
            if (checkedId == R.id.radioClair) {
                theme = Prefs.THEME_LIGHT;
            } else if (checkedId == R.id.radioSombre) {
                theme = Prefs.THEME_DARK;
            } else {
                theme = Prefs.THEME_SYSTEM;
            }
            prefs.setTheme(theme);
            VoitureApplication.applyTheme(theme);
        });

        btnClearData.setOnClickListener(v -> confirmerEffacement());
        btnExportCsv.setOnClickListener(v -> exporterCsv());
        btnImportCsv.setOnClickListener(v -> importLauncher.launch("text/*"));
    }

    /** Genere le fichier CSV dans le cache de l'app puis ouvre la fenetre de partage systeme */
    private void exporterCsv() {
        List<Voiture> voitures = dbHelper.listerTout();
        if (voitures.isEmpty()) {
            Toast.makeText(this, R.string.msg_export_empty, Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            String csv = CsvHelper.exporter(voitures);
            String horodatage = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.FRANCE).format(new java.util.Date());
            File dossier = new File(getCacheDir(), "exports");
            if (!dossier.exists()) dossier.mkdirs();
            File fichier = new File(dossier, "voitures_" + horodatage + ".csv");

            try (OutputStream os = new FileOutputStream(fichier)) {
                os.write(csv.getBytes(StandardCharsets.UTF_8));
            }

            Uri uri = FileProvider.getUriForFile(this, "com.example.voitureapp.fileprovider", fichier);
            Intent intent = new Intent(Intent.ACTION_SEND);
            intent.setType("text/csv");
            intent.putExtra(Intent.EXTRA_STREAM, uri);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(intent, getString(R.string.btn_export_csv)));

            Toast.makeText(this, R.string.msg_export_success, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, R.string.msg_import_error, Toast.LENGTH_SHORT).show();
        }
    }

    /** Lit le fichier CSV choisi par l'utilisateur et reinsere chaque ligne valide en base */
    private void importerDepuisUri(Uri uri) {
        if (uri == null) return;
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            if (is == null) throw new IOException("Flux illisible");
            Scanner scanner = new Scanner(is, StandardCharsets.UTF_8.name()).useDelimiter("\\A");
            String contenu = scanner.hasNext() ? scanner.next() : "";

            List<Voiture> voitures = CsvHelper.importer(contenu);
            if (voitures.isEmpty()) {
                Toast.makeText(this, R.string.msg_import_error, Toast.LENGTH_SHORT).show();
                return;
            }
            for (Voiture v : voitures) {
                dbHelper.ajouter(v);
            }
            Toast.makeText(this, getString(R.string.msg_import_success, voitures.size()), Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            Toast.makeText(this, R.string.msg_import_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmerEffacement() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_clear_title)
                .setMessage(R.string.confirm_clear_msg)
                .setPositiveButton(R.string.btn_clear_data, (dialog, which) -> {
                    dbHelper.effacerTout();
                    Toast.makeText(this, R.string.msg_cleared, Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
