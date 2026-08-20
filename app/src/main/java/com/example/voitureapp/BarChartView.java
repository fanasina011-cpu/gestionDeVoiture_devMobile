package com.example.voitureapp;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Vue personnalisee dessinant un simple diagramme en barres horizontales,
 * sans dependance externe. Utilisee par l'ecran Statistiques pour visualiser
 * la repartition des voitures par marque ou par carburant.
 */
public class BarChartView extends View {

    private final Map<String, Integer> donnees = new LinkedHashMap<>();
    private final int[] palette = {
            0xFF1565C0, 0xFF42A5F5, 0xFFFF6F00, 0xFF43A047,
            0xFFD32F2F, 0xFF8E24AA, 0xFF00897B, 0xFFFDD835
    };

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint valuePaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    public BarChartView(Context context) {
        super(context);
        init();
    }

    public BarChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        textPaint.setColor(Color.parseColor("#757575"));
        textPaint.setTextSize(spToPx(13));
        valuePaint.setColor(Color.parseColor("#212121"));
        valuePaint.setTextSize(spToPx(13));
        valuePaint.setFakeBoldText(true);
    }

    private float spToPx(float sp) {
        return sp * getResources().getDisplayMetrics().scaledDensity;
    }

    public void setDonnees(Map<String, Integer> nouvellesDonnees) {
        donnees.clear();
        if (nouvellesDonnees != null) {
            donnees.putAll(nouvellesDonnees);
        }
        requestLayout();
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int width = MeasureSpec.getSize(widthMeasureSpec);
        int rowHeight = (int) (36 * getResources().getDisplayMetrics().density);
        int height = Math.max(rowHeight, donnees.size() * rowHeight + 8);
        setMeasuredDimension(width, height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (donnees.isEmpty()) return;

        int max = 1;
        for (int v : donnees.values()) max = Math.max(max, v);

        float density = getResources().getDisplayMetrics().density;
        float rowHeight = 36 * density;
        float barHeight = 18 * density;
        float labelWidth = 92 * density;
        float valueWidth = 34 * density;
        float chartWidth = getWidth() - labelWidth - valueWidth - 8 * density;

        List<String> cles = new ArrayList<>(donnees.keySet());
        for (int i = 0; i < cles.size(); i++) {
            String cle = cles.get(i);
            int valeur = donnees.get(cle);
            float top = i * rowHeight + (rowHeight - barHeight) / 2f;

            // Etiquette (nom de la marque/carburant)
            textPaint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(tronquer(cle, 12), 0, top + barHeight - 4 * density, textPaint);

            // Barre proportionnelle a la valeur
            float largeurBarre = chartWidth * (valeur / (float) max);
            RectF rect = new RectF(labelWidth, top, labelWidth + Math.max(largeurBarre, 4 * density), top + barHeight);
            barPaint.setColor(palette[i % palette.length]);
            canvas.drawRoundRect(rect, 8 * density, 8 * density, barPaint);

            // Valeur numerique
            valuePaint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText(String.valueOf(valeur), labelWidth + chartWidth + 8 * density, top + barHeight - 4 * density, valuePaint);
        }
    }

    private String tronquer(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
