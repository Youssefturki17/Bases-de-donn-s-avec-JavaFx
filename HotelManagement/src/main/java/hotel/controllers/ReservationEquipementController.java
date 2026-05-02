package hotel.controllers;

import hotel.dao.ReservationEquipementDAO;
import hotel.dao.EquipementDAO;
import hotel.dao.ClientDAO;
import hotel.dao.ReservationDAO;
import hotel.models.ReservationEquipement;
import hotel.models.Equipement;
import hotel.models.Client;
import hotel.models.Reservation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;
import java.time.LocalTime;

public class ReservationEquipementController {

    @FXML private TableView<ReservationEquipement> tableReservation;
    @FXML private TableColumn<ReservationEquipement, Integer> colId;
    @FXML private TableColumn<ReservationEquipement, String>  colEquipement;
    @FXML private TableColumn<ReservationEquipement, String>  colClient;
    @FXML private TableColumn<ReservationEquipement, LocalDate> colDate;
    @FXML private TableColumn<ReservationEquipement, LocalTime> colDebut;
    @FXML private TableColumn<ReservationEquipement, LocalTime> colFin;
    @FXML private TableColumn<ReservationEquipement, String>   colStatut;

    @FXML private ComboBox<Equipement> comboEquipement;
    @FXML private ComboBox<Client> comboClient;
    @FXML private ComboBox<Reservation> comboReservation;
    @FXML private DatePicker dateUtilisation;
    @FXML private TextField fieldHeureDebut;
    @FXML private TextField fieldHeureFin;
    @FXML private TextField fieldNbPersonnes;
    @FXML private TextField fieldMontant;
    @FXML private ComboBox<String> comboStatut;
    @FXML private Label labelTotal;

    private ReservationEquipementDAO resEquipDAO = new ReservationEquipementDAO();
    private EquipementDAO equipementDAO = new EquipementDAO();
    private ClientDAO clientDAO = new ClientDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();
    private ObservableList<ReservationEquipement> resEquipList = FXCollections.observableArrayList();
    private ReservationEquipement resEquipSelectionnee = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerCombos();
        chargerReservations();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colEquipement.setCellValueFactory(new PropertyValueFactory<>("nomEquipement"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateUtilisation"));
        colDebut.setCellValueFactory(new PropertyValueFactory<>("heureDebut"));
        colFin.setCellValueFactory(new PropertyValueFactory<>("heureFin"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    private void configurerCombos() {
        comboEquipement.setItems(
            FXCollections.observableArrayList(equipementDAO.findAll())
        );
        comboClient.setItems(
            FXCollections.observableArrayList(clientDAO.findAll())
        );
        comboReservation.setItems(
            FXCollections.observableArrayList(reservationDAO.findAll())
        );
        comboStatut.setItems(FXCollections.observableArrayList(
            "Confirmee", "En_attente", "Annulee", "Completee"
        ));
    }

    private void chargerReservations() {
        resEquipList.clear();
        resEquipList.addAll(resEquipDAO.findAll());
        tableReservation.setItems(resEquipList);
        labelTotal.setText("Total : " + resEquipList.size() + " réservation(s)");
    }

    private void configurerSelection() {
        tableReservation.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    resEquipSelectionnee = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(ReservationEquipement re) {
        comboEquipement.setValue(equipementDAO.findById(re.getEquipementId()));
        comboClient.setValue(clientDAO.findById(re.getClientId()));
        comboReservation.setValue(reservationDAO.findById(re.getReservationId()));
        dateUtilisation.setValue(re.getDateUtilisation());
        fieldHeureDebut.setText(re.getHeureDebut().toString());
        fieldHeureFin.setText(re.getHeureFin().toString());
        fieldNbPersonnes.setText(String.valueOf(re.getNbPersonnes()));
        fieldMontant.setText(String.valueOf(re.getMontant()));
        comboStatut.setValue(re.getStatut());
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        ReservationEquipement re = construireReservation();
        if (resEquipDAO.insert(re)) {
            afficherAlerte("Succès", "Réservation équipement ajoutée !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerReservations();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void modifier() {
        if (resEquipSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une réservation !", Alert.AlertType.WARNING);
            return;
        }
        ReservationEquipement re = construireReservation();
        re.setId(resEquipSelectionnee.getId());
        if (resEquipDAO.insert(re)) {
            afficherAlerte("Succès", "Réservation modifiée !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerReservations();
        }
    }

    @FXML
    public void supprimer() {
        if (resEquipSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une réservation !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Supprimer cette réservation ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (resEquipDAO.delete(resEquipSelectionnee.getId())) {
                    afficherAlerte("Succès", "Réservation supprimée !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerReservations();
                }
            }
        });
    }

    @FXML
    public void changerStatut() {
        if (resEquipSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une réservation !", Alert.AlertType.WARNING);
            return;
        }
        if (comboStatut.getValue() != null) {
            if (resEquipDAO.updateStatut(resEquipSelectionnee.getId(), comboStatut.getValue())) {
                afficherAlerte("Succès", "Statut modifié !", Alert.AlertType.INFORMATION);
                chargerReservations();
            }
        }
    }

    @FXML
    public void afficherParClient() {
        if (comboClient.getValue() == null) {
            afficherAlerte("Attention", "Sélectionnez un client !", Alert.AlertType.WARNING);
            return;
        }
        resEquipList.clear();
        resEquipList.addAll(resEquipDAO.findByClient(comboClient.getValue().getId()));
        tableReservation.setItems(resEquipList);
        labelTotal.setText("Résultats : " + resEquipList.size());
    }

    @FXML
    public void viderFormulaire() {
        comboEquipement.setValue(null);
        comboClient.setValue(null);
        comboReservation.setValue(null);
        dateUtilisation.setValue(null);
        fieldHeureDebut.clear();
        fieldHeureFin.clear();
        fieldNbPersonnes.clear();
        fieldMontant.clear();
        comboStatut.setValue(null);
        resEquipSelectionnee = null;
        tableReservation.getSelectionModel().clearSelection();
    }

    private ReservationEquipement construireReservation() {
        ReservationEquipement re = new ReservationEquipement();
        re.setEquipementId(comboEquipement.getValue().getId());
        re.setClientId(comboClient.getValue().getId());
        re.setReservationId(comboReservation.getValue().getId());
        re.setDateUtilisation(dateUtilisation.getValue());
        re.setHeureDebut(LocalTime.parse(fieldHeureDebut.getText().trim()));
        re.setHeureFin(LocalTime.parse(fieldHeureFin.getText().trim()));
        re.setNbPersonnes(Integer.parseInt(fieldNbPersonnes.getText().trim()));
        re.setMontant(Double.parseDouble(fieldMontant.getText().trim()));
        re.setStatut(comboStatut.getValue());
        return re;
    }

    private boolean validerFormulaire() {
        if (comboEquipement.getValue() == null || comboClient.getValue() == null
            || comboReservation.getValue() == null || dateUtilisation.getValue() == null
            || fieldHeureDebut.getText().isEmpty() || fieldHeureFin.getText().isEmpty()
            || fieldNbPersonnes.getText().isEmpty() || fieldMontant.getText().isEmpty()
            || comboStatut.getValue() == null) {
            afficherAlerte("Attention", "Remplissez tous les champs !", Alert.AlertType.WARNING);
            return false;
        }
        try {
            Integer.parseInt(fieldNbPersonnes.getText());
            Double.parseDouble(fieldMontant.getText());
            LocalTime.parse(fieldHeureDebut.getText());
            LocalTime.parse(fieldHeureFin.getText());
        } catch (NumberFormatException | java.time.format.DateTimeParseException e) {
            afficherAlerte("Attention", "Vérifiez les formats des heures et nombres !", Alert.AlertType.WARNING);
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
