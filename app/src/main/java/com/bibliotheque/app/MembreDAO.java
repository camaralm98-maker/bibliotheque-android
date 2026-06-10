package com.bibliotheque.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class MembreDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    public MembreDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    public long ajouterMembre(Membre membre) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_MEMBRE_NOM, membre.getNom());
        values.put(DatabaseHelper.COL_MEMBRE_PRENOM, membre.getPrenom());
        values.put(DatabaseHelper.COL_MEMBRE_EMAIL, membre.getEmail());
        values.put(DatabaseHelper.COL_MEMBRE_TELEPHONE, membre.getTelephone());
        values.put(DatabaseHelper.COL_MEMBRE_NUMERO_CARTE, membre.getNumeroCarte());
        values.put(DatabaseHelper.COL_MEMBRE_TYPE, membre.getType());
        return db.insert(DatabaseHelper.TABLE_MEMBRES, null, values);
    }

    public List<Membre> getTousLesMembres() {
        List<Membre> membres = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_MEMBRES, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Membre membre = new Membre();
                membre.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_ID)));
                membre.setNom(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_NOM)));
                membre.setPrenom(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_PRENOM)));
                membre.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_EMAIL)));
                membre.setTelephone(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_TELEPHONE)));
                membre.setNumeroCarte(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_NUMERO_CARTE)));
                membre.setType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_TYPE)));
                membres.add(membre);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return membres;
    }

    public int modifierMembre(Membre membre) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_MEMBRE_NOM, membre.getNom());
        values.put(DatabaseHelper.COL_MEMBRE_PRENOM, membre.getPrenom());
        values.put(DatabaseHelper.COL_MEMBRE_EMAIL, membre.getEmail());
        values.put(DatabaseHelper.COL_MEMBRE_TELEPHONE, membre.getTelephone());
        values.put(DatabaseHelper.COL_MEMBRE_NUMERO_CARTE, membre.getNumeroCarte());
        values.put(DatabaseHelper.COL_MEMBRE_TYPE, membre.getType());
        return db.update(DatabaseHelper.TABLE_MEMBRES, values,
                DatabaseHelper.COL_MEMBRE_ID + "=?",
                new String[]{String.valueOf(membre.getId())});
    }

    public void supprimerMembre(int id) {
        db.delete(DatabaseHelper.TABLE_MEMBRES,
                DatabaseHelper.COL_MEMBRE_ID + "=?",
                new String[]{String.valueOf(id)});
    }
    public List<Membre> rechercherMembres(String query) {
        List<Membre> membres = new ArrayList<>();
        String selection = DatabaseHelper.COL_MEMBRE_NOM + " LIKE ? OR " +
                DatabaseHelper.COL_MEMBRE_PRENOM + " LIKE ? OR " +
                DatabaseHelper.COL_MEMBRE_NUMERO_CARTE + " LIKE ?";
        String[] args = {"%" + query + "%", "%" + query + "%", "%" + query + "%"};
        Cursor cursor = db.query(DatabaseHelper.TABLE_MEMBRES, null, selection, args, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Membre membre = new Membre();
                membre.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_ID)));
                membre.setNom(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_NOM)));
                membre.setPrenom(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_PRENOM)));
                membre.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_EMAIL)));
                membre.setTelephone(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_TELEPHONE)));
                membre.setNumeroCarte(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_NUMERO_CARTE)));
                membre.setType(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MEMBRE_TYPE)));
                membres.add(membre);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return membres;
    }
    public String getTopMembre() {
        String result = null;
        try {
            android.database.Cursor cursor = db.rawQuery(
                    "SELECT m.prenom || ' ' || m.nom, COUNT(e.id) as nb " +
                            "FROM membres m " +
                            "JOIN emprunts e ON m.id = e.membre_id " +
                            "GROUP BY m.id " +
                            "ORDER BY nb DESC LIMIT 1", null);
            if (cursor.moveToFirst()) {
                result = cursor.getString(0) + " (" + cursor.getInt(1) + " emprunts)";
            }
            cursor.close();
        } catch (Exception e) {
            result = "Aucun emprunt";
        }
        return result;
    }
}