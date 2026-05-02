package hotel.controllers;

import hotel.dao.ServiceDAO;
import hotel.dao.ReservationDAO;
import hotel.models.Service;
import hotel.models.Reservation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ServiceController {

    @FXML private TableView<Service> tableService;
    @FXML private TableColumn<Service, Integer> colId;
    @FXML private TableColumn<Service, Integer> colReservation;
    @FXML private TableColumn<Service, String>  colType;
    @FXML private TableColumn<Service, String>  colDescription;
    @FXML private TableColumn<Service, Double>  colPrix;

    @FXML private ComboBox<Reservation> comboReservation;
    @FXML private ComboBox<String> comboType;
    @FXML private TextArea fieldDescription;
    @FXML private TextField fieldPrix;
    @FXML private Label labelTotal;

    private ServiceDAO serviceDAO = new ServiceDAO();
    private ReservationDAO reservationDAO = new ReservationDAO();
    private ObservableList<Service> serviceList = FXCollections.observableArrayList();
    private Service serviceSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerCombos();
        chargerServices();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colReservation.setCellValueFactory(new PropertyValueFactory<>("reservationId"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeService"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prix"));
    }

    private void configurerCombos() {
        comboReservation.setItems(
            FXCollections.observableArrayList(reservationDAO.findAll())
        );
        comboType.setItems(FXCollections.observableArrayList(
            "Chambre", "Petit-dejeuner", "Restaurant", "SPA", "Lessive", "Blanchisserie", "Autre"
        ));
    }

    private void chargerServices() {
        serviceList.clear();
        serviceList.addAll(serviceDAO.findAll());
        tableService.setItems(serviceList);
        labelTotal.setText("Total : " + serviceList.size() + " service(s)");
    }

    private void configurerSelection() {
        tableService.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    serviceSelectionne = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(Service s) {
        comboReservation.setValue(reservationDAO.findById(s.getReservationId()));
        comboType.setValue(s.getTypeService());
        fieldDescription.setText(s.getDescription());
        fieldPrix.setText(String.valueOf(s.getPrix()));
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        Service s = construireService();
        if (serviceDAO.insert(s)) {
            afficherAlerte("Succès", "Service ajouté avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerServices();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void modifier() {
        if (serviceSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un service !", Alert.AlertType.WARNING);
            return;
        }
        Service s = construireService();
        s.setId(serviceSelectionne.getId());
        if (serviceDAO.update(s)) {
            afficherAlerte("Succès", "Service modifié avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerServices();
        } else {
            afficherAlerte("Erreur", "Erreur lors de la modification !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimer() {
        if (serviceSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un service !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Supprimer ce service ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (serviceDAO.delete(serviceSelectionne.getId())) {
                    afficherAlerte("Succès", "Service supprimé !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerServices();
                }
            }
        });
    }

    @FXML
    public void viderFormulaire() {
        comboReservation.setValue(null);
        comboType.setValue(null);
        fieldDescription.clear();
        fieldPrix.clear();
        serviceSelectionne = null;
        tableService.getSelectionModel().clearSelection();
    }

    private Service construireService() {
        Service s = new Service();
        s.setReservationId(comboReservation.getValue().getId());
        s.setTypeService(comboType.getValue());
        s.setDescription(fieldDescription.getText().trim());
        s.setPrix(Double.parseDouble(fieldPrix.getText().trim()));
        return s;
    }

    private boolean validerFormulaire() {
        if (comboReservation.getValue() == null || comboType.getValue() == null || fieldPrix.getText().isEmpty()) {
            afficherAlerte("Attention", "Remplissez tous les champs obligatoires !", Alert.AlertType.WARNING);
            return false;
        }
        try { Double.parseDouble(fieldPrix.getText()); }
        catch (NumberFormatException e) {
            afficherAlerte("Attention", "Le prix doit être un nombre !", Alert.AlertType.WARNING);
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
