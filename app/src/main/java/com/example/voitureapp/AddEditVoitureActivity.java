package com.example.voitureapp;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

/**
 * Ecran d'ajout / modification d'une voiture (CREATE et UPDATE), organise en
 * sections claires (Informations principales / Caracteristiques / Dates & suivi)
 * avec bouton d'enregistrement fixe et validation en temps reel des champs.
 */
public class AddEditVoitureActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private TextInputLayout layoutNom, layoutMarque, layoutPrix, layoutKm;
    private EditText editNom, editImmat, editPrix, editKm, editDate, editControle;
    private AutoCompleteTextView editMarque, editCouleur;
    private ChipGroup chipGroupCarburant;
    private ImageView imgPhoto;
    private ImageButton btnFavoriToggle;

    private Integer idEnCours = null; // null => ajout, sinon => modification
    private String photoUri = null;
    private boolean favori = false;

    private final ActivityResultLauncher<String> pickImageLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
                if (uri != null) {
                    try {
                        getContentResolver().takePersistableUriPermission(
                                uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    } catch (SecurityException ignored) {
                        // certains fournisseurs ne supportent pas la permission persistante
                    }
                    photoUri = uri.toString();
                    imgPhoto.setPadding(0, 0, 0, 0);
                    imgPhoto.setImageURI(uri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_voiture);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        imgPhoto = findViewById(R.id.imgPhoto);
        layoutNom = findViewById(R.id.layoutNom);
        layoutMarque = findViewById(R.id.layoutMarque);
        layoutPrix = findViewById(R.id.layoutPrix);
        layoutKm = findViewById(R.id.layoutKm);
        editNom = findViewById(R.id.editNom);
        editMarque = findViewById(R.id.editMarque);
        editCouleur = findViewById(R.id.editCouleur);
        editImmat = findViewById(R.id.editImmat);
        editPrix = findViewById(R.id.editPrix);
        editKm = findViewById(R.id.editKm);
        editDate = findViewById(R.id.editDate);
        editControle = findViewById(R.id.editControle);
        chipGroupCarburant = findViewById(R.id.chipGroupCarburant);
        btnFavoriToggle = findViewById(R.id.btnFavoriToggle);
        MaterialButton btnChoosePhoto = findViewById(R.id.btnChoosePhoto);
        MaterialButton btnSave = findViewById(R.id.btnSave);
        TextInputLayout layoutDate = findViewById(R.id.layoutDate);
        TextInputLayout layoutControle = findViewById(R.id.layoutControle);

        ArrayAdapter<CharSequence> adapterMarque = ArrayAdapter.createFromResource(
                this, R.array.marques, android.R.layout.simple_dropdown_item_1line);
        editMarque.setAdapter(adapterMarque);

        ArrayAdapter<CharSequence> adapterCouleur = ArrayAdapter.createFromResource(
                this, R.array.couleurs, android.R.layout.simple_dropdown_item_1line);
        editCouleur.setAdapter(adapterCouleur);

        if (getIntent().hasExtra(MainActivity.EXTRA_ID)) {
            idEnCours = getIntent().getIntExtra(MainActivity.EXTRA_ID, -1);
            toolbar.setTitle(R.string.title_edit);
            chargerVoiture(idEnCours);
        } else {
            toolbar.setTitle(R.string.title_add);
        }

        btnChoosePhoto.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // Le champ date s'ouvre au clic sur le champ entier ou sur l'icone calendrier (grande zone tactile)
        editDate.setOnClickListener(v -> ouvrirSelecteurDate(editDate, false));
        layoutDate.setEndIconOnClickListener(v -> ouvrirSelecteurDate(editDate, false));
        editControle.setOnClickListener(v -> ouvrirSelecteurDate(editControle, true));
        layoutControle.setEndIconOnClickListener(v -> ouvrirSelecteurDate(editControle, true));

        btnFavoriToggle.setOnClickListener(v -> {
            favori = !favori;
            mettreAJourIconeFavori();
        });
        btnSave.setOnClickListener(v -> enregistrer());

        // Validation en temps reel : l'erreur disparait des que l'utilisateur corrige le champ
        effacerErreurEnSaisie(editNom, layoutNom);
        effacerErreurEnSaisie(editMarque, layoutMarque);
        effacerErreurEnSaisie(editPrix, layoutPrix);
        effacerErreurEnSaisie(editKm, layoutKm);
    }

    private void effacerErreurEnSaisie(EditText champ, TextInputLayout layout) {
        champ.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null);
            }

            @Override
            public void afterTextChanged(Editable s) { }
        });
    }

    private void mettreAJourIconeFavori() {
        btnFavoriToggle.setImageResource(favori ? R.drawable.ic_star : R.drawable.ic_star_border);
    }

    private void chargerVoiture(int id) {
        Voiture v = dbHelper.trouverParId(id);
        if (v == null) {
            Toast.makeText(this, "Voiture introuvable", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        editNom.setText(v.getNom());
        editMarque.setText(v.getMarque(), false);
        editCouleur.setText(v.getCouleur(), false);
        editImmat.setText(v.getImmatriculation());
        if (v.getPrix() > 0) editPrix.setText(String.valueOf((long) v.getPrix()));
        if (v.getKilometrage() > 0) editKm.setText(String.valueOf(v.getKilometrage()));
        editDate.setText(v.getDatenais());
        editControle.setText(v.getProchainControle());
        favori = v.isFavori();
        mettreAJourIconeFavori();

        selectionnerChipCarburant(v.getCarburant());

        photoUri = v.getPhoto();
        if (photoUri != null && !photoUri.isEmpty()) {
            try {
                imgPhoto.setImageURI(Uri.parse(photoUri));
                imgPhoto.setPadding(0, 0, 0, 0);
            } catch (Exception e) {
                imgPhoto.setImageResource(R.drawable.ic_car_placeholder);
            }
        }
    }

    private void selectionnerChipCarburant(String carburant) {
        if (carburant == null) return;
        for (int i = 0; i < chipGroupCarburant.getChildCount(); i++) {
            Chip chip = (Chip) chipGroupCarburant.getChildAt(i);
            if (chip.getText().toString().equalsIgnoreCase(carburant)) {
                chip.setChecked(true);
                return;
            }
        }
    }

    private String getCarburantSelectionne() {
        int checkedId = chipGroupCarburant.getCheckedChipId();
        Chip chip = findViewById(checkedId);
        return chip != null ? chip.getText().toString() : "Essence";
    }

    private void ouvrirSelecteurDate(EditText cible, boolean permettreFutur) {
        Calendar cal = Calendar.getInstance();
        int annee = cal.get(Calendar.YEAR);
        int mois = cal.get(Calendar.MONTH);
        int jour = cal.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog dialog = new DatePickerDialog(this,
                (view, y, m, d) -> {
                    String date = String.format(Locale.getDefault(),
                            "%02d/%02d/%04d", d, m + 1, y);
                    cible.setText(date);
                }, annee, mois, jour);

        if (!permettreFutur) {
            dialog.getDatePicker().setMaxDate(System.currentTimeMillis());
        }
        dialog.show();
    }

    private void enregistrer() {
        String nom = editNom.getText().toString().trim();
        String marque = editMarque.getText().toString().trim();
        String couleur = editCouleur.getText().toString().trim();
        String immat = editImmat.getText().toString().trim().toUpperCase(Locale.getDefault());
        String prixTexte = editPrix.getText().toString().trim();
        String kmTexte = editKm.getText().toString().trim();
        String date = editDate.getText().toString().trim();
        String controle = editControle.getText().toString().trim();
        String carburant = getCarburantSelectionne();

        if (TextUtils.isEmpty(nom)) {
            layoutNom.setError(getString(R.string.error_nom_required));
            editNom.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(marque)) {
            layoutMarque.setError(getString(R.string.error_marque_required));
            editMarque.requestFocus();
            return;
        }
        if (TextUtils.isEmpty(date)) {
            Toast.makeText(this, R.string.error_date_required, Toast.LENGTH_SHORT).show();
            return;
        }

        double prix = 0;
        if (!TextUtils.isEmpty(prixTexte)) {
            try {
                prix = Double.parseDouble(prixTexte);
            } catch (NumberFormatException e) {
                layoutPrix.setError(getString(R.string.error_prix_invalide));
                editPrix.requestFocus();
                return;
            }
        }

        int km = 0;
        if (!TextUtils.isEmpty(kmTexte)) {
            try {
                km = Integer.parseInt(kmTexte);
            } catch (NumberFormatException e) {
                layoutKm.setError(getString(R.string.error_km_invalide));
                editKm.requestFocus();
                return;
            }
        }

        Voiture v = new Voiture(nom, marque, carburant, couleur, immat, prix, km, date,
                favori, TextUtils.isEmpty(controle) ? null : controle, photoUri);

        if (idEnCours == null) {
            dbHelper.ajouter(v);
            Toast.makeText(this, R.string.msg_added, Toast.LENGTH_SHORT).show();
        } else {
            v.setIdvoit(idEnCours);
            dbHelper.modifier(v);
            Toast.makeText(this, R.string.msg_updated, Toast.LENGTH_SHORT).show();
        }
        finish();
    }
}
