// models/Equipement.java
package hotel.models;

import java.time.LocalTime;

public class Equipement {
    private int id;
    private String nom;
    private String type;
    private int capaciteMax;
    private double prixUtilisation;
    private LocalTime horaireOuverture;
    private LocalTime horaireFermeture;
    private String statut;

    public Equipement() {}

    public Equipement(int id, String nom, String type, int capaciteMax,
                      double prixUtilisation, String statut) {
        this.id                = id;
        this.nom               = nom;
        this.type              = type;
        this.capaciteMax       = capaciteMax;
        this.prixUtilisation   = prixUtilisation;
        this.statut            = statut;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public String getNom()                      { return nom; }
    public void setNom(String nom)              { this.nom = nom; }
    public String getType()                     { return type; }
    public void setType(String t)               { this.type = t; }
    public int getCapaciteMax()                 { return capaciteMax; }
    public void setCapaciteMax(int c)           { this.capaciteMax = c; }
    public double getPrixUtilisation()          { return prixUtilisation; }
    public void setPrixUtilisation(double p)    { this.prixUtilisation = p; }
    public LocalTime getHoraireOuverture()      { return horaireOuverture; }
    public void setHoraireOuverture(LocalTime h){ this.horaireOuverture = h; }
    public LocalTime getHoraireFermeture()      { return horaireFermeture; }
    public void setHoraireFermeture(LocalTime h){ this.horaireFermeture = h; }
    public String getStatut()                   { return statut; }
    public void setStatut(String s)             { this.statut = s; }

    @Override
    public String toString() { return nom + " (" + type + ")"; }
}