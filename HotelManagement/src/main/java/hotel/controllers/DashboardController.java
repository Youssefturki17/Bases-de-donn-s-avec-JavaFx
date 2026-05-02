// controllers/DashboardController.java
package hotel.controllers;

import hotel.dao.*;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML private Label labelChambresDisponibles;
    @FXML private Label labelChambresOccupees;
    @FXML private Label labelTotalClients;
    @FXML private Label labelReservationsConfirmees;
    @FXML private Label labelFacturesEnAttente;
    @FXML private Label labelRevenuTotal;
    @FXML private Label labelParkingLibre;
    @FXML private Label labelStockBas;
    @FXML private Label labelEmployesActifs;

    @FXML
    public void initialize() {
        // Chargement différé pour laisser le temps à JavaFX d'injecter les labels
        Platform.runLater(this::chargerStatistiques);
    }

    @FXML
    public void actualiser() {
        chargerStatistiques();
    }

    private void chargerStatistiques() {
        try {
            ChambreDAO chambreDAO         = new ChambreDAO();
            ClientDAO clientDAO           = new ClientDAO();
            ReservationDAO reservationDAO = new ReservationDAO();
            FactureDAO factureDAO         = new FactureDAO();
            ParkingDAO parkingDAO         = new ParkingDAO();
            InventaireDAO inventaireDAO   = new InventaireDAO();
            EmployeDAO employeDAO         = new EmployeDAO();

            // Chambres
            int disponibles = chambreDAO.countByStatut("Disponible");
            int occupees    = chambreDAO.countByStatut("Occupee");
            setLabel(labelChambresDisponibles, String.valueOf(disponibles));
            setLabel(labelChambresOccupees,    String.valueOf(occupees));

            // Clients
            setLabel(labelTotalClients, String.valueOf(clientDAO.count()));

            // Réservations confirmées
            setLabel(labelReservationsConfirmees,
                     String.valueOf(reservationDAO.countByStatut("Confirmee")));

            // Factures en attente
            setLabel(labelFacturesEnAttente,
                     String.valueOf(factureDAO.findByStatut("En_attente").size()));

            // Revenu total (factures payées)
            double revenu = factureDAO.getRevenuTotal();
            setLabel(labelRevenuTotal, String.format("%.2f DT", revenu));

            // Parking libre
            setLabel(labelParkingLibre,
                     String.valueOf(parkingDAO.countByStatut("Libre")));

            // Stock bas
            setLabel(labelStockBas,
                     String.valueOf(inventaireDAO.findStockBas().size()));

            // Employés actifs
            setLabel(labelEmployesActifs, String.valueOf(employeDAO.count()));

        } catch (Exception e) {
            System.err.println("[DashboardController] Erreur chargement stats : " + e.getMessage());
            e.printStackTrace();
        }
    }

    /** Affecte une valeur à un label seulement s'il n'est pas null (protection binding FXML) */
    private void setLabel(Label label, String value) {
        if (label != null) label.setText(value);
    }
}