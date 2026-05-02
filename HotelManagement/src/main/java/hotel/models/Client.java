// models/Client.java
package hotel.models;

import java.time.LocalDate;

public class Client {
    private int id;
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String nationalite;
    private LocalDate dateInscription;

    public Client() {}

    public Client(int id, String nom, String prenom, String email, String telephone, String nationalite) {
        this.id          = id;
        this.nom         = nom;
        this.prenom      = prenom;
        this.email       = email;
        this.telephone   = telephone;
        this.nationalite = nationalite;
    }

    public int getId()                        { return id; }
    public void setId(int id)                 { this.id = id; }

    public String getNom()                    { return nom; }
    public void setNom(String nom)            { this.nom = nom; }

    public String getPrenom()                 { return prenom; }
    public void setPrenom(String prenom)      { this.prenom = prenom; }

    public String getEmail()                  { return email; }
    public void setEmail(String email)        { this.email = email; }

    public String getTelephone()              { return telephone; }
    public void setTelephone(String tel)      { this.telephone = tel; }

    public String getNationalite()            { return nationalite; }
    public void setNationalite(String nat)    { this.nationalite = nat; }

    public LocalDate getDateInscription()     { return dateInscription; }
    public void setDateInscription(LocalDate d) { this.dateInscription = d; }

    public String getNomComplet() { return prenom + " " + nom; }

    @Override
    public String toString() { return getNomComplet(); }
}