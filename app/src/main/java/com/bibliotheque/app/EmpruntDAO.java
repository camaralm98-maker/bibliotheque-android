package com.bibliotheque.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class EmpruntDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    public EmpruntDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    public long ajouterEmprunt(Emprunt emprunt) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_EMPRUNT_LIVRE_ID, emprunt.getLivreId());
        values.put(DatabaseHelper.COL_EMPRUNT_MEMBRE_ID, emprunt.getMembreId());
        values.put(DatabaseHelper.COL_EMPRUNT_DATE_EMPRUNT, emprunt.getDateEmprunt());
        values.put(DatabaseHelper.COL_EMPRUNT_DATE_RETOUR, emprunt.getDateRetourPrevue());
        values.put(DatabaseHelper.COL_EMPRUNT_STATUT, emprunt.getStatut());
        return db.insert(DatabaseHelper.TABLE_EMPRUNTS, null, values);
    }

    public List<Emprunt> getTousLesEmprunts() {
        List<Emprunt> emprunts = new ArrayList<>();
        String query = "SELECT e.*, l.titre as titre_livre, " +
                "m.prenom || ' ' || m.nom as nom_membre " +
                "FROM " + DatabaseHelper.TABLE_EMPRUNTS + " e " +
                "JOIN " + DatabaseHelper.TABLE_LIVRES + " l ON e.livre_id = l.id " +
                "JOIN " + DatabaseHelper.TABLE_MEMBRES + " m ON e.membre_id = m.id " +
                "ORDER BY e.id DESC";
        Cursor cursor = db.rawQuery(query, null);
        if (cursor.moveToFirst()) {
            do {
                Emprunt emprunt = new Emprunt();
                emprunt.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRUNT_ID)));
                emprunt.setLivreId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRUNT_LIVRE_ID)));
                emprunt.setMembreId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRUNT_MEMBRE_ID)));
                emprunt.setDateEmprunt(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRUNT_DATE_EMPRUNT)));
                emprunt.setDateRetourPrevue(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRUNT_DATE_RETOUR)));
                emprunt.setStatut(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_EMPRUNT_STATUT)));
                emprunt.setTitreLivre(cursor.getString(cursor.getColumnIndexOrThrow("titre_livre")));
                emprunt.setNomMembre(cursor.getString(cursor.getColumnIndexOrThrow("nom_membre")));
                emprunts.add(emprunt);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return emprunts;
    }

    public int retournerLivre(int empruntId) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_EMPRUNT_STATUT, "retourne");
        return db.update(DatabaseHelper.TABLE_EMPRUNTS, values,
                DatabaseHelper.COL_EMPRUNT_ID + "=?",
                new String[]{String.valueOf(empruntId)});
    }

    public int renouvelerEmprunt(int empruntId, String nouvelleDate) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_EMPRUNT_DATE_RETOUR, nouvelleDate);
        return db.update(DatabaseHelper.TABLE_EMPRUNTS, values,
                DatabaseHelper.COL_EMPRUNT_ID + "=?",
                new String[]{String.valueOf(empruntId)});
    }

    public int getNombreEmpruntsEnCours(int membreId) {
        Cursor cursor = db.query(DatabaseHelper.TABLE_EMPRUNTS, null,
                DatabaseHelper.COL_EMPRUNT_MEMBRE_ID + "=? AND " +
                        DatabaseHelper.COL_EMPRUNT_STATUT + "=?",
                new String[]{String.valueOf(membreId), "en_cours"},
                null, null, null);
        int count = cursor.getCount();
        cursor.close();
        return count;
    }
    public void verifierEtMettreAJourRetards() {
        try {
            java.text.SimpleDateFormat sdf = new java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.FRANCE);
            java.util.Date aujourdhui = new java.util.Date();
            android.database.Cursor cursor = db.rawQuery(
                    "SELECT id, date_retour_prevue FROM emprunts WHERE statut='en_cours'", null);
            if (cursor.moveToFirst()) {
                do {
                    int id = cursor.getInt(0);
                    String dateStr = cursor.getString(1);
                    try {
                        java.util.Date dateRetour = sdf.parse(dateStr);
                        if (aujourdhui.after(dateRetour)) {
                            android.content.ContentValues values = new android.content.ContentValues();
                            values.put("statut", "en_retard");
                            db.update("emprunts", values, "id=?", new String[]{String.valueOf(id)});
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                } while (cursor.moveToNext());
            }
            cursor.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}