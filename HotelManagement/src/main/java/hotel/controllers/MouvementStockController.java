package hotel.controllers;

import hotel.dao.MouvementStockDAO;
import hotel.dao.InventaireDAO;
import hotel.dao.EmployeDAO;
import hotel.models.MouvementStock;
import hotel.models.Inventaire;
import hotel.models.Employe;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

public class MouvementStockController {

    @FXML private TableView<MouvementStock> tableMouvement;
    @FXML private TableColumn<MouvementStock, Integer> colId;
    @FXML private TableColumn<MouvementStock, String>  colProduit;
    @FXML private TableColumn<MouvementStock, String>  colEmploye;
    @FXML private TableColumn<MouvementStock, String>  colType;
    @FXML private TableColumn<MouvementStock, Integer> colQuantite;
    @FXML private TableColumn<MouvementStock, String>  colMotif;

    @FXML private ComboBox<Inventaire> comboProduit;
    @FXML private ComboBox<Employe> comboEmploye;
    @FXML private ComboBox<String> comboType;
    @FXML private TextField fieldQuantite;
    @FXML private TextArea fieldMotif;
    @FXML private Label labelTotal;

    private MouvementStockDAO mouvementDAO = new MouvementStockDAO();
    private InventaireDAO inventaireDAO = new InventaireDAO();
    private EmployeDAO employeDAO = new EmployeDAO();
    private ObservableList<MouvementStock> mouvementList = FXCollections.observableArrayList();
    private MouvementStock mouvementSelectionne = null;

    @FXML
    public void initialize() {
        configurerColonnes();
        configurerCombos();
        chargerMouvements();
        configurerSelection();
    }

    private void configurerColonnes() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colProduit.setCellValueFactory(new PropertyValueFactory<>("nomProduit"));
        colEmploye.setCellValueFactory(new PropertyValueFactory<>("nomEmploye"));
        colType.setCellValueFactory(new PropertyValueFactory<>("typeMouvement"));
        colQuantite.setCellValueFactory(new PropertyValueFactory<>("quantite"));
        colMotif.setCellValueFactory(new PropertyValueFactory<>("motif"));
    }

    private void configurerCombos() {
        comboProduit.setItems(
            FXCollections.observableArrayList(inventaireDAO.findAll())
        );
        comboEmploye.setItems(
            FXCollections.observableArrayList(employeDAO.findAll())
        );
        comboType.setItems(FXCollections.observableArrayList(
            "Entrée", "Sortie", "Ajustement", "Retour"
        ));
    }

    @FXML
    public void chargerMouvements() {
        mouvementList.clear();
        mouvementList.addAll(mouvementDAO.findAll());
        tableMouvement.setItems(mouvementList);
        labelTotal.setText("Total : " + mouvementList.size() + " mouvement(s)");
    }

    private void configurerSelection() {
        tableMouvement.getSelectionModel().selectedItemProperty().addListener(
            (obs, oldVal, newVal) -> {
                if (newVal != null) {
                    mouvementSelectionne = newVal;
                    remplirFormulaire(newVal);
                }
            }
        );
    }

    private void remplirFormulaire(MouvementStock m) {
        comboProduit.setValue(inventaireDAO.findById(m.getInventaireId()));
        comboEmploye.setValue(employeDAO.findById(m.getEmployeId()));
        comboType.setValue(m.getTypeMouvement());
        fieldQuantite.setText(String.valueOf(m.getQuantite()));
        fieldMotif.setText(m.getMotif());
    }

    @FXML
    public void ajouter() {
        if (!validerFormulaire()) return;
        MouvementStock m = construireMouvement();
        if (mouvementDAO.insert(m)) {
            afficherAlerte("Succès", "Mouvement enregistré avec succès !", Alert.AlertType.INFORMATION);
            viderFormulaire();
            chargerMouvements();
        } else {
            afficherAlerte("Erreur", "Erreur lors de l'enregistrement !", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void supprimer() {
        if (mouvementSelectionne == null) {
            afficherAlerte("Attention", "Sélectionnez un mouvement !", Alert.AlertType.WARNING);
            return;
        }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setContentText("Supprimer ce mouvement ?");
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                if (mouvementDAO.delete(mouvementSelectionne.getId())) {
                    afficherAlerte("Succès", "Mouvement supprimé !", Alert.AlertType.INFORMATION);
                    viderFormulaire();
                    chargerMouvements();
                }
            }
        });
    }

    @FXML
    public void afficherParProduit() {
        if (comboProduit.getValue() == null) {
            afficherAlerte("Attention", "Sélectionnez un produit !", Alert.AlertType.WARNING);
            return;
        }
        mouvementList.clear();
        mouvementList.addAll(mouvementDAO.findByProduit(comboProduit.getValue().getId()));
        tableMouvement.setItems(mouvementList);
        labelTotal.setText("Résultats : " + mouvementList.size());
    }

    @FXML
    public void viderFormulaire() {
        comboProduit.setValue(null);
        comboEmploye.setValue(null);
        comboType.setValue(null);
        fieldQuantite.clear();
        fieldMotif.clear();
        mouvementSelectionne = null;
        tableMouvement.getSelectionModel().clearSelection();
    }

    private MouvementStock construireMouvement() {
        MouvementStock m = new MouvementStock();
        m.setInventaireId(comboProduit.getValue().getId());
        m.setEmployeId(comboEmploye.getValue().getId());
        m.setTypeMouvement(comboType.getValue());
        m.setQuantite(Integer.parseInt(fieldQuantite.getText().trim()));
        m.setMotif(fieldMotif.getText().trim());
        return m;
    }

    private boolean validerFormulaire() {
        if (comboProduit.getValue() == null || comboEmploye.getValue() == null 
            || comboType.getValue() == null || fieldQuantite.getText().isEmpty()) {
            afficherAlerte("Attention", "Remplissez tous les champs obligatoires !", Alert.AlertType.WARNING);
            return false;
        }
        try { Integer.parseInt(fieldQuantite.getText()); }
        catch (NumberFormatException e) {
            afficherAlerte("Attention", "La quantité doit être un nombre !", Alert.AlertType.WARNING);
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
