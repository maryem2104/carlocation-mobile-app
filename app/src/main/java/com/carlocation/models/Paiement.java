package com.carlocation.models;

public class Paiement {
    private int id;
    private int reservationId;
    private double montant;
    private String datePaiement;

    public Paiement() {}

    public Paiement(int id, int reservationId, double montant, String datePaiement) {
        this.id = id;
        this.reservationId = reservationId;
        this.montant = montant;
        this.datePaiement = datePaiement;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getReservationId() { return reservationId; }
    public void setReservationId(int reservationId) { this.reservationId = reservationId; }
    public double getMontant() { return montant; }
    public void setMontant(double montant) { this.montant = montant; }
    public String getDatePaiement() { return datePaiement; }
    public void setDatePaiement(String datePaiement) { this.datePaiement = datePaiement; }
}
