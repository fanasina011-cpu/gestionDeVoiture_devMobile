package com.example.voitureapp;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Centralise l'acces aux parametres persistants de l'application
 * (theme, tri par defaut) via SharedPreferences.
 */
public class Prefs {

    private static final String PREFS_NAME = "voiture_prefs";
    private static final String KEY_THEME = "theme_mode";        // 0=systeme, 1=clair, 2=sombre
    private static final String KEY_SORT = "default_sort";       // index dans DatabaseHelper.SortOrder

    public static final int THEME_SYSTEM = 0;
    public static final int THEME_LIGHT = 1;
    public static final int THEME_DARK = 2;

    private final SharedPreferences prefs;

    public Prefs(Context context) {
        prefs = context.getApplicationContext()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public int getTheme() {
        return prefs.getInt(KEY_THEME, THEME_SYSTEM);
    }

    public void setTheme(int theme) {
        prefs.edit().putInt(KEY_THEME, theme).apply();
    }

    public DatabaseHelper.SortOrder getDefaultSort() {
        int index = prefs.getInt(KEY_SORT, 0);
        DatabaseHelper.SortOrder[] values = DatabaseHelper.SortOrder.values();
        if (index < 0 || index >= values.length) return DatabaseHelper.SortOrder.NOM_ASC;
        return values[index];
    }

    public void setDefaultSort(DatabaseHelper.SortOrder sortOrder) {
        prefs.edit().putInt(KEY_SORT, sortOrder.ordinal()).apply();
    }
}
