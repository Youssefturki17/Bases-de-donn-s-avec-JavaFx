// models/ReservationEquipement.java
package hotel.models;

import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationEquipement {
    private int id;
    private int equipementId;
    private int clientId;
    private int reservationId;
    private LocalDate dateUtilisation;
    private LocalTime heureDebut;
    private LocalTime heureFin;
    private int nbPersonnes;
    private double montant;
    private String statut;

    // Pour affichage
    private String nomEquipement;
    private String nomClient;

    public ReservationEquipement() {}

    public int getId()                           { return id; }
    public void setId(int id)                    { this.id = id; }
    public int getEquipementId()                 { return equipementId; }
    public void setEquipementId(int e)           { this.equipementId = e; }
    public int getClientId()                     { return clientId; }
    public void setClientId(int c)               { this.clientId = c; }
    public int getReservationId()                { return reservationId; }
    public void setReservationId(int r)          { this.reservationId = r; }
    public LocalDate getDateUtilisation()        { return dateUtilisation; }
    public void setDateUtilisation(LocalDate d)  { this.dateUtilisation = d; }
    public LocalTime getHeureDebut()             { return heureDebut; }
    public void setHeureDebut(LocalTime h)       { this.heureDebut = h; }
    public LocalTime getHeureFin()               { return heureFin; }
    public void setHeureFin(LocalTime h)         { this.heureFin = h; }
    public int getNbPersonnes()                  { return nbPersonnes; }
    public void setNbPersonnes(int n)            { this.nbPersonnes = n; }
    public double getMontant()                   { return montant; }
    public void setMontant(double m)             { this.montant = m; }
    public String getStatut()                    { return statut; }
    public void setStatut(String s)              { this.statut = s; }
    public String getNomEquipement()             { return nomEquipement; }
    public void setNomEquipement(String n)       { this.nomEquipement = n; }
    public String getNomClient()                 { return nomClient; }
    public void setNomClient(String n)           { this.nomClient = n; }
}