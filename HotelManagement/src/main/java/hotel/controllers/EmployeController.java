// controllers/EmployeController.java
package hotel.controllers;

import hotel.dao.EmployeDAO;
import hotel.models.Employe;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class EmployeController {

    @FXML private TableView<Employe> tableEmploye;
    @FXML private TableColumn<Employe, Integer> colId;
    @FXML private TableColumn<Employe, String>  colNom;
    @FXML private TableColumn<Employe, String>  colPrenom;
    @FXML private TableColumn<Employe, String>  colPoste;
    @FXML private TableColumn<Employe, Double>  colSalaire;
    @FXML private TableColumn<Employe, String>  colStatut;

    @FXML private TextField fieldNom;
    @FXML private TextField fieldPrenom;
    @FXML private TextField fieldEmail;
    @FXML private TextField fieldTelephone;
    @FXML private ComboBox<String> comboPoste;
    @FXML private TextField fieldSalaire;
    @FXML private ComboBox<String> comboStatut;
    @FXML private TextField fieldRecherche;
    @FXML private Label labelTotal;

    private EmployeDAO employeDAO = new EmployeDAO();
    private ObservableList<Employe> employeList = FXCollections.observableArrayList();
    private Employe employeSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerCombos();
        chargerEmployes();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colPoste.setCellValueFactory(new PropertyValueFactory<>("poste"));
        colSalaire.setCellValueFactory(new PropertyValueFactory<>("salaire"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statut"));
    }

    private void configurerCombos() {
        comboPoste.setItems(FXCollections.observableArrayList(
            "Receptionniste", "Femme_de_chambre", "Manager", "Cuisinier", "Vigile"
        ));
        comboStatut.setItems(FXCollections.observableArrayList(
            "Actif", "Conge", "Inactif"
        ));
    }

    @FXML
    public void chargerEmployes() {
        employeList.clear();
        employeList.addAll(employeDAO.findAll());
        tableEmploye.setItems(employeList);
        labelTotal.setText("Total : " + employeList.size() + " employé(s)");
    }

    private void configurerSelection() {
        tableEmploye.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    employeSelectionne = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(Employe e) {
        fieldNom.setText(e.getNom());
        fieldPrenom.setText(e.getPrenom());
        fieldEmail.setText(e.getEmail());
        fieldTelephone.setText(e.getTelephone());
        comboPoste.setValue(e.getPoste());
        fieldSalaire.setText(String.valueOf(e.getSalaire()));
        comboStatut.setValue(e.getStatut());
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        Employe e = construireEmploye();
        if (employeDAO.insert(e)) {
            afficherAlerte("Succès", "Employé ajouté avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerEmployes();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void modifier() {
        if (employeSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un employé !", Alert.AlertType.WARNING);
            return;
        }
        Employe e = construireEmploye();
        e.setId(employeSelectionne.getId());
        if (employeDAO.update(e)) {
            afficherAlerte("Succès", "Employé modifié avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerEmployes();
        } else {
            afficherAlerte("Erreur", "Erreur lors de la modification !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimer() {
        if (employeSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un employé !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setContentText("Supprimer l'employé " + employeSelectionne.getNomComplet() + " ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (employeDAO.delete(employeSelectionne.getId())) {
                    afficherAlerte("Succès", "Employé supprimé !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerEmployes();
                }
            }
        });
    }

    @FXML
    public void rechercher() {
        String keyword = fieldRecherche.getText().trim();
        employeList.clear();
        if (keyword.isEmpty()) {
            employeList.addAll(employeDAO.findAll());
        } else {
            employeList.addAll(employeDAO.search(keyword));
        }
        tableEmploye.setItems(employeList);
        labelTotal.setText("Résultats : " + employeList.size());
    }

    @FXML
    public void viderFormulaire() {
        fieldNom.clear(); fieldPrenom.clear();
        fieldEmail.clear(); fieldTelephone.clear();
        fieldSalaire.clear(); fieldRecherche.clear();
        comboPoste.setValue(null); comboStatut.setValue(null);
        employeSelectionne = null;
        tableEmploye.getSelectionModel().clearSelection();
    }

    private Employe construireEmploye() {
        Employe e = new Employe();
        e.setNom(fieldNom.getText().trim());
        e.setPrenom(fieldPrenom.getText().trim());
        e.setEmail(fieldEmail.getText().trim());
        e.setTelephone(fieldTelephone.getText().trim());
        e.setPoste(comboPoste.getValue());
        e.setSalaire(Double.parseDouble(fieldSalaire.getText().trim()));
        e.setStatut(comboStatut.getValue());
        return e;
    }

    private boolean validerFormulaire() {
        if (fieldNom.getText().isEmpty() || fieldPrenom.getText().isEmpty()
            || comboPoste.getValue() == null || fieldSalaire.getText().isEmpty()) {
            afficherAlerte("Attention", "Remplissez tous les champs obligatoires !", Alert.AlertType.WARNING);
            return false;
        }
        try { Double.parseDouble(fieldSalaire.getText()); }
        catch (NumberFormatException e) {
            afficherAlerte("Attention", "Le salaire doit être un nombre !", Alert.AlertType.WARNING);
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