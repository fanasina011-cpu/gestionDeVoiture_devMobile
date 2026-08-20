package com.example.voitureapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gestion de la base SQLite pour la table VOITURE.
 * Fournit les operations CRUD, la recherche multi-champs, le tri, les filtres
 * (favoris, marque), les statistiques et les operations groupees (multi-suppression,
 * multi-favori) utilisees par le mode selection.
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "voitures.db";
    private static final int DB_VERSION = 3;

    public static final String TABLE_VOITURE = "VOITURE";
    public static final String COL_ID = "idvoit";
    public static final String COL_NOM = "nom";
    public static final String COL_MARQUE = "marque";
    public static final String COL_CARBURANT = "carburant";
    public static final String COL_COULEUR = "couleur";
    public static final String COL_IMMAT = "immatriculation";
    public static final String COL_PRIX = "prix";
    public static final String COL_KM = "kilometrage";
    public static final String COL_DATENAIS = "datenais";
    public static final String COL_FAVORI = "favori";
    public static final String COL_CONTROLE = "prochain_controle";
    public static final String COL_PHOTO = "photo";

    /** Options de tri disponibles pour la liste */
    public enum SortOrder {
        NOM_ASC, RECENT, PRIX_ASC, PRIX_DESC, FAVORIS_DABORD
    }

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createTable = "CREATE TABLE " + TABLE_VOITURE + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_NOM + " TEXT NOT NULL, " +
                COL_MARQUE + " TEXT, " +
                COL_CARBURANT + " TEXT, " +
                COL_COULEUR + " TEXT, " +
                COL_IMMAT + " TEXT, " +
                COL_PRIX + " REAL DEFAULT 0, " +
                COL_KM + " INTEGER DEFAULT 0, " +
                COL_DATENAIS + " TEXT, " +
                COL_FAVORI + " INTEGER DEFAULT 0, " +
                COL_CONTROLE + " TEXT, " +
                COL_PHOTO + " TEXT" +
                ")";
        db.execSQL(createTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Migration v1 -> v2 : ajout des champs marque/carburant/couleur/etc.
            db.execSQL("ALTER TABLE " + TABLE_VOITURE + " ADD COLUMN " + COL_MARQUE + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_VOITURE + " ADD COLUMN " + COL_CARBURANT + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_VOITURE + " ADD COLUMN " + COL_COULEUR + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_VOITURE + " ADD COLUMN " + COL_IMMAT + " TEXT");
            db.execSQL("ALTER TABLE " + TABLE_VOITURE + " ADD COLUMN " + COL_PRIX + " REAL DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_VOITURE + " ADD COLUMN " + COL_KM + " INTEGER DEFAULT 0");
            db.execSQL("ALTER TABLE " + TABLE_VOITURE + " ADD COLUMN " + COL_FAVORI + " INTEGER DEFAULT 0");
        }
        if (oldVersion < 3) {
            // Migration v2 -> v3 : ajout du suivi de controle technique
            db.execSQL("ALTER TABLE " + TABLE_VOITURE + " ADD COLUMN " + COL_CONTROLE + " TEXT");
        }
    }

    /** CREATE : ajoute une nouvelle voiture, retourne le nouvel id (-1 en cas d'echec) */
    public long ajouter(Voiture v) {
        SQLiteDatabase db = getWritableDatabase();
        long id = db.insert(TABLE_VOITURE, null, toContentValues(v));
        db.close();
        return id;
    }

    /** CREATE (restauration) : reinsere une voiture avec un id precis, utilise pour "Annuler" apres suppression */
    public long restaurer(Voiture v) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = toContentValues(v);
        values.put(COL_ID, v.getIdvoit());
        long id = db.insertWithOnConflict(TABLE_VOITURE, null, values, SQLiteDatabase.CONFLICT_REPLACE);
        db.close();
        return id;
    }

    /** READ : liste filtree (recherche texte + favoris + marque) et triee */
    public List<Voiture> lister(String texte, SortOrder tri, boolean favorisSeulement, String marqueFiltre) {
        List<Voiture> liste = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        List<String> conditions = new ArrayList<>();
        List<String> args = new ArrayList<>();

        if (texte != null && !texte.trim().isEmpty()) {
            conditions.add("(" + COL_NOM + " LIKE ? OR " + COL_MARQUE + " LIKE ? OR " + COL_IMMAT + " LIKE ?)");
            String like = "%" + texte.trim() + "%";
            args.add(like);
            args.add(like);
            args.add(like);
        }
        if (favorisSeulement) {
            conditions.add(COL_FAVORI + " = 1");
        }
        if (marqueFiltre != null && !marqueFiltre.trim().isEmpty()) {
            conditions.add(COL_MARQUE + " = ?");
            args.add(marqueFiltre);
        }

        String selection = null;
        if (!conditions.isEmpty()) {
            selection = String.join(" AND ", conditions);
        }

        String orderBy;
        switch (tri) {
            case RECENT:
                orderBy = COL_ID + " DESC";
                break;
            case PRIX_ASC:
                orderBy = COL_PRIX + " ASC";
                break;
            case PRIX_DESC:
                orderBy = COL_PRIX + " DESC";
                break;
            case FAVORIS_DABORD:
                orderBy = COL_FAVORI + " DESC, " + COL_NOM + " ASC";
                break;
            case NOM_ASC:
            default:
                orderBy = COL_NOM + " ASC";
                break;
        }

        Cursor cursor = db.query(
                TABLE_VOITURE, null, selection,
                args.isEmpty() ? null : args.toArray(new String[0]),
                null, null, orderBy
        );

        if (cursor != null) {
            while (cursor.moveToNext()) {
                liste.add(fromCursor(cursor));
            }
            cursor.close();
        }
        db.close();
        return liste;
    }

    /** READ : recupere une voiture par son id */
    public Voiture trouverParId(int id) {
        SQLiteDatabase db = getReadableDatabase();
        Voiture v = null;
        Cursor cursor = db.query(
                TABLE_VOITURE, null, COL_ID + " = ?",
                new String[]{String.valueOf(id)}, null, null, null
        );
        if (cursor != null) {
            if (cursor.moveToFirst()) {
                v = fromCursor(cursor);
            }
            cursor.close();
        }
        db.close();
        return v;
    }

    /** READ : liste triee des marques distinctes presentes en base (pour les chips de filtre) */
    public List<String> listerMarquesDistinctes() {
        List<String> marques = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT DISTINCT " + COL_MARQUE + " FROM " + TABLE_VOITURE +
                        " WHERE " + COL_MARQUE + " IS NOT NULL AND " + COL_MARQUE + " != '' ORDER BY " + COL_MARQUE + " ASC",
                null);
        if (c.moveToFirst()) {
            do {
                marques.add(c.getString(0));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return marques;
    }

    /** READ : toutes les voitures sans filtre, utilise pour l'export CSV et les statistiques */
    public List<Voiture> listerTout() {
        return lister(null, SortOrder.NOM_ASC, false, null);
    }

    /** UPDATE : modifie une voiture existante, retourne le nombre de lignes affectees */
    public int modifier(Voiture v) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.update(
                TABLE_VOITURE, toContentValues(v),
                COL_ID + " = ?", new String[]{String.valueOf(v.getIdvoit())}
        );
        db.close();
        return rows;
    }

    /** UPDATE rapide : bascule le statut favori sans passer par le formulaire complet */
    public void basculerFavori(int id, boolean favori) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_FAVORI, favori ? 1 : 0);
        db.update(TABLE_VOITURE, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
    }

    /** UPDATE groupe : marque plusieurs voitures comme favorites (mode selection) */
    public void marquerFavorisGroupe(List<Integer> ids, boolean favori) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            ContentValues values = new ContentValues();
            values.put(COL_FAVORI, favori ? 1 : 0);
            for (int id : ids) {
                db.update(TABLE_VOITURE, values, COL_ID + " = ?", new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    /** DELETE : supprime une voiture par son id, retourne le nombre de lignes affectees */
    public int supprimer(int id) {
        SQLiteDatabase db = getWritableDatabase();
        int rows = db.delete(TABLE_VOITURE, COL_ID + " = ?", new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    /** DELETE groupe : supprime plusieurs voitures d'un coup (mode selection) */
    public void supprimerGroupe(List<Integer> ids) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            for (int id : ids) {
                db.delete(TABLE_VOITURE, COL_ID + " = ?", new String[]{String.valueOf(id)});
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
            db.close();
        }
    }

    /** DELETE global : vide entierement la table (utilise depuis les parametres) */
    public void effacerTout() {
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_VOITURE, null, null);
        db.close();
    }

    /** Statistique : nombre total de voitures enregistrees */
    public int compterTout() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_VOITURE, null);
        int count = 0;
        if (c.moveToFirst()) count = c.getInt(0);
        c.close();
        db.close();
        return count;
    }

    /** Statistique : valeur totale (somme des prix) du parc automobile */
    public double sommePrix() {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery("SELECT SUM(" + COL_PRIX + ") FROM " + TABLE_VOITURE, null);
        double total = 0;
        if (c.moveToFirst()) total = c.getDouble(0);
        c.close();
        db.close();
        return total;
    }

    /** Statistique : nombre de voitures par marque (utilise pour le graphique) */
    public Map<String, Integer> compterParMarque() {
        return compterParColonne(COL_MARQUE);
    }

    /** Statistique : nombre de voitures par type de carburant (utilise pour le graphique) */
    public Map<String, Integer> compterParCarburant() {
        return compterParColonne(COL_CARBURANT);
    }

    private Map<String, Integer> compterParColonne(String colonne) {
        Map<String, Integer> resultat = new LinkedHashMap<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.rawQuery(
                "SELECT " + colonne + ", COUNT(*) FROM " + TABLE_VOITURE +
                        " WHERE " + colonne + " IS NOT NULL AND " + colonne + " != ''" +
                        " GROUP BY " + colonne + " ORDER BY COUNT(*) DESC", null);
        if (c.moveToFirst()) {
            do {
                resultat.put(c.getString(0), c.getInt(1));
            } while (c.moveToNext());
        }
        c.close();
        db.close();
        return resultat;
    }

    private ContentValues toContentValues(Voiture v) {
        ContentValues values = new ContentValues();
        values.put(COL_NOM, v.getNom());
        values.put(COL_MARQUE, v.getMarque());
        values.put(COL_CARBURANT, v.getCarburant());
        values.put(COL_COULEUR, v.getCouleur());
        values.put(COL_IMMAT, v.getImmatriculation());
        values.put(COL_PRIX, v.getPrix());
        values.put(COL_KM, v.getKilometrage());
        values.put(COL_DATENAIS, v.getDatenais());
        values.put(COL_FAVORI, v.isFavori() ? 1 : 0);
        values.put(COL_CONTROLE, v.getProchainControle());
        values.put(COL_PHOTO, v.getPhoto());
        return values;
    }

    private Voiture fromCursor(Cursor cursor) {
        Voiture v = new Voiture();
        v.setIdvoit(cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)));
        v.setNom(cursor.getString(cursor.getColumnIndexOrThrow(COL_NOM)));
        v.setMarque(cursor.getString(cursor.getColumnIndexOrThrow(COL_MARQUE)));
        v.setCarburant(cursor.getString(cursor.getColumnIndexOrThrow(COL_CARBURANT)));
        v.setCouleur(cursor.getString(cursor.getColumnIndexOrThrow(COL_COULEUR)));
        v.setImmatriculation(cursor.getString(cursor.getColumnIndexOrThrow(COL_IMMAT)));
        v.setPrix(cursor.getDouble(cursor.getColumnIndexOrThrow(COL_PRIX)));
        v.setKilometrage(cursor.getInt(cursor.getColumnIndexOrThrow(COL_KM)));
        v.setDatenais(cursor.getString(cursor.getColumnIndexOrThrow(COL_DATENAIS)));
        v.setFavori(cursor.getInt(cursor.getColumnIndexOrThrow(COL_FAVORI)) == 1);
        v.setProchainControle(cursor.getString(cursor.getColumnIndexOrThrow(COL_CONTROLE)));
        v.setPhoto(cursor.getString(cursor.getColumnIndexOrThrow(COL_PHOTO)));
        return v;
    }
}
