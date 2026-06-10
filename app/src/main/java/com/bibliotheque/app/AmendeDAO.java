package com.bibliotheque.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class AmendeDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    public AmendeDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    public long ajouterAmende(Amende amende) {
        ContentValues values = new ContentValues();
        values.put("emprunt_id", amende.getEmpruntId());
        values.put("montant", amende.getMontant());
        values.put("paye", amende.isPaye() ? 1 : 0);
        return db.insert("amendes", null, values);
    }

    public List<Amende> getToutesLesAmendes() {
        List<Amende> amendes = new ArrayList<>();
        String query = "SELECT a.*, e.date_retour_prevue, " +
                "l.titre as titre_livre, " +
                "m.prenom || ' ' || m.nom as nom_membre " +
                "FROM amendes a " +
                "JOIN emprunts e ON a.emprunt_id = e.id " +
                "JOIN livres l ON e.livre_id = l.id " +
                "JOIN membres m ON e.membre_id = m.id " +
                "ORDER BY a.id DESC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Amende amende = new Amende();
                amende.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                amende.setEmpruntId(cursor.getInt(cursor.getColumnIndexOrThrow("emprunt_id")));
                amende.setMontant(cursor.getDouble(cursor.getColumnIndexOrThrow("montant")));
                amende.setPaye(cursor.getInt(cursor.getColumnIndexOrThrow("paye")) == 1);
                amende.setTitreLivre(cursor.getString(cursor.getColumnIndexOrThrow("titre_livre")));
                amende.setNomMembre(cursor.getString(cursor.getColumnIndexOrThrow("nom_membre")));
                amendes.add(amende);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return amendes;
    }

    public void payerAmende(int amendeId) {
        ContentValues values = new ContentValues();
        values.put("paye", 1);
        db.update("amendes", values, "id=?", new String[]{String.valueOf(amendeId)});
    }

    public double getTotalAmendesImpayees() {
        double total = 0;
        Cursor cursor = db.rawQuery("SELECT SUM(montant) FROM amendes WHERE paye=0", null);
        if (cursor.moveToFirst()) {
            total = cursor.getDouble(0);
        }
        cursor.close();
        return total;
    }
    public void creerTableSiNecessaire() {
        db.execSQL("CREATE TABLE IF NOT EXISTS amendes (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "emprunt_id INTEGER, " +
                "montant REAL, " +
                "paye INTEGER DEFAULT 0, " +
                "FOREIGN KEY(emprunt_id) REFERENCES emprunts(id))");
    }
}