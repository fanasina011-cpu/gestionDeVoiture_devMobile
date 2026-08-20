package com.example.voitureapp;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * Ecran de detail en lecture seule : affiche toutes les informations d'une voiture,
 * permet de basculer le favori, de partager la fiche, de modifier ou de supprimer.
 */
public class DetailVoitureActivity extends AppCompatActivity {

    private DatabaseHelper dbHelper;
    private Voiture voiture;
    private ImageButton btnFavoriToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_voiture);

        dbHelper = new DatabaseHelper(this);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        btnFavoriToggle = findViewById(R.id.btnFavoriToggle);
        MaterialButton btnShare = findViewById(R.id.btnShare);
        MaterialButton btnEdit = findViewById(R.id.btnEdit);
        MaterialButton btnDelete = findViewById(R.id.btnDelete);

        btnFavoriToggle.setOnClickListener(v -> {
            dbHelper.basculerFavori(voiture.getIdvoit(), !voiture.isFavori());
            afficherVoiture(dbHelper.trouverParId(voiture.getIdvoit()));
        });

        btnShare.setOnClickListener(v -> partager());
        btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddEditVoitureActivity.class);
            intent.putExtra(MainActivity.EXTRA_ID, voiture.getIdvoit());
            startActivity(intent);
        });
        btnDelete.setOnClickListener(v -> confirmerSuppression());
    }

    @Override
    protected void onResume() {
        super.onResume();
        int id = getIntent().getIntExtra(MainActivity.EXTRA_ID, -1);
        Voiture v = dbHelper.trouverParId(id);
        if (v == null) {
            finish();
            return;
        }
        afficherVoiture(v);
    }

    private void afficherVoiture(Voiture v) {
        this.voiture = v;

        TextView txtTitre = findViewById(R.id.txtTitre);
        ImageView imgPhoto = findViewById(R.id.imgPhoto);
        txtTitre.setText(v.getTitreComplet());

        if (v.getPhoto() != null && !v.getPhoto().isEmpty()) {
            try {
                imgPhoto.setImageURI(Uri.parse(v.getPhoto()));
                imgPhoto.setPadding(0, 0, 0, 0);
            } catch (Exception e) {
                imgPhoto.setImageResource(R.drawable.ic_car_placeholder);
            }
        } else {
            imgPhoto.setImageResource(R.drawable.ic_car_placeholder);
        }

        btnFavoriToggle.setImageResource(v.isFavori() ? R.drawable.ic_star : R.drawable.ic_star_border);

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.FRANCE);
        String nonRenseigne = getString(R.string.non_renseigne);

        remplirLigne(R.id.rowMarque, R.drawable.ic_car_placeholder, R.string.label_marque,
                vide(v.getMarque()) ? nonRenseigne : v.getMarque());
        remplirLigne(R.id.rowCouleur, R.drawable.ic_palette, R.string.label_couleur,
                vide(v.getCouleur()) ? nonRenseigne : v.getCouleur());
        remplirLigne(R.id.rowCarburant, R.drawable.ic_fuel, R.string.label_carburant,
                vide(v.getCarburant()) ? nonRenseigne : v.getCarburant());
        remplirLigne(R.id.rowImmat, R.drawable.ic_id_card, R.string.label_immat,
                vide(v.getImmatriculation()) ? nonRenseigne : v.getImmatriculation());
        remplirLigne(R.id.rowPrix, R.drawable.ic_price, R.string.label_prix,
                v.getPrix() > 0 ? nf.format(v.getPrix()) + " Ar" : nonRenseigne);
        remplirLigne(R.id.rowKm, R.drawable.ic_speed, R.string.label_km,
                v.getKilometrage() > 0 ? nf.format(v.getKilometrage()) + " km" : nonRenseigne);
        remplirLigne(R.id.rowDate, R.drawable.ic_calendar, R.string.label_date,
                vide(v.getDatenais()) ? nonRenseigne : v.getDatenais());

        String controleTexte = vide(v.getProchainControle()) ? nonRenseigne : v.getProchainControle();
        boolean depasse = v.isControleDepasse();
        if (depasse) {
            controleTexte += getString(R.string.controle_depasse_suffix);
        }
        remplirLigne(R.id.rowControle, R.drawable.ic_calendar, R.string.label_controle, controleTexte);
        if (depasse) {
            View rowControleIncluded = findViewById(R.id.rowControle);
            TextView valueControle = rowControleIncluded.findViewById(R.id.rowValue);
            valueControle.setTextColor(getResources().getColor(R.color.danger));
        }
    }

    private boolean vide(String s) {
        return s == null || s.trim().isEmpty();
    }

    private void remplirLigne(int rowIncludeId, int iconRes, int labelRes, String valeur) {
        View included = findViewById(rowIncludeId);
        TextView label = included.findViewById(R.id.rowLabel);
        TextView value = included.findViewById(R.id.rowValue);
        ImageView icon = included.findViewById(R.id.rowIcon);
        label.setText(labelRes);
        value.setText(valeur);
        icon.setImageResource(iconRes);
    }

    private void partager() {
        NumberFormat nf = NumberFormat.getNumberInstance(Locale.FRANCE);
        String texte = getString(R.string.share_template,
                voiture.getMarque(), voiture.getNom(),
                vide(voiture.getCouleur()) ? "-" : voiture.getCouleur(),
                vide(voiture.getImmatriculation()) ? "-" : voiture.getImmatriculation(),
                voiture.getPrix() > 0 ? nf.format(voiture.getPrix()) + " Ar" : "-",
                voiture.getKilometrage() > 0 ? nf.format(voiture.getKilometrage()) + " km" : "-",
                vide(voiture.getDatenais()) ? "-" : voiture.getDatenais());

        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, texte);
        startActivity(Intent.createChooser(intent, getString(R.string.btn_share)));
    }

    private void confirmerSuppression() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage(getString(R.string.confirm_delete_msg, voiture.getTitreComplet()))
                .setPositiveButton(R.string.btn_delete, (dialog, which) -> {
                    dbHelper.supprimer(voiture.getIdvoit());
                    Toast.makeText(this, R.string.msg_deleted, Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
