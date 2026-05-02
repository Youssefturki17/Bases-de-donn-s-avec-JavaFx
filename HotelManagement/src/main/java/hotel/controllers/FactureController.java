// controllers/FactureController.java
package hotel.controllers;

import hotel.dao.FactureDAO;
import hotel.models.Facture;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDate;

public class FactureController {

    @FXML private TableView<Facture>              tableFacture;
    @FXML private TableColumn<Facture, Integer>   colId;
    @FXML private TableColumn<Facture, String>    colClient;
    @FXML private TableColumn<Facture, String>    colChambre;
    @FXML private TableColumn<Facture, Double>    colMontantChambre;
    @FXML private TableColumn<Facture, Double>    colMontantServices;
    @FXML private TableColumn<Facture, Double>    colTotal;
    @FXML private TableColumn<Facture, LocalDate> colDate;
    @FXML private TableColumn<Facture, String>    colStatut;

    @FXML private ComboBox<String> comboFiltre;
    @FXML private Label            labelRevenuTotal;
    @FXML private Label            labelTotal;

    private final FactureDAO factureDAO = new FactureDAO();
    private ObservableList<Facture> factureList = FXCollections.observableArrayList();
    private Facture factureSelectionnee = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        Platform.runLater(() -> {
            configurerCombos();
            chargerFactures();
            configurerSelection();
        });
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colClient.setCellValueFactory(new PropertyValueFactory<>("nomClient"));
        colChambre.setCellValueFactory(new PropertyValueFactory<>("numeroChambre"));
        colMontantChambre.setCellValueFactory(new PropertyValueFactory<>("montantChambre"));
        colMontantServices.setCellValueFactory(new PropertyValueFactory<>("montantServices"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("montantTotal"));
        colDate.setCellValueFactory(new PropertyValueFactory<>("dateEmission"));
        colStatut.setCellValueFactory(new PropertyValueFactory<>("statutPaiement"));
    }

    private void configurerCombos() {
        comboFiltre.setItems(FXCollections.observableArrayList(
            "Toutes", "Payee", "En_attente", "Annulee"
        ));
        comboFiltre.setValue("Toutes");
    }

    @FXML
    public void chargerFactures() {
        factureList.clear();
        String filtre = (comboFiltre != null) ? comboFiltre.getValue() : null;
        if (filtre == null || filtre.equals("Toutes")) {
            factureList.addAll(factureDAO.findAll());
        } else {
            factureList.addAll(factureDAO.findByStatut(filtre));
        }
        tableFacture.setItems(factureList);
        if (labelTotal != null)
            labelTotal.setText("Total : " + factureList.size() + " facture(s)");
        if (labelRevenuTotal != null)
            labelRevenuTotal.setText(String.format("Revenu total : %.2f DT", factureDAO.getRevenuTotal()));
    }

    private void configurerSelection() {
        tableFacture.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) factureSelectionnee = newVal;
            }
        );
    }

    @FXML
    public void marquerPayee() {
        if (factureSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une facture !", Alert.AlertType.WARNING);
            return;
        }
        if (factureDAO.updateStatut(factureSelectionnee.getId(), "Payee")) {
            afficherAlerte("Succès", "Facture marquée comme payée !", Alert.AlertType.INFORMATION);
            chargerFactures();
        } else {
            afficherAlerte("Erreur", "Impossible de mettre à jour la facture.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void annuler() {
        if (factureSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une facture !", Alert.AlertType.WARNING);
            return;
        }
        if (factureDAO.updateStatut(factureSelectionnee.getId(), "Annulee")) {
            afficherAlerte("Succès", "Facture annulée !", Alert.AlertType.INFORMATION);
            chargerFactures();
        } else {
            afficherAlerte("Erreur", "Impossible d'annuler la facture.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimer() {
        if (factureSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une facture !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText(null);
        confirm.setContentText("Supprimer définitivement cette facture ?");
        confirm.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                if (factureDAO.delete(factureSelectionnee.getId())) {
                    afficherAlerte("Succès", "Facture supprimée !", Alert.AlertType.INFORMATION);
                    factureSelectionnee = null;
                    chargerFactures();
                }
            }
        });
    }

    @FXML
    public void afficherDetails() {
        if (factureSelectionnee == null) {
            afficherAlerte("Attention", "Sélectionnez une facture !", Alert.AlertType.WARNING);
            return;
        }
        String details =
            "Client       : " + factureSelectionnee.getNomClient() + "\n" +
            "Chambre      : " + factureSelectionnee.getNumeroChambre() + "\n" +
            "Mnt. chambre : " + String.format("%.2f DT", factureSelectionnee.getMontantChambre()) + "\n" +
            "Mnt. services: " + String.format("%.2f DT", factureSelectionnee.getMontantServices()) + "\n" +
            "Total        : " + String.format("%.2f DT", factureSelectionnee.getMontantTotal()) + "\n" +
            "Statut       : " + factureSelectionnee.getStatutPaiement();
        afficherAlerte("Détails Facture #" + factureSelectionnee.getId(), details, Alert.AlertType.INFORMATION);
    }

    @FXML
    public void filtrer() {
        chargerFactures();
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}