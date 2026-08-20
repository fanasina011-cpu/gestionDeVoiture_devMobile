package com.example.voitureapp;

import android.app.Application;

import androidx.appcompat.app.AppCompatDelegate;

/**
 * Applique le theme (clair / sombre / systeme) choisi par l'utilisateur
 * des le demarrage de l'application, avant la creation de toute Activity.
 */
public class VoitureApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();
        applyTheme(new Prefs(this).getTheme());
    }

    public static void applyTheme(int theme) {
        switch (theme) {
            case Prefs.THEME_LIGHT:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
                break;
            case Prefs.THEME_DARK:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_YES);
                break;
            case Prefs.THEME_SYSTEM:
            default:
                AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM);
                break;
        }
    }
}
