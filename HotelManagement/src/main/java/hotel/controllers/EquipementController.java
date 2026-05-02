// controllers/EquipementController.java
package hotel.controllers;

import hotel.dao.EquipementDAO;
import hotel.models.Equipement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class EquipementController {

    @FXML private TableView<Equipement> tableEquipement;
    @FXML private TableColumn<Equipement, Integer> colId;
    @FXML private TableColumn<Equipement, String>  colNom;
    @FXML private TableColumn<Equipement, String>  colType;
    @FXML private TableColumn<Equipement, Integer> colCapacite;
    @FXML private TableColumn<Equipement, Double>  colPrix;
    @FXML private TableColumn<Equipement, String>  colStatut;

    @FXML private TextField fieldNom;
    @FXML private ComboBox<String> comboType;
    @FXML private TextField fieldCapacite;
    @FXML private TextField fieldPrix;
    @FXML private TextField fieldOuverture;
    @FXML private TextField fieldFermeture;
    @FXML private ComboBox<String> comboStatut;
    @FXML private Label labelTotal;

    private EquipementDAO equipementDAO = new EquipementDAO();
    private ObservableList<Equipement> equipementList = FXCollections.observableArrayList();
    private Equipement equipementSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerCombos();
        chargerEquipements();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colCapacite.setCellValueFactory(new PropertyValueFactory<>("capaciteMax"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixUtilisation"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    private void configurerCombos() {
        comboType.setItems(FXCollections.observableArrayList(
            "Piscine", "Salle_de_sport", "Spa", "Sauna", "Tennis"
        ));
        comboStatut.setItems(FXCollections.observableArrayList(
            "Disponible", "Ferme", "Maintenance"
        ));
    }

    private void chargerEquipements() {
        equipementList.clear();
        equipementList.addAll(equipementDAO.findAll());
        tableEquipement.setItems(equipementList);
        labelTotal.setText("Total : " + equipementList.size() + " équipement(s)");
    }

    private void configurerSelection() {
        tableEquipement.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    equipementSelectionne = newVal;
                    fieldNom.setText(newVal.getNom());
                    comboType.setValue(newVal.getType());
                    fieldCapacite.setText(String.valueOf(newVal.getCapaciteMax()));
                    fieldPrix.setText(String.valueOf(newVal.getPrixUtilisation()));
                    comboStatut.setValue(newVal.getStatut());
                }
            }
        );
    }

    @FXML
    public void ajouter() {
        Equipement e = construireEquipement();
        if (equipementDAO.insert(e)) {
            afficherAlerte("Succès", "Équipement ajouté !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerEquipements();
        }
    }

    @FXML
    public void modifier() {
        if (equipementSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un équipement !", Alert.AlertType.WARNING);
            return;
        }
        Equipement e = construireEquipement();
        e.setId(equipementSelectionne.getId());
        if (equipementDAO.update(e)) {
            afficherAlerte("Succès", "Équipement modifié !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerEquipements();
        }
    }

    @FXML
    public void supprimer() {
        if (equipementSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un équipement !", Alert.AlertType.WARNING);
            return;
        }
        if (equipementDAO.delete(equipementSelectionne.getId())) {
            afficherAlerte("Succès", "Équipement supprimé !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerEquipements();
        }
    }

    @FXML
    public void viderFormulaire() {
        fieldNom.clear(); fieldCapacite.clear();
        fieldPrix.clear(); fieldOuverture.clear(); fieldFermeture.clear();
        comboType.setValue(null); comboStatut.setValue(null);
        equipementSelectionne = null;
        tableEquipement.getSelectionModel().clearSelection();
    }

    private Equipement construireEquipement() {
        Equipement e = new Equipement();
        e.setNom(fieldNom.getText().trim());
        e.setType(comboType.getValue());
        e.setCapaciteMax(Integer.parseInt(fieldCapacite.getText().trim()));
        e.setPrixUtilisation(Double.parseDouble(fieldPrix.getText().trim()));
        e.setStatut(comboStatut.getValue());
        return e;
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setContentText(message);
        alert.showAndWait();
    }
}