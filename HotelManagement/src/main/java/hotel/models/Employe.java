// models/Employe.java
package hotel.models;

import java.time.LocalDate;

public class Employe {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String poste;
    private double salaire;
    private LocalDate dateEmbauche;
    private String statut;

    public Employe() {}

    public Employe(int id, String nom, String prenom, String poste, double salaire, String statut) {
        this.id      = id;
        this.nom     = nom;
        this.prenom  = prenom;
        this.poste   = poste;
        this.salaire = salaire;
        this.statut  = statut;
    }

    public int getId()                       { return id; }
    public void setId(int id)                { this.id = id; }
    public String getNom()                   { return nom; }
    public void setNom(String nom)           { this.nom = nom; }
    public String getPrenom()                { return prenom; }
    public void setPrenom(String p)          { this.prenom = p; }
    public String getEmail()                 { return email; }
    public void setEmail(String e)           { this.email = e; }
    public String getTelephone()             { return telephone; }
    public void setTelephone(String t)       { this.telephone = t; }
    public String getPoste()                 { return poste; }
    public void setPoste(String p)           { this.poste = p; }
    public double getSalaire()               { return salaire; }
    public void setSalaire(double s)         { this.salaire = s; }
    public LocalDate getDateEmbauche()       { return dateEmbauche; }
    public void setDateEmbauche(LocalDate d) { this.dateEmbauche = d; }
    public String getStatut()                { return statut; }
    public void setStatut(String s)          { this.statut = s; }

    public String getNomComplet() { return prenom + " " + nom; }
}