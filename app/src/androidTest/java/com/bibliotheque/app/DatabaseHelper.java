package com.bibliotheque.app;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "bibliotheque.db";
    private static final int DATABASE_VERSION = 2;

    public static final String TABLE_LIVRES = "livres";
    public static final String TABLE_MEMBRES = "membres";
    public static final String TABLE_EMPRUNTS = "emprunts";
    public static final String TABLE_AMENDES = "amendes";

    public static final String COL_LIVRE_ID = "id";
    public static final String COL_LIVRE_TITRE = "titre";
    public static final String COL_LIVRE_AUTEUR = "auteur";
    public static final String COL_LIVRE_ISBN = "isbn";
    public static final String COL_LIVRE_CATEGORIE = "categorie";
    public static final String COL_LIVRE_EXEMPLAIRES = "nombre_exemplaires";
    public static final String COL_LIVRE_DISPONIBLES = "exemplaires_disponibles";

    public static final String COL_MEMBRE_ID = "id";
    public static final String COL_MEMBRE_NOM = "nom";
    public static final String COL_MEMBRE_PRENOM = "prenom";
    public static final String COL_MEMBRE_EMAIL = "email";
    public static final String COL_MEMBRE_TELEPHONE = "telephone";
    public static final String COL_MEMBRE_NUMERO_CARTE = "numero_carte";
    public static final String COL_MEMBRE_TYPE = "type";

    public static final String COL_EMPRUNT_ID = "id";
    public static final String COL_EMPRUNT_LIVRE_ID = "livre_id";
    public static final String COL_EMPRUNT_MEMBRE_ID = "membre_id";
    public static final String COL_EMPRUNT_DATE_EMPRUNT = "date_emprunt";
    public static final String COL_EMPRUNT_DATE_RETOUR = "date_retour_prevue";
    public static final String COL_EMPRUNT_STATUT = "statut";

    private static final String CREATE_TABLE_LIVRES =
            "CREATE TABLE " + TABLE_LIVRES + " (" +
                    COL_LIVRE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_LIVRE_TITRE + " TEXT NOT NULL, " +
                    COL_LIVRE_AUTEUR + " TEXT NOT NULL, " +
                    COL_LIVRE_ISBN + " TEXT UNIQUE, " +
                    COL_LIVRE_CATEGORIE + " TEXT, " +
                    COL_LIVRE_EXEMPLAIRES + " INTEGER DEFAULT 1, " +
                    COL_LIVRE_DISPONIBLES + " INTEGER DEFAULT 1)";

    private static final String CREATE_TABLE_MEMBRES =
            "CREATE TABLE " + TABLE_MEMBRES + " (" +
                    COL_MEMBRE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_MEMBRE_NOM + " TEXT NOT NULL, " +
                    COL_MEMBRE_PRENOM + " TEXT NOT NULL, " +
                    COL_MEMBRE_EMAIL + " TEXT UNIQUE, " +
                    COL_MEMBRE_TELEPHONE + " TEXT, " +
                    COL_MEMBRE_NUMERO_CARTE + " TEXT UNIQUE, " +
                    COL_MEMBRE_TYPE + " TEXT DEFAULT 'etudiant')";

    private static final String CREATE_TABLE_EMPRUNTS =
            "CREATE TABLE " + TABLE_EMPRUNTS + " (" +
                    COL_EMPRUNT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    COL_EMPRUNT_LIVRE_ID + " INTEGER, " +
                    COL_EMPRUNT_MEMBRE_ID + " INTEGER, " +
                    COL_EMPRUNT_DATE_EMPRUNT + " TEXT, " +
                    COL_EMPRUNT_DATE_RETOUR + " TEXT, " +
                    COL_EMPRUNT_STATUT + " TEXT DEFAULT 'en_cours', " +
                    "FOREIGN KEY(" + COL_EMPRUNT_LIVRE_ID + ") REFERENCES " + TABLE_LIVRES + "(id), " +
                    "FOREIGN KEY(" + COL_EMPRUNT_MEMBRE_ID + ") REFERENCES " + TABLE_MEMBRES + "(id))";

    private static final String CREATE_TABLE_AMENDES =
            "CREATE TABLE " + TABLE_AMENDES + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "emprunt_id INTEGER, " +
                    "montant REAL, " +
                    "paye INTEGER DEFAULT 0, " +
                    "FOREIGN KEY(emprunt_id) REFERENCES " + TABLE_EMPRUNTS + "(id))";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_LIVRES);
        db.execSQL(CREATE_TABLE_MEMBRES);
        db.execSQL(CREATE_TABLE_EMPRUNTS);
        db.execSQL(CREATE_TABLE_AMENDES);
    }

    @Override
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) {
            // Ajouter seulement la table amendes sans effacer les autres
            db.execSQL("CREATE TABLE IF NOT EXISTS " + TABLE_AMENDES + " (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                    "emprunt_id INTEGER, " +
                    "montant REAL, " +
                    "paye INTEGER DEFAULT 0, " +
                    "FOREIGN KEY(emprunt_id) REFERENCES " + TABLE_EMPRUNTS + "(id))");
        }
    }
}