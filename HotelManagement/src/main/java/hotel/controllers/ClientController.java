// controllers/ClientController.java
package hotel.controllers;

import hotel.dao.ClientDAO;
import hotel.models.Client;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class ClientController {

    @FXML private TableView<Client> tableClient;
    @FXML private TableColumn<Client, Integer> colId;
    @FXML private TableColumn<Client, String>  colNom;
    @FXML private TableColumn<Client, String>  colPrenom;
    @FXML private TableColumn<Client, String>  colEmail;
    @FXML private TableColumn<Client, String>  colTelephone;
    @FXML private TableColumn<Client, String>  colNationalite;

    @FXML private TextField fieldNom;
    @FXML private TextField fieldPrenom;
    @FXML private TextField fieldEmail;
    @FXML private TextField fieldTelephone;
    @FXML private TextField fieldNationalite;
    @FXML private TextField fieldRecherche;
    @FXML private Label labelTotal;

    private ClientDAO clientDAO = new ClientDAO();
    private ObservableList<Client> clientList = FXCollections.observableArrayList();
    private Client clientSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        chargerClients();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelephone.setCellValueFactory(new PropertyValueFactory<>("telephone"));
        colNationalite.setCellValueFactory(new PropertyValueFactory<>("nationalite"));
    }

    @FXML
    public void chargerClients() {
        clientList.clear();
        clientList.addAll(clientDAO.findAll());
        tableClient.setItems(clientList);
        labelTotal.setText("Total : " + clientList.size() + " client(s)");
    }

    private void configurerSelection() {
        tableClient.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    clientSelectionne = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(Client c) {
        fieldNom.setText(c.getNom());
        fieldPrenom.setText(c.getPrenom());
        fieldEmail.setText(c.getEmail());
        fieldTelephone.setText(c.getTelephone());
        fieldNationalite.setText(c.getNationalite());
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        Client c = construireClient();
        if (clientDAO.insert(c)) {
            afficherAlerte("Succès", "Client ajouté avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerClients();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'ajout !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void modifier() {
        if (clientSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un client !", Alert.AlertType.WARNING);
            return;
        }
        Client c = construireClient();
        c.setId(clientSelectionne.getId());
        if (clientDAO.update(c)) {
            afficherAlerte("Succès", "Client modifié avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerClients();
        } else {
            afficherAlerte("Erreur", "Erreur lors de la modification !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimer() {
        if (clientSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un client !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Supprimer le client " + clientSelectionne.getNomComplet() + " ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (clientDAO.delete(clientSelectionne.getId())) {
                    afficherAlerte("Succès", "Client supprimé !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerClients();
                }
            }
        });
    }

    @FXML
    public void rechercher() {
        String keyword = fieldRecherche.getText().trim();
        if (keyword.isEmpty()) {
            chargerClients();
        } else {
            clientList.clear();
            clientList.addAll(clientDAO.search(keyword));
            tableClient.setItems(clientList);
            labelTotal.setText("Résultats : " + clientList.size());
        }
    }

    @FXML
    public void viderFormulaire() {
        fieldNom.clear();
        fieldPrenom.clear();
        fieldEmail.clear();
        fieldTelephone.clear();
        fieldNationalite.clear();
        fieldRecherche.clear();
        clientSelectionne = null;
        tableClient.getSelectionModel().clearSelection();
    }

    private Client construireClient() {
        Client c = new Client();
        c.setNom(fieldNom.getText().trim());
        c.setPrenom(fieldPrenom.getText().trim());
        c.setEmail(fieldEmail.getText().trim());
        c.setTelephone(fieldTelephone.getText().trim());
        c.setNationalite(fieldNationalite.getText().trim());
        return c;
    }

    private boolean validerFormulaire() {
        if (fieldNom.getText().isEmpty() || fieldPrenom.getText().isEmpty()) {
            afficherAlerte("Attention", "Nom et prénom sont obligatoires !", Alert.AlertType.WARNING);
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