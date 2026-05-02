// models/Parking.java
package hotel.models;

public class Parking {
    private int id;
    private String numeroPlace;
    private String typePlace;
    private String statut;
    private double prixNuit;

    public Parking() {}

    public Parking(int id, String numeroPlace, String typePlace, String statut, double prixNuit) {
        this.id          = id;
        this.numeroPlace = numeroPlace;
        this.typePlace   = typePlace;
        this.statut      = statut;
        this.prixNuit    = prixNuit;
    }

    public int getId()                      { return id; }
    public void setId(int id)               { this.id = id; }
    public String getNumeroPlace()          { return numeroPlace; }
    public void setNumeroPlace(String n)    { this.numeroPlace = n; }
    public String getTypePlace()            { return typePlace; }
    public void setTypePlace(String t)      { this.typePlace = t; }
    public String getStatut()               { return statut; }
    public void setStatut(String s)         { this.statut = s; }
    public double getPrixNuit()             { return prixNuit; }
    public void setPrixNuit(double p)       { this.prixNuit = p; }

    @Override
    public String toString() { return "Place " + numeroPlace + " (" + typePlace + ")"; }
}