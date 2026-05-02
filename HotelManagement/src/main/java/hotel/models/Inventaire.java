// models/Inventaire.java
package hotel.models;

import java.time.LocalDateTime;

public class Inventaire {
    private int id;
    private int categorieId;
    private String nomProduit;
    private int quantiteStock;
    private int quantiteMinimum;
    private String unite;
    private double prixUnitaire;
    private String fournisseur;
    private LocalDateTime derniereMiseAJour;

    // Pour affichage
    private String categorieNom;

    public Inventaire() {}

    public Inventaire(int id, int categorieId, String nomProduit,
                      int quantiteStock, int quantiteMinimum, String unite, double prixUnitaire) {
        this.id               = id;
        this.categorieId      = categorieId;
        this.nomProduit       = nomProduit;
        this.quantiteStock    = quantiteStock;
        this.quantiteMinimum  = quantiteMinimum;
        this.unite            = unite;
        this.prixUnitaire     = prixUnitaire;
    }

    // Vérifier si stock est bas
    public boolean isStockBas() {
        return quantiteStock <= quantiteMinimum;
    }

    public int getId()                            { return id; }
    public void setId(int id)                     { this.id = id; }
    public int getCategorieId()                   { return categorieId; }
    public void setCategorieId(int c)             { this.categorieId = c; }
    public String getNomProduit()                 { return nomProduit; }
    public void setNomProduit(String n)           { this.nomProduit = n; }
    public int getQuantiteStock()                 { return quantiteStock; }
    public void setQuantiteStock(int q)           { this.quantiteStock = q; }
    public int getQuantiteMinimum()               { return quantiteMinimum; }
    public void setQuantiteMinimum(int q)         { this.quantiteMinimum = q; }
    public String getUnite()                      { return unite; }
    public void setUnite(String u)                { this.unite = u; }
    public double getPrixUnitaire()               { return prixUnitaire; }
    public void setPrixUnitaire(double p)         { this.prixUnitaire = p; }
    public String getFournisseur()                { return fournisseur; }
    public void setFournisseur(String f)          { this.fournisseur = f; }
    public LocalDateTime getDerniereMiseAJour()   { return derniereMiseAJour; }
    public void setDerniereMiseAJour(LocalDateTime d) { this.derniereMiseAJour = d; }
    public String getCategorieNom()               { return categorieNom; }
    public void setCategorieNom(String c)         { this.categorieNom = c; }

    @Override
    public String toString() { return nomProduit; }
}