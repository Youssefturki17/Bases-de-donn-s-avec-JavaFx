// models/MouvementStock.java
package hotel.models;

import java.time.LocalDateTime;

public class MouvementStock {
    private int id;
    private int inventaireId;
    private int employeId;
    private String typeMouvement;
    private int quantite;
    private LocalDateTime dateMouvement;
    private String motif;

    // Pour affichage
    private String nomProduit;
    private String nomEmploye;

    public MouvementStock() {}

    public MouvementStock(int inventaireId, int employeId,
                          String typeMouvement, int quantite, String motif) {
        this.inventaireId   = inventaireId;
        this.employeId      = employeId;
        this.typeMouvement  = typeMouvement;
        this.quantite       = quantite;
        this.motif          = motif;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public int getInventaireId()                { return inventaireId; }
    public void setInventaireId(int i)          { this.inventaireId = i; }
    public int getEmployeId()                   { return employeId; }
    public void setEmployeId(int e)             { this.employeId = e; }
    public String getTypeMouvement()            { return typeMouvement; }
    public void setTypeMouvement(String t)      { this.typeMouvement = t; }
    public int getQuantite()                    { return quantite; }
    public void setQuantite(int q)              { this.quantite = q; }
    public LocalDateTime getDateMouvement()     { return dateMouvement; }
    public void setDateMouvement(LocalDateTime d){ this.dateMouvement = d; }
    public String getMotif()                    { return motif; }
    public void setMotif(String m)              { this.motif = m; }
    public String getNomProduit()               { return nomProduit; }
    public void setNomProduit(String n)         { this.nomProduit = n; }
    public String getNomEmploye()               { return nomEmploye; }
    public void setNomEmploye(String n)         { this.nomEmploye = n; }
}