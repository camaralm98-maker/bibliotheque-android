package com.bibliotheque.app;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.ArrayList;
import java.util.List;

public class CategorieDAO {
    private DatabaseHelper dbHelper;
    private SQLiteDatabase db;

    public CategorieDAO(Context context) {
        dbHelper = new DatabaseHelper(context);
    }

    public void open() {
        db = dbHelper.getWritableDatabase();
    }

    public void close() {
        dbHelper.close();
    }

    public void creerTableSiNecessaire() {
        db.execSQL("CREATE TABLE IF NOT EXISTS categories (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "nom TEXT NOT NULL UNIQUE, " +
                "description TEXT)");
    }

    public long ajouterCategorie(Categorie categorie) {
        ContentValues values = new ContentValues();
        values.put("nom", categorie.getNom());
        values.put("description", categorie.getDescription());
        return db.insert("categories", null, values);
    }

    public List<Categorie> getToutesLesCategories() {
        List<Categorie> categories = new ArrayList<>();
        Cursor cursor = db.rawQuery("SELECT * FROM categories ORDER BY nom", null);
        if (cursor.moveToFirst()) {
            do {
                Categorie categorie = new Categorie();
                categorie.setId(cursor.getInt(cursor.getColumnIndexOrThrow("id")));
                categorie.setNom(cursor.getString(cursor.getColumnIndexOrThrow("nom")));
                categorie.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                categories.add(categorie);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return categories;
    }

    public int modifierCategorie(Categorie categorie) {
        ContentValues values = new ContentValues();
        values.put("nom", categorie.getNom());
        values.put("description", categorie.getDescription());
        return db.update("categories", values, "id=?",
                new String[]{String.valueOf(categorie.getId())});
    }

    public void supprimerCategorie(int id) {
        db.delete("categories", "id=?", new String[]{String.valueOf(id)});
    }
}