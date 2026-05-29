package com.carlocation.models;

public class Reservation {
    private int id;
    private int clientId;
    private int voitureId;
    private String dateDebut;
    private String dateFin;
    private double prixTotal;
    private String statut; // en_attente, confirmee, payee, annulee

    public Reservation() {}

    public Reservation(int id, int clientId, int voitureId, String dateDebut, String dateFin, double prixTotal, String statut) {
        this.id = id;
        this.clientId = clientId;
        this.voitureId = voitureId;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.prixTotal = prixTotal;
        this.statut = statut;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getClientId() { return clientId; }
    public void setClientId(int clientId) { this.clientId = clientId; }
    public int getVoitureId() { return voitureId; }
    public void setVoitureId(int voitureId) { this.voitureId = voitureId; }
    public String getDateDebut() { return dateDebut; }
    public void setDateDebut(String dateDebut) { this.dateDebut = dateDebut; }
    public String getDateFin() { return dateFin; }
    public void setDateFin(String dateFin) { this.dateFin = dateFin; }
    public double getPrixTotal() { return prixTotal; }
    public void setPrixTotal(double prixTotal) { this.prixTotal = prixTotal; }
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
}
