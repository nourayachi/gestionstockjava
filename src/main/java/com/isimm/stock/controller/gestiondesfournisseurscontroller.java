package com.isimm.stock.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class gestiondesfournisseurscontroller {

    @FXML private Button ajout;
    @FXML private ImageView rech;
    @FXML private Button retour;
    @FXML private TextField rechercheField;
    @FXML private TableView<Fournisseur> fournisseursTable;
    @FXML private TableColumn<Fournisseur, Integer> idFournisseurColumn;
    @FXML private TableColumn<Fournisseur, String> nomColumn;
    @FXML private TableColumn<Fournisseur, String> adresseColumn;
    @FXML private TableColumn<Fournisseur, String> telephoneColumn;
    @FXML private TableColumn<Fournisseur, String> emailColumn;

    @FXML
    public void initialize() {
        configurerColonnesTable();
        chargerFournisseursDepuisBD();
        fournisseursTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && fournisseursTable.getSelectionModel().getSelectedItem() != null) {
                Fournisseur selected = fournisseursTable.getSelectionModel().getSelectedItem();
                afficherDetailsFournisseur(selected);
            }
        });
    }

    private void configurerColonnesTable() {
        idFournisseurColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdFournisseur()).asObject());
        nomColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNom()));
        adresseColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getAdresse()));
        telephoneColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTelephone()));
        emailColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmail()));
    }

    private void chargerFournisseursDepuisBD() {
        String query = "SELECT * FROM fournisseur ORDER BY idFournisseur DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<Fournisseur> fournisseurs = FXCollections.observableArrayList();
            while (rs.next()) {
                fournisseurs.add(new Fournisseur(
                        rs.getInt("idFournisseur"),
                        rs.getString("nom"),
                        rs.getString("adresse"),
                        rs.getString("telephone"),
                        rs.getString("email")
                ));
            }
            fournisseursTable.setItems(fournisseurs);

        } catch (SQLException e) {
            afficherAlerte("Erreur BD", "Chargement des fournisseurs échoué: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    public void refreshTable() {
        chargerFournisseursDepuisBD();
    }

    @FXML
    void rech(MouseEvent event) {
        String searchText = rechercheField.getText().trim();
        String query = "SELECT * FROM fournisseur WHERE 1=1";
        List<Object> parameters = new ArrayList<>();

        if (!searchText.isEmpty()) {
            query += " AND (nom LIKE ? OR adresse LIKE ? OR telephone LIKE ? OR email LIKE ?)";
            for (int i = 0; i < 4; i++) {
                parameters.add("%" + searchText + "%");
            }
        }

        query += " ORDER BY idFournisseur DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                ObservableList<Fournisseur> fournisseurs = FXCollections.observableArrayList();
                while (rs.next()) {
                    fournisseurs.add(new Fournisseur(
                            rs.getInt("idFournisseur"),
                            rs.getString("nom"),
                            rs.getString("adresse"),
                            rs.getString("telephone"),
                            rs.getString("email")
                    ));
                }

                fournisseursTable.setItems(fournisseurs);

                if (fournisseurs.isEmpty()) {
                    afficherAlerte("Information", "Aucun fournisseur trouvé.", Alert.AlertType.INFORMATION);
                }
            }
        } catch (SQLException e) {
            afficherAlerte("Erreur BD", "Recherche échouée: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void ajout(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/nouveaufournisseur.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.showAndWait();
            refreshTable(); // Refresh the list of fournisseurs after adding a new one
        } catch (IOException e) {
            afficherAlerte("Erreur", "Ouverture formulaire ajout échouée: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void retour(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondestock.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) retour.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Retour échoué: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void afficherDetailsFournisseur(Fournisseur fournisseur) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/detailfournisseur.fxml"));
            Parent root = loader.load();
            detailfournisseurcontroller controller = loader.getController();
            controller.setFournisseur(fournisseur);
            controller.setParentController(this); // Passing the parent controller
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Détails du Fournisseur");
            stage.showAndWait();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Ouverture détails fournisseur échouée: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alerte = new Alert(type);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}
