package hotel.controllers;

import hotel.dao.CategorieInventaireDAO;
import hotel.models.CategorieInventaire;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class CategorieInventaireController {

    @FXML private TableView<CategorieInventaire> tableCategorie;
    @FXML private TableColumn<CategorieInventaire, Integer> colId;
    @FXML private TableColumn<CategorieInventaire, String>  colNom;

    @FXML private TextField fieldNom;
    @FXML private TextField fieldRecherche;
    @FXML private Label labelTotal;

    private CategorieInventaireDAO categorieDAO = new CategorieInventaireDAO();
    private ObservableList<CategorieInventaire> categorieList = FXCollections.observableArrayList();
    private CategorieInventaire categorieSelectionnee = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerCategories();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
    }

    private void chargerCategories() {
        categorieList.clear();
        categorieList.addAll(categorieDAO.findAll());
        tableCategorie.setItems(categorieList);
        labelTotal.setText("Total : " + categorieList.size() + " catégorie(s)");
    }

    private void configurerSelection() {
        tableCategorie.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    categorieSelectionnee = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(CategorieInventaire c) {
        fieldNom.setText(c.getNom());
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        CategorieInventaire c = construireCategorie();
        if (categorieDAO.insert(c)) {
            afficherAlerte("Succès", "Catégorie ajoutée avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerCategories();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void modifier() {
        if (categorieSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une catégorie !", Alert.AlertType.WARNING);
            return;
        }
        CategorieInventaire c = construireCategorie();
        c.setId(categorieSelectionnee.getId());
        if (categorieDAO.update(c)) {
            afficherAlerte("Succès", "Catégorie modifiée avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerCategories();
        } else {
            afficherAlerte("Erreur", "Erreur lors de la modification !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimer() {
        if (categorieSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une catégorie !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Supprimer la catégorie " + categorieSelectionnee.getNom() + " ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (categorieDAO.delete(categorieSelectionnee.getId())) {
                    afficherAlerte("Succès", "Catégorie supprimée !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerCategories();
                }
            }
        });
    }

    @FXML
    public void rechercher() {
        String keyword = fieldRecherche.getText().trim();
        if (keyword.isEmpty()) {
            chargerCategories();
        } else {
            categorieList.clear();
            categorieList.addAll(categorieDAO.findAll().stream()
                .filter(c -> c.getNom().toLowerCase().contains(keyword.toLowerCase()))
                .toList());
            tableCategorie.setItems(categorieList);
            labelTotal.setText("Résultats : " + categorieList.size());
        }
    }

    @FXML
    public void viderFormulaire() {
        fieldNom.clear();
        fieldRecherche.clear();
        categorieSelectionnee = null;
        tableCategorie.getSelectionModel().clearSelection();
    }

    private CategorieInventaire construireCategorie() {
        CategorieInventaire c = new CategorieInventaire();
        c.setNom(fieldNom.getText().trim());
        return c;
    }

    private boolean validerFormulaire() {
        if (fieldNom.getText().isEmpty()) {
            afficherAlerte("Attention", "Le nom est obligatoire !", Alert.AlertType.WARNING);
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
