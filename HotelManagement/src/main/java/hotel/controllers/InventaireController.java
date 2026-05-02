// controllers/InventaireController.java
package hotel.controllers;

import hotel.dao.*;
import hotel.models.*;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class InventaireController {

    @FXML private TableView<Inventaire> tableInventaire;
    @FXML private TableColumn<Inventaire, Integer> colId;
    @FXML private TableColumn<Inventaire, String>  colCategorie;
    @FXML private TableColumn<Inventaire, String>  colProduit;
    @FXML private TableColumn<Inventaire, Integer> colStock;
    @FXML private TableColumn<Inventaire, Integer> colMin;
    @FXML private TableColumn<Inventaire, String>  colUnite;
    @FXML private TableColumn<Inventaire, Double>  colPrix;

    @FXML private ComboBox<CategorieInventaire> comboCategorie;
    @FXML private TextField fieldProduit;
    @FXML private TextField fieldStock;
    @FXML private TextField fieldMin;
    @FXML private TextField fieldUnite;
    @FXML private TextField fieldPrix;
    @FXML private TextField fieldFournisseur;
    @FXML private Label labelTotal;
    @FXML private Label labelStockBas;

    private InventaireDAO inventaireDAO;
    private CategorieInventaireDAO categorieDAO;
    private ObservableList<Inventaire> inventaireList = FXCollections.observableArrayList();
    private Inventaire inventaireSelectionne = null;

    @FXML
    public void initialize() {
        System.out.println("[InventaireController] initialize() appelé");
        try {
            configurerColonnes();
            // Platform.runLater pour garantir que tous les @FXML sont injectés
            Platform.runLater(() -> {
                try {
                    inventaireDAO = new InventaireDAO();
                    categorieDAO = new CategorieInventaireDAO();
                    configurerCombos();
                    chargerInventaire();
                    configurerSelection();
                    System.out.println("[InventaireController] Chargement terminé avec succès !");
                } catch (Exception e) {
                    System.err.println("[InventaireController] Erreur lors du chargement des données : " + e.getMessage());
                    e.printStackTrace();
                }
            });
        } catch (Exception e) {
            System.err.println("[InventaireController] Erreur dans initialize() : " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colCategorie.setCellValueFactory(new PropertyValueFactory<>("categorieNom"));
        colProduit.setCellValueFactory(new PropertyValueFactory<>("nomProduit"));
        colStock.setCellValueFactory(new PropertyValueFactory<>("quantiteStock"));
        colMin.setCellValueFactory(new PropertyValueFactory<>("quantiteMinimum"));
        colUnite.setCellValueFactory(new PropertyValueFactory<>("unite"));
        colPrix.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
    }

    private void configurerCombos() {
        if (categorieDAO != null) {
            comboCategorie.setItems(
                FXCollections.observableArrayList(categorieDAO.findAll())
            );
        }
    }

    @FXML
    public void chargerInventaire() {
        inventaireList.clear();
        if (inventaireDAO != null) {
            inventaireList.addAll(inventaireDAO.findAll());
        }
        tableInventaire.setItems(inventaireList);
        if (labelTotal != null)
            labelTotal.setText("Total : " + inventaireList.size() + " produit(s)");
        if (labelStockBas != null && inventaireDAO != null) {
            int stockBas = inventaireDAO.findStockBas().size();
            labelStockBas.setText("⚠️ Stock bas : " + stockBas + " produit(s)");
        }
    }

    private void configurerSelection() {
        tableInventaire.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    inventaireSelectionne = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(Inventaire i) {
        fieldProduit.setText(i.getNomProduit());
        fieldStock.setText(String.valueOf(i.getQuantiteStock()));
        fieldMin.setText(String.valueOf(i.getQuantiteMinimum()));
        fieldUnite.setText(i.getUnite());
        fieldPrix.setText(String.valueOf(i.getPrixUnitaire()));
        fieldFournisseur.setText(i.getFournisseur());
        // Retrouver la catégorie dans le combo
        if (comboCategorie.getItems() != null) {
            comboCategorie.getItems().stream()
                .filter(c -> c.getId() == i.getCategorieId())
                .findFirst()
                .ifPresent(comboCategorie::setValue);
        }
    }

    @FXML
    public void ajouter() {
        if (comboCategorie.getValue() == null || fieldProduit.getText().isEmpty()) {
            afficherAlerte("Attention", "Remplissez tous les champs obligatoires !", Alert.AlertType.WARNING);
            return;
        }
        try {
            Inventaire i = construireInventaire();
            if (inventaireDAO.insert(i)) {
                afficherAlerte("Succès", "Produit ajouté !", Alert.AlertType.INFORMATION);
                viderFormulaire();
                chargerInventaire();
            } else {
                afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
            }
        } catch (NumberFormatException e) {
            afficherAlerte("Attention", "Vérifiez les valeurs numériques (stock, min, prix) !", Alert.AlertType.WARNING);
        }
    }

    @FXML
    public void modifier() {
        if (inventaireSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un produit !", Alert.AlertType.WARNING);
            return;
        }
        try {
            Inventaire i = construireInventaire();
            i.setId(inventaireSelectionne.getId());
            if (inventaireDAO.update(i)) {
                afficherAlerte("Succès", "Produit modifié !", Alert.AlertType.INFORMATION);
                viderFormulaire();
                chargerInventaire();
            } else {
                afficherAlerte("Erreur", "Erreur lors de la modification !", Alert.AlertType.ERROR);
            }
        } catch (NumberFormatException e) {
            afficherAlerte("Attention", "Vérifiez les valeurs numériques !", Alert.AlertType.WARNING);
        }
    }

    @FXML
    public void supprimer() {
        if (inventaireSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un produit !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer le produit " + inventaireSelectionne.getNomProduit() + " ?");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                if (inventaireDAO.delete(inventaireSelectionne.getId())) {
                    afficherAlerte("Succès", "Produit supprimé !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerInventaire();
                }
            }
        });
    }

    @FXML
    public void afficherStockBas() {
        inventaireList.clear();
        if (inventaireDAO != null) {
            inventaireList.addAll(inventaireDAO.findStockBas());
        }
        tableInventaire.setItems(inventaireList);
        if (labelTotal != null)
            labelTotal.setText("Stock bas : " + inventaireList.size() + " produit(s)");
    }

    @FXML
    public void viderFormulaire() {
        comboCategorie.setValue(null);
        fieldProduit.clear();
        fieldStock.clear();
        fieldMin.clear();
        fieldUnite.clear();
        fieldPrix.clear();
        fieldFournisseur.clear();
        inventaireSelectionne = null;
        tableInventaire.getSelectionModel().clearSelection();
    }

    private Inventaire construireInventaire() {
        Inventaire i = new Inventaire();
        i.setCategorieId(comboCategorie.getValue().getId());
        i.setNomProduit(fieldProduit.getText().trim());
        i.setQuantiteStock(Integer.parseInt(fieldStock.getText().trim()));
        i.setQuantiteMinimum(Integer.parseInt(fieldMin.getText().trim()));
        i.setUnite(fieldUnite.getText().trim());
        i.setPrixUnitaire(Double.parseDouble(fieldPrix.getText().trim()));
        i.setFournisseur(fieldFournisseur.getText().trim());
        return i;
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}