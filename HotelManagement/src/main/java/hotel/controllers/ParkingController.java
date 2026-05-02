// controllers/ParkingController.java
package hotel.controllers;

import hotel.dao.ParkingDAO;
import hotel.models.Parking;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ParkingController {

    @FXML private TableView<Parking> tableParking;
    @FXML private TableColumn<Parking, Integer> colId;
    @FXML private TableColumn<Parking, String>  colNumero;
    @FXML private TableColumn<Parking, String>  colType;
    @FXML private TableColumn<Parking, String>  colStatut;
    @FXML private TableColumn<Parking, Double>  colPrix;

    @FXML private TextField fieldNumero;
    @FXML private ComboBox<String> comboType;
    @FXML private ComboBox<String> comboStatut;
    @FXML private TextField fieldPrix;
    @FXML private ComboBox<String> comboFiltre;
    @FXML private Label labelTotal;

    private ParkingDAO parkingDAO = new ParkingDAO();
    private ObservableList<Parking> parkingList = FXCollections.observableArrayList();
    private Parking parkingSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerCombos();
        chargerParkings();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numeroPlace"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typePlace"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixNuit"));
    }

    private void configurerCombos() {
        comboType.setItems(FXCollections.observableArrayList(
            "Standard", "VIP", "Handicape"
        ));
        comboStatut.setItems(FXCollections.observableArrayList(
            "Libre", "Occupee", "Reservee"
        ));
        comboFiltre.setItems(FXCollections.observableArrayList(
            "Toutes", "Libre", "Occupee", "Reservee"
        ));
        comboFiltre.setValue("Toutes");
    }

    @FXML
    public void chargerParkings() {
        parkingList.clear();
        String filtre = comboFiltre.getValue();
        if (filtre == null || filtre.equals("Toutes")) {
            parkingList.addAll(parkingDAO.findAll());
        } else {
            parkingList.addAll(parkingDAO.findAll().stream()
                .filter(p -> p.getStatut().equals(filtre))
                .toList());
        }
        tableParking.setItems(parkingList);
        labelTotal.setText("Total : " + parkingList.size() + " place(s)");
    }

    private void configurerSelection() {
        tableParking.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    parkingSelectionne = newVal;
                    fieldNumero.setText(newVal.getNumeroPlace());
                    comboType.setValue(newVal.getTypePlace());
                    comboStatut.setValue(newVal.getStatut());
                    fieldPrix.setText(String.valueOf(newVal.getPrixNuit()));
                }
            }
        );
    }

    @FXML
    public void ajouter() {
        Parking p = construireParking();
        if (parkingDAO.insert(p)) {
            afficherAlerte("Succès", "Place ajoutée !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerParkings();
        }
    }

    @FXML
    public void modifier() {
        if (parkingSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez une place !", Alert.AlertType.WARNING);
            return;
        }
        Parking p = construireParking();
        p.setId(parkingSelectionne.getId());
        if (parkingDAO.update(p)) {
            afficherAlerte("Succès", "Place modifiée !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerParkings();
        }
    }

    @FXML
    public void supprimer() {
        if (parkingSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez une place !", Alert.AlertType.WARNING);
            return;
        }
        if (parkingDAO.delete(parkingSelectionne.getId())) {
            afficherAlerte("Succès", "Place supprimée !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerParkings();
        }
    }

    @FXML
    public void filtrer() { chargerParkings(); }

    @FXML
    public void viderFormulaire() {
        fieldNumero.clear();
        fieldPrix.clear();
        comboType.setValue(null);
        comboStatut.setValue(null);
        parkingSelectionne = null;
        tableParking.getSelectionModel().clearSelection();
    }

    private Parking construireParking() {
        Parking p = new Parking();
        p.setNumeroPlace(fieldNumero.getText().trim());
        p.setTypePlace(comboType.getValue());
        p.setStatut(comboStatut.getValue());
        p.setPrixNuit(Double.parseDouble(fieldPrix.getText().trim()));
        return p;
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}