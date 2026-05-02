// models/Chambre.java
package hotel.models;

public class Chambre {
    private int id;
    private String numero;
    private String type;
    private double prixNuit;
    private int capacite;
    private String statut;
    private String description;

    public Chambre() {}

    public Chambre(int id, String numero, String type, double prixNuit, int capacite, String statut) {
        this.id          = id;
        this.numero      = numero;
        this.type        = type;
        this.prixNuit    = prixNuit;
        this.capacite    = capacite;
        this.statut      = statut;
    }

    // Getters & Setters
    public int getId()               { return id; }
    public void setId(int id)        { this.id = id; }

    public String getNumero()              { return numero; }
    public void setNumero(String numero)   { this.numero = numero; }

    public String getType()                { return type; }
    public void setType(String type)       { this.type = type; }

    public double getPrixNuit()            { return prixNuit; }
    public void setPrixNuit(double p)      { this.prixNuit = p; }

    public int getCapacite()               { return capacite; }
    public void setCapacite(int c)         { this.capacite = c; }

    public String getStatut()              { return statut; }
    public void setStatut(String s)        { this.statut = s; }

    public String getDescription()         { return description; }
    public void setDescription(String d)   { this.description = d; }

    @Override
    public String toString() {
        return numero + " (" + type + ")";
    }
}