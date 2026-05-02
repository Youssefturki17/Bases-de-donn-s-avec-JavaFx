// models/Service.java
package hotel.models;

import java.time.LocalDateTime;

public class Service {
    private int id;
    private int reservationId;
    private String typeService;
    private String description;
    private double prix;
    private LocalDateTime dateService;

    public Service() {}

    public Service(int id, int reservationId, String typeService, String description, double prix) {
        this.id            = id;
        this.reservationId = reservationId;
        this.typeService   = typeService;
        this.description   = description;
        this.prix          = prix;
    }

    public int getId()                          { return id; }
    public void setId(int id)                   { this.id = id; }
    public int getReservationId()               { return reservationId; }
    public void setReservationId(int r)         { this.reservationId = r; }
    public String getTypeService()              { return typeService; }
    public void setTypeService(String t)        { this.typeService = t; }
    public String getDescription()              { return description; }
    public void setDescription(String d)        { this.description = d; }
    public double getPrix()                     { return prix; }
    public void setPrix(double p)               { this.prix = p; }
    public LocalDateTime getDateService()       { return dateService; }
    public void setDateService(LocalDateTime d) { this.dateService = d; }
}