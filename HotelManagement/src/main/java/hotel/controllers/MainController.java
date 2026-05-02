// controllers/MainController.java
package hotel.controllers;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;

public class MainController {

    @FXML private BorderPane mainPane;

    @FXML
    public void initialize() {
        showDashboard();
    }

    @FXML
    public void showDashboard() { loadView("dashboard.fxml"); }

    @FXML
    public void showChambres() { loadView("chambre.fxml"); }

    @FXML
    public void showClients() { loadView("client.fxml"); }

    @FXML
    public void showEmployes() { loadView("employe.fxml"); }

    @FXML
    public void showReservations() { loadView("reservation.fxml"); }

    @FXML
    public void showServices() { loadView("service.fxml"); }

    @FXML
    public void showFactures() { loadView("facture.fxml"); }

    @FXML
    public void showParking() { loadView("parking.fxml"); }

    @FXML
    public void showParkingReservations() { loadView("parking_reservation.fxml"); }

    @FXML
    public void showInventaire() { loadView("inventaire.fxml"); }

    @FXML
    public void showMouvementsStock() { loadView("mouvement_stock.fxml"); }

    @FXML
    public void showEquipements() { loadView("equipement.fxml"); }

    @FXML
    public void showReservationsEquipement() { loadView("reservation_equipement.fxml"); }

    @FXML
    public void showCategoriesInventaire() { loadView("categorie_inventaire.fxml"); }

    @FXML
    public void handleQuit() {
        Platform.exit();
    }

    private void loadView(String fxmlFile) {
        try {
            FXMLLoader loader = new FXMLLoader(
                getClass().getResource("/hotel/views/" + fxmlFile)
            );
            Pane view = loader.load();
            mainPane.setCenter(view);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}