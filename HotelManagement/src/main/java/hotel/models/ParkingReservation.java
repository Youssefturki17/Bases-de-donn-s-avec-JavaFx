// models/ParkingReservation.java
package hotel.models;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class ParkingReservation {
    private int id;
    private int parkingId;
    private int reservationId;
    private String immatriculation;
    private LocalDate dateDebut;
    private LocalDate dateFin;
    private double montant;

    // Pour affichage
    private String numeroPlace;
    private String nomClient;

    public ParkingReservation() {}

    // Calcul automatique du montant
    public long getNbJours() {
        if (dateDebut != null && dateFin != null)
            return ChronoUnit.DAYS.between(dateDebut, dateFin);
        return 0;
    }

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }
    public int getParkingId()                 { return parkingId; }
    public void setParkingId(int p)           { this.parkingId = p; }
    public int getReservationId()             { return reservationId; }
    public void setReservationId(int r)       { this.reservationId = r; }
    public String getImmatriculation()        { return immatriculation; }
    public void setImmatriculation(String i)  { this.immatriculation = i; }
    public LocalDate getDateDebut()           { return dateDebut; }
    public void setDateDebut(LocalDate d)     { this.dateDebut = d; }
    public LocalDate getDateFin()             { return dateFin; }
    public void setDateFin(LocalDate d)       { this.dateFin = d; }
    public double getMontant()                { return montant; }
    public void setMontant(double m)          { this.montant = m; }
    public String getNumeroPlace()            { return numeroPlace; }
    public void setNumeroPlace(String n)      { this.numeroPlace = n; }
    public String getNomClient()              { return nomClient; }
    public void setNomClient(String n)        { this.nomClient = n; }
}