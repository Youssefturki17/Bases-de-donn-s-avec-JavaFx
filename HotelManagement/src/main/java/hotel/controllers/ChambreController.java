// controllers/ChambreController.java
package hotel.controllers;

import hotel.dao.ChambreDAO;
import hotel.models.Chambre;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ChambreController {

    // Table
    @FXML private TableView<Chambre> tableChambre;
    @FXML private TableColumn<Chambre, Integer> colId;
    @FXML private TableColumn<Chambre, String>  colNumero;
    @FXML private TableColumn<Chambre, String>  colType;
    @FXML private TableColumn<Chambre, Double>  colPrix;
    @FXML private TableColumn<Chambre, Integer> colCapacite;
    @FXML private TableColumn<Chambre, String>  colStatut;

    // Formulaire
    @FXML private TextField fieldNumero;
    @FXML private ComboBox<String> comboType;
    @FXML private TextField fieldPrix;
    @FXML private TextField fieldCapacite;
    @FXML private ComboBox<String> comboStatut;
    @FXML private TextArea fieldDescription;

    // Filtre
    @FXML private ComboBox<String> comboFiltre;
    @FXML private Label labelTotal;

    private ChambreDAO chambreDAO = new ChambreDAO();
    private ObservableList<Chambre> chambreList = FXCollections.observableArrayList();
    private Chambre chambreSelectionnee = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerCombos();
        chargerChambres();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNumero.setCellValueFactory(new PropertyValueFactory<>("numero"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixNuit"));
        colCapacite.setCellValueFactory(new PropertyValueFactory<>("capacite"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    private void configurerCombos() {
        comboType.setItems(FXCollections.observableArrayList(
            "Simple", "Double", "Suite"
        ));
        comboStatut.setItems(FXCollections.observableArrayList(
            "Disponible", "Occupee", "Maintenance"
        ));
        comboFiltre.setItems(FXCollections.observableArrayList(
            "Toutes", "Disponible", "Occupee", "Maintenance"
        ));
        comboFiltre.setValue("Toutes");
    }

    @FXML
    public void chargerChambres() {
        chambreList.clear();
        String filtre = comboFiltre.getValue();
        if (filtre == null || filtre.equals("Toutes")) {
            chambreList.addAll(chambreDAO.findAll());
        } else {
            chambreList.addAll(chambreDAO.findAll().stream()
                .filter(c -> c.getStatut().equals(filtre))
                .toList());
        }
        tableChambre.setItems(chambreList);
        labelTotal.setText("Total : " + chambreList.size() + " chambre(s)");
    }

    private void configurerSelection() {
        tableChambre.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    chambreSelectionnee = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(Chambre c) {
        fieldNumero.setText(c.getNumero());
        comboType.setValue(c.getType());
        fieldPrix.setText(String.valueOf(c.getPrixNuit()));
        fieldCapacite.setText(String.valueOf(c.getCapacite()));
        comboStatut.setValue(c.getStatut());
        fieldDescription.setText(c.getDescription());
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        Chambre c = construireChambre();
        if (chambreDAO.insert(c)) {
            afficherAlerte("Succès", "Chambre ajoutée avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerChambres();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void modifier() {
        if (chambreSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une chambre !", Alert.AlertType.WARNING);
            return;
        }
        if (!validerFormulaire()) return;
        Chambre c = construireChambre();
        c.setId(chambreSelectionnee.getId());
        if (chambreDAO.update(c)) {
            afficherAlerte("Succès", "Chambre modifiée avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerChambres();
        } else {
            afficherAlerte("Erreur", "Erreur lors de la modification !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimer() {
        if (chambreSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une chambre !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Supprimer la chambre " + chambreSelectionnee.getNumero() + " ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (chambreDAO.delete(chambreSelectionnee.getId())) {
                    afficherAlerte("Succès", "Chambre supprimée !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerChambres();
                }
            }
        });
    }

    @FXML
    public void filtrer() { chargerChambres(); }

    @FXML
    public void viderFormulaire() {
        fieldNumero.clear();
        comboType.setValue(null);
        fieldPrix.clear();
        fieldCapacite.clear();
        comboStatut.setValue(null);
        fieldDescription.clear();
        chambreSelectionnee = null;
        tableChambre.getSelectionModel().clearSelection();
    }

    private Chambre construireChambre() {
        Chambre c = new Chambre();
        c.setNumero(fieldNumero.getText().trim());
        c.setType(comboType.getValue());
        c.setPrixNuit(Double.parseDouble(fieldPrix.getText().trim()));
        c.setCapacite(Integer.parseInt(fieldCapacite.getText().trim()));
        c.setStatut(comboStatut.getValue());
        c.setDescription(fieldDescription.getText().trim());
        return c;
    }

    private boolean validerFormulaire() {
        if (fieldNumero.getText().isEmpty() || comboType.getValue() == null
            || fieldPrix.getText().isEmpty() || fieldCapacite.getText().isEmpty()
            || comboStatut.getValue() == null) {
            afficherAlerte("Attention", "Remplissez tous les champs obligatoires !", Alert.AlertType.WARNING);
            return false;
        }
        try {
            Double.parseDouble(fieldPrix.getText());
            Integer.parseInt(fieldCapacite.getText());
        } catch (NumberFormatException e) {
            afficherAlerte("Attention", "Prix et capacité doivent être des nombres !", Alert.AlertType.WARNING);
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