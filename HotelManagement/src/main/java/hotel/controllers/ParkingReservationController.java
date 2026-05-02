package hotel.controllers;

import hotel.dao.ParkingReservationDAO;
import hotel.dao.ParkingDAO;
import hotel.dao.ReservationDAO;
import hotel.models.ParkingReservation;
import hotel.models.Parking;
import hotel.models.Reservation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

public class ParkingReservationController {

    @FXML private TableView<ParkingReservation> tableParking;
    @FXML private TableColumn<ParkingReservation, Integer> colId;
    @FXML private TableColumn<ParkingReservation, String>  colPlace;
    @FXML private TableColumn<ParkingReservation, String>  colClient;
    @FXML private TableColumn<ParkingReservation, String>  colImmatriculation;
    @FXML private TableColumn<ParkingReservation, LocalDate> colDebut;
    @FXML private TableColumn<ParkingReservation, LocalDate> colFin;
    @FXML private TableColumn<ParkingReservation, Double>   colMontant;

    @FXML private ComboBox<Parking> comboParking;
    @FXML private ComboBox<Reservation> comboReservation;
    @FXML private TextField fieldImmatriculation;
    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private TextField fieldMontant;
    @FXML private Label labelTotal;

    private ParkingReservationDAO parkingResDAO = new ParkingReservationDAO();
    private ParkingDAO parkingDAO = new ParkingDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();
    private ObservableList<ParkingReservation> parkingResList = FXCollections.observableArrayList();
    private ParkingReservation parkingSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerCombos();
        chargerReservations();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPlace.setCellValueFactory(new PropertyValueFactory<>("numeroPlace"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colImmatriculation.setCellValueFactory(new PropertyValueFactory<>("immatriculation"));
        colDebut.setCellValueFactory(new PropertyValueFactory<>("dateDebut"));
        colFin.setCellValueFactory(new PropertyValueFactory<>("dateFin"));
        colMontant.setCellValueFactory(new PropertyValueFactory<>("montant"));
    }

    private void configurerCombos() {
        comboParking.setItems(
            FXCollections.observableArrayList(parkingDAO.findAll())
        );
        comboReservation.setItems(
            FXCollections.observableArrayList(reservationDAO.findAll())
        );
    }

    private void chargerReservations() {
        parkingResList.clear();
        parkingResList.addAll(parkingResDAO.findAll());
        tableParking.setItems(parkingResList);
        labelTotal.setText("Total : " + parkingResList.size() + " réservation(s)");
    }

    private void configurerSelection() {
        tableParking.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    parkingSelectionne = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(ParkingReservation pr) {
        comboParking.setValue(parkingDAO.findById(pr.getParkingId()));
        comboReservation.setValue(reservationDAO.findById(pr.getReservationId()));
        fieldImmatriculation.setText(pr.getImmatriculation());
        dateDebut.setValue(pr.getDateDebut());
        dateFin.setValue(pr.getDateFin());
        fieldMontant.setText(String.valueOf(pr.getMontant()));
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        ParkingReservation pr = construireParkingRes();
        if (parkingResDAO.insert(pr)) {
            afficherAlerte("Succès", "Réservation parking ajoutée !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerReservations();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimer() {
        if (parkingSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez une réservation !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Supprimer cette réservation parking ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (parkingResDAO.delete(parkingSelectionne.getId())) {
                    afficherAlerte("Succès", "Réservation supprimée !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerReservations();
                }
            }
        });
    }

    @FXML
    public void calculerMontant() {
        if (dateDebut.getValue() != null && dateFin.getValue() != null 
            && comboParking.getValue() != null) {
            long nbJours = java.time.temporal.ChronoUnit.DAYS.between(
                dateDebut.getValue(), dateFin.getValue()
            );
            double montant = nbJours * comboParking.getValue().getPrixNuit();
            fieldMontant.setText(String.valueOf(montant));
        }
    }

    @FXML
    public void viderFormulaire() {
        comboParking.setValue(null);
        comboReservation.setValue(null);
        fieldImmatriculation.clear();
        dateDebut.setValue(null);
        dateFin.setValue(null);
        fieldMontant.clear();
        parkingSelectionne = null;
        tableParking.getSelectionModel().clearSelection();
    }

    private ParkingReservation construireParkingRes() {
        ParkingReservation pr = new ParkingReservation();
        pr.setParkingId(comboParking.getValue().getId());
        pr.setReservationId(comboReservation.getValue().getId());
        pr.setImmatriculation(fieldImmatriculation.getText().trim());
        pr.setDateDebut(dateDebut.getValue());
        pr.setDateFin(dateFin.getValue());
        pr.setMontant(Double.parseDouble(fieldMontant.getText().trim()));
        return pr;
    }

    private boolean validerFormulaire() {
        if (comboParking.getValue() == null || comboReservation.getValue() == null
            || fieldImmatriculation.getText().isEmpty() || dateDebut.getValue() == null
            || dateFin.getValue() == null || fieldMontant.getText().isEmpty()) {
            afficherAlerte("Attention", "Remplissez tous les champs !", Alert.AlertType.WARNING);
            return false;
        }
        try { Double.parseDouble(fieldMontant.getText()); }
        catch (NumberFormatException e) {
            afficherAlerte("Attention", "Le montant doit être un nombre !", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
