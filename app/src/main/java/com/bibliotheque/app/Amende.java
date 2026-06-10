package com.bibliotheque.app;

public class Amende {
    private int id;
    private int empruntId;
    private double montant;
    private boolean paye;
    private String titreLivre;
    private String nomMembre;

    public Amende() {}

    public Amende(int empruntId, double montant) {
        this.empruntId = empruntId;
        this.montant = montant;
        this.paye = false;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getEmpruntId() { return empruntId; }
    public void setEmpruntId(int empruntId) { this.empruntId = empruntId; }

    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }

    public boolean isPaye() { return paye; }
    public void setPaye(boolean paye) { this.paye = paye; }

    public String getTitreLivre() { return titreLivre; }
    public void setTitreLivre(String titreLivre) { this.titreLivre = titreLivre; }

    public String getNomMembre() { return nomMembre; }
    public void setNomMembre(String nomMembre) { this.nomMembre = nomMembre; }
}