package com.bibliotheque.app;

public class Emprunt {
    private int id;
    private int livreId;
    private int membreId;
    private String dateEmprunt;
    private String dateRetourPrevue;
    private String statut;
    private String titreLivre;
    private String nomMembre;

    public Emprunt() {}

    public Emprunt(int livreId, int membreId, String dateEmprunt, String dateRetourPrevue) {
        this.livreId = livreId;
        this.membreId = membreId;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
        this.statut = "en_cours";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getLivreId() { return livreId; }
    public void setLivreId(int livreId) { this.livreId = livreId; }

    public int getMembreId() { return membreId; }
    public void setMembreId(int membreId) { this.membreId = membreId; }

    public String getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(String dateEmprunt) { this.dateEmprunt = dateEmprunt; }

    public String getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(String dateRetourPrevue) { this.dateRetourPrevue = dateRetourPrevue; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public String getTitreLivre() { return titreLivre; }
    public void setTitreLivre(String titreLivre) { this.titreLivre = titreLivre; }

    public String getNomMembre() { return nomMembre; }
    public void setNomMembre(String nomMembre) { this.nomMembre = nomMembre; }
}