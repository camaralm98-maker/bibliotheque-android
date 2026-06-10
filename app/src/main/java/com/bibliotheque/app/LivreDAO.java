package com.bibliotheque.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class LivreDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    public LivreDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    public long ajouterLivre(Livre livre) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_LIVRE_TITRE, livre.getTitre());
        values.put(DatabaseHelper.COL_LIVRE_AUTEUR, livre.getAuteur());
        values.put(DatabaseHelper.COL_LIVRE_ISBN, livre.getIsbn());
        values.put(DatabaseHelper.COL_LIVRE_CATEGORIE, livre.getCategorie());
        values.put(DatabaseHelper.COL_LIVRE_EXEMPLAIRES, livre.getNombreExemplaires());
        values.put(DatabaseHelper.COL_LIVRE_DISPONIBLES, livre.getExemplairesDisponibles());
        return db.insert(DatabaseHelper.TABLE_LIVRES, null, values);
    }

    public List<Livre> getTousLesLivres() {
        List<Livre> livres = new ArrayList<>();
        Cursor cursor = db.query(DatabaseHelper.TABLE_LIVRES, null, null, null, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Livre livre = new Livre();
                livre.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_ID)));
                livre.setTitre(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_TITRE)));
                livre.setAuteur(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_AUTEUR)));
                livre.setIsbn(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_ISBN)));
                livre.setCategorie(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_CATEGORIE)));
                livre.setNombreExemplaires(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_EXEMPLAIRES)));
                livre.setExemplairesDisponibles(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_DISPONIBLES)));
                livres.add(livre);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return livres;
    }

    public int modifierLivre(Livre livre) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COL_LIVRE_TITRE, livre.getTitre());
        values.put(DatabaseHelper.COL_LIVRE_AUTEUR, livre.getAuteur());
        values.put(DatabaseHelper.COL_LIVRE_ISBN, livre.getIsbn());
        values.put(DatabaseHelper.COL_LIVRE_CATEGORIE, livre.getCategorie());
        values.put(DatabaseHelper.COL_LIVRE_EXEMPLAIRES, livre.getNombreExemplaires());
        values.put(DatabaseHelper.COL_LIVRE_DISPONIBLES, livre.getExemplairesDisponibles());
        return db.update(DatabaseHelper.TABLE_LIVRES, values,
                DatabaseHelper.COL_LIVRE_ID + "=?",
                new String[]{String.valueOf(livre.getId())});
    }

    public void supprimerLivre(int id) {
        db.delete(DatabaseHelper.TABLE_LIVRES,
                DatabaseHelper.COL_LIVRE_ID + "=?",
                new String[]{String.valueOf(id)});
    }

    public List<Livre> rechercherLivres(String query) {
        List<Livre> livres = new ArrayList<>();
        String selection = DatabaseHelper.COL_LIVRE_TITRE + " LIKE ? OR " +
                DatabaseHelper.COL_LIVRE_AUTEUR + " LIKE ?";
        String[] args = {"%" + query + "%", "%" + query + "%"};
        Cursor cursor = db.query(DatabaseHelper.TABLE_LIVRES, null, selection, args, null, null, null);
        if (cursor.moveToFirst()) {
            do {
                Livre livre = new Livre();
                livre.setId(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_ID)));
                livre.setTitre(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_TITRE)));
                livre.setAuteur(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_AUTEUR)));
                livre.setIsbn(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_ISBN)));
                livre.setCategorie(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_CATEGORIE)));
                livre.setNombreExemplaires(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_EXEMPLAIRES)));
                livre.setExemplairesDisponibles(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LIVRE_DISPONIBLES)));
                livres.add(livre);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return livres;
    }
    public String getTopLivre() {
        String result = null;
        try {
            android.database.Cursor cursor = db.rawQuery(
                    "SELECT l.titre, COUNT(e.id) as nb " +
                            "FROM livres l " +
                            "JOIN emprunts e ON l.id = e.livre_id " +
                            "GROUP BY l.id " +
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