// models/Facture.java
package hotel.models;

import java.time.LocalDate;

public class Facture {
    private int id;
    private int reservationId;
    private double montantChambre;
    private double montantServices;
    private double montantTotal;
    private LocalDate dateEmission;
    private String statutPaiement;

    // Pour affichage
    private String nomClient;
    private String numeroChambre;

    public Facture() {}

    public Facture(int id, int reservationId, double montantChambre,
                   double montantServices, double montantTotal, String statutPaiement) {
        this.id               = id;
        this.reservationId    = reservationId;
        this.montantChambre   = montantChambre;
        this.montantServices  = montantServices;
        this.montantTotal     = montantTotal;
        this.statutPaiement   = statutPaiement;
    }

    // Calcul automatique du total
    public void calculerTotal() {
        this.montantTotal = this.montantChambre + this.montantServices;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public int getReservationId()               { return reservationId; }
    public void setReservationId(int r)         { this.reservationId = r; }
    public double getMontantChambre()           { return montantChambre; }
    public void setMontantChambre(double m)     { this.montantChambre = m; }
    public double getMontantServices()          { return montantServices; }
    public void setMontantServices(double m)    { this.montantServices = m; }
    public double getMontantTotal()             { return montantTotal; }
    public void setMontantTotal(double m)       { this.montantTotal = m; }
    public LocalDate getDateEmission()          { return dateEmission; }
    public void setDateEmission(LocalDate d)    { this.dateEmission = d; }
    public String getStatutPaiement()           { return statutPaiement; }
    public void setStatutPaiement(String s)     { this.statutPaiement = s; }
    public String getNomClient()                { return nomClient; }
    public void setNomClient(String n)          { this.nomClient = n; }
    public String getNumeroChambre()            { return numeroChambre; }
    public void setNumeroChambre(String n)      { this.numeroChambre = n; }
}