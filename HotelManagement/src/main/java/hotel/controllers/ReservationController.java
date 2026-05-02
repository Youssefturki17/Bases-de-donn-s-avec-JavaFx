// controllers/ReservationController.java
package hotel.controllers;

import hotel.dao.*;
import hotel.models.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

public class ReservationController {

    @FXML private TableView<Reservation>              tableReservation;
    @FXML private TableColumn<Reservation, Integer>   colId;
    @FXML private TableColumn<Reservation, String>    colClient;
    @FXML private TableColumn<Reservation, String>    colChambre;
    @FXML private TableColumn<Reservation, LocalDate> colArrivee;
    @FXML private TableColumn<Reservation, LocalDate> colDepart;
    @FXML private TableColumn<Reservation, Long>      colNbNuits;
    @FXML private TableColumn<Reservation, String>    colStatut;

    @FXML private ComboBox<Client>  comboClient;
    @FXML private ComboBox<Chambre> comboChambre;
    @FXML private DatePicker        dateArrivee;
    @FXML private DatePicker        dateDepart;
    @FXML private TextField         fieldNbPersonnes;
    @FXML private ComboBox<String>  comboStatut;
    @FXML private ComboBox<String>  comboFiltre;
    @FXML private Label             labelTotal;
    @FXML private Label             labelDispo;

    private final ReservationDAO reservationDAO = new ReservationDAO();
    private final ClientDAO      clientDAO      = new ClientDAO();
    private final ChambreDAO     chambreDAO     = new ChambreDAO();
    private ObservableList<Reservation> reservationList = FXCollections.observableArrayList();
    private Reservation reservationSelectionnee = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        // Platform.runLater garantit que les @FXML sont tous injectés avant l'accès
        Platform.runLater(() -> {
            configurerCombos();
            chargerReservations();
            configurerSelection();
        });
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colChambre.setCellValueFactory(new PropertyValueFactory<>("numeroChambre"));
        colArrivee.setCellValueFactory(new PropertyValueFactory<>("dateArrivee"));
        colDepart.setCellValueFactory(new PropertyValueFactory<>("dateDepart"));
        colNbNuits.setCellValueFactory(new PropertyValueFactory<>("nbNuits"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    private void configurerCombos() {
        // Charger tous les clients
        comboClient.setItems(FXCollections.observableArrayList(clientDAO.findAll()));

        // Charger toutes les chambres (pas seulement les disponibles)
        // pour pouvoir afficher les réservations existantes
        comboChambre.setItems(FXCollections.observableArrayList(chambreDAO.findAll()));

        comboStatut.setItems(FXCollections.observableArrayList(
            "Confirmee", "Annulee", "Terminee"
        ));
        comboFiltre.setItems(FXCollections.observableArrayList(
            "Toutes", "Confirmee", "Annulee", "Terminee"
        ));
        comboFiltre.setValue("Toutes");
    }

    @FXML
    public void chargerReservations() {
        reservationList.clear();
        String filtre = (comboFiltre != null) ? comboFiltre.getValue() : null;
        if (filtre == null || filtre.equals("Toutes")) {
            reservationList.addAll(reservationDAO.findAll());
        } else {
            reservationList.addAll(reservationDAO.findByStatut(filtre));
        }
        tableReservation.setItems(reservationList);
        if (labelTotal != null)
            labelTotal.setText("Total : " + reservationList.size() + " réservation(s)");
    }

    private void configurerSelection() {
        tableReservation.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    reservationSelectionnee = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(Reservation r) {
        // Trouver le client dans la liste
        comboClient.getItems().stream()
            .filter(c -> c.getId() == r.getClientId())
            .findFirst().ifPresent(comboClient::setValue);
        // Trouver la chambre dans la liste
        comboChambre.getItems().stream()
            .filter(c -> c.getId() == r.getChambreId())
            .findFirst().ifPresent(comboChambre::setValue);
        dateArrivee.setValue(r.getDateArrivee());
        dateDepart.setValue(r.getDateDepart());
        fieldNbPersonnes.setText(String.valueOf(r.getNbPersonnes()));
        comboStatut.setValue(r.getStatut());
    }

    @FXML
    public void verifierDisponibilite() {
        if (comboChambre.getValue() == null
            || dateArrivee.getValue() == null
            || dateDepart.getValue() == null) {
            setDispo("⚠️ Sélectionnez chambre et dates.", "#e67e22");
            return;
        }
        boolean dispo = reservationDAO.isChambreDisponible(
            comboChambre.getValue().getId(),
            dateArrivee.getValue(),
            dateDepart.getValue()
        );
        if (dispo) setDispo("✅ Chambre disponible !", "#27ae60");
        else        setDispo("❌ Chambre non disponible !", "#e74c3c");
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        Reservation r = construireReservation();
        if (!reservationDAO.isChambreDisponible(
                r.getChambreId(), r.getDateArrivee(), r.getDateDepart())) {
            afficherAlerte("Attention", "Chambre non disponible pour ces dates !", Alert.AlertType.WARNING);
            return;
        }
        if (reservationDAO.insert(r)) {
            afficherAlerte("Succès", "Réservation ajoutée avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerReservations();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void annuler() {
        if (reservationSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une réservation à annuler !", Alert.AlertType.WARNING);
            return;
        }
        if (reservationDAO.updateStatut(reservationSelectionnee.getId(), "Annulee")) {
            afficherAlerte("Succès", "Réservation annulée !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerReservations();
        } else {
            afficherAlerte("Erreur", "Impossible d'annuler la réservation.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void terminer() {
        if (reservationSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une réservation à terminer !", Alert.AlertType.WARNING);
            return;
        }
        if (reservationDAO.updateStatut(reservationSelectionnee.getId(), "Terminee")) {
            afficherAlerte("Succès", "Réservation terminée !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerReservations();
        } else {
            afficherAlerte("Erreur", "Impossible de terminer la réservation.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void filtrer() {
        chargerReservations();
    }

    @FXML
    public void viderFormulaire() {
        comboClient.setValue(null);
        comboChambre.setValue(null);
        dateArrivee.setValue(null);
        dateDepart.setValue(null);
        fieldNbPersonnes.clear();
        comboStatut.setValue(null);
        setDispo("", "#2c3e50");
        reservationSelectionnee = null;
        tableReservation.getSelectionModel().clearSelection();
    }

    private Reservation construireReservation() {
        Reservation r = new Reservation();
        r.setClientId(comboClient.getValue().getId());
        r.setChambreId(comboChambre.getValue().getId());
        r.setDateArrivee(dateArrivee.getValue());
        r.setDateDepart(dateDepart.getValue());
        r.setNbPersonnes(Integer.parseInt(fieldNbPersonnes.getText().trim()));
        r.setStatut("Confirmee");
        return r;
    }

    private boolean validerFormulaire() {
        if (comboClient.getValue() == null || comboChambre.getValue() == null
            || dateArrivee.getValue() == null || dateDepart.getValue() == null
            || fieldNbPersonnes.getText().isEmpty()) {
            afficherAlerte("Attention", "Remplissez tous les champs obligatoires !", Alert.AlertType.WARNING);
            return false;
        }
        if (!dateDepart.getValue().isAfter(dateArrivee.getValue())) {
            afficherAlerte("Attention", "La date de départ doit être après la date d'arrivée !", Alert.AlertType.WARNING);
            return false;
        }
        try { Integer.parseInt(fieldNbPersonnes.getText().trim()); }
        catch (NumberFormatException e) {
            afficherAlerte("Attention", "Nombre de personnes invalide !", Alert.AlertType.WARNING);
            return false;
        }
        return true;
    }

    private void setDispo(String msg, String color) {
        if (labelDispo != null) {
            labelDispo.setText(msg);
            labelDispo.setStyle("-fx-text-fill: " + color + "; -fx-font-weight: bold;");
        }
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}