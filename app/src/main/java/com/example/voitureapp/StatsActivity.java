package com.example.voitureapp;

import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Ecran Statistiques : synthese chiffree du parc automobile (nombre total, prix moyen,
 * valeur totale, controles techniques depasses) et repartition par marque / carburant
 * sous forme de diagrammes en barres (BarChartView, sans dependance externe).
 */
public class StatsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        DatabaseHelper dbHelper = new DatabaseHelper(this);
        List<Voiture> toutes = dbHelper.listerTout();

        NumberFormat nf = NumberFormat.getNumberInstance(Locale.FRANCE);

        TextView txtTotal = findViewById(R.id.txtTotalVoitures);
        TextView txtPrixMoyen = findViewById(R.id.txtPrixMoyen);
        TextView txtValeurTotale = findViewById(R.id.txtValeurTotale);
        TextView txtControlesDepasses = findViewById(R.id.txtControlesDepasses);
        BarChartView chartMarques = findViewById(R.id.chartMarques);
        BarChartView chartCarburants = findViewById(R.id.chartCarburants);

        int total = toutes.size();
        double valeurTotale = dbHelper.sommePrix();
        double prixMoyen = total > 0 ? valeurTotale / total : 0;

        int controlesDepasses = 0;
        for (Voiture v : toutes) {
            if (v.isControleDepasse()) controlesDepasses++;
        }

        txtTotal.setText(String.valueOf(total));
        txtPrixMoyen.setText(prixMoyen > 0 ? nf.format(prixMoyen) + " Ar" : getString(R.string.non_renseigne));
        txtValeurTotale.setText(nf.format(valeurTotale) + " Ar");

        if (controlesDepasses > 0) {
            txtControlesDepasses.setText(getString(R.string.stat_controles_depasses, controlesDepasses));
            txtControlesDepasses.setVisibility(android.view.View.VISIBLE);
        } else {
            txtControlesDepasses.setVisibility(android.view.View.GONE);
        }

        Map<String, Integer> parMarque = dbHelper.compterParMarque();
        Map<String, Integer> parCarburant = dbHelper.compterParCarburant();
        chartMarques.setDonnees(parMarque);
        chartCarburants.setDonnees(parCarburant);
    }
}
