// models/Reservation.java
package hotel.models;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Reservation {
    private int id;
    private int clientId;
    private int chambreId;
    private LocalDate dateArrivee;
    private LocalDate dateDepart;
    private int nbPersonnes;
    private String statut;

    // Pour affichage
    private String nomClient;
    private String numeroChambre;
    private double prixNuit;

    public Reservation() {}

    public Reservation(int id, int clientId, int chambreId,
                       LocalDate dateArrivee, LocalDate dateDepart,
                       int nbPersonnes, String statut) {
        this.id          = id;
        this.clientId    = clientId;
        this.chambreId   = chambreId;
        this.dateArrivee = dateArrivee;
        this.dateDepart  = dateDepart;
        this.nbPersonnes = nbPersonnes;
        this.statut      = statut;
    }

    // Calcul automatique du nombre de nuits
    public long getNbNuits() {
        if (dateArrivee != null && dateDepart != null)
            return ChronoUnit.DAYS.between(dateArrivee, dateDepart);
        return 0;
    }

    // Calcul automatique du montant chambre
    public double getMontantChambre() {
        return getNbNuits() * prixNuit;
    }

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }
    public int getClientId()                  { return clientId; }
    public void setClientId(int c)            { this.clientId = c; }
    public int getChambreId()                 { return chambreId; }
    public void setChambreId(int c)           { this.chambreId = c; }
    public LocalDate getDateArrivee()         { return dateArrivee; }
    public void setDateArrivee(LocalDate d)   { this.dateArrivee = d; }
    public LocalDate getDateDepart()          { return dateDepart; }
    public void setDateDepart(LocalDate d)    { this.dateDepart = d; }
    public int getNbPersonnes()               { return nbPersonnes; }
    public void setNbPersonnes(int n)         { this.nbPersonnes = n; }
    public String getStatut()                 { return statut; }
    public void setStatut(String s)           { this.statut = s; }
    public String getNomClient()              { return nomClient; }
    public void setNomClient(String n)        { this.nomClient = n; }
    public String getNumeroChambre()          { return numeroChambre; }
    public void setNumeroChambre(String n)    { this.numeroChambre = n; }
    public double getPrixNuit()               { return prixNuit; }
    public void setPrixNuit(double p)         { this.prixNuit = p; }
}