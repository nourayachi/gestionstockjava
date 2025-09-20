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

public class gestiondesservicescontroller {

    @FXML private Button ajout;
    @FXML private ImageView rech;
    @FXML private Button retour;
    @FXML private TextField rechercheField;
    @FXML private TableView<Service> servicesTable;
    @FXML private TableColumn<Service, Integer> idServiceColumn;
    @FXML private TableColumn<Service, String> nomColumn;
    @FXML private TableColumn<Service, String> typeColumn;
    @FXML private TableColumn<Service, String> responsableColumn;
    @FXML private TableColumn<Service, String> telephoneColumn;
    @FXML private TableColumn<Service, String> emailColumn;

    @FXML
    public void initialize() {
        configurerColonnesTable();
        chargerServicesDepuisBD();
        servicesTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && servicesTable.getSelectionModel().getSelectedItem() != null) {
                Service selected = servicesTable.getSelectionModel().getSelectedItem();
                afficherDetailsService(selected);
            }
        });
    }

    private void configurerColonnesTable() {
        idServiceColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdService()).asObject());
        nomColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNom()));
        typeColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getType()));
        responsableColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getResponsable()));
        telephoneColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getTelephone()));
        emailColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmail()));
    }

    public void refreshTable() {
        chargerServicesDepuisBD();
    }

    private void chargerServicesDepuisBD() {
        String requete = "SELECT * FROM service ORDER BY idService DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(requete);
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<Service> services = FXCollections.observableArrayList();
            while (rs.next()) {
                services.add(new Service(
                        rs.getInt("idService"),
                        rs.getString("nom"),
                        rs.getString("type"),
                        rs.getString("responsable"),
                        rs.getString("telephone"),
                        rs.getString("email")
                ));
            }
            servicesTable.setItems(services);

        } catch (SQLException e) {
            afficherAlerte("Erreur BD", "Chargement des services échoué: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void rech(MouseEvent event) {
        String rechercheText = rechercheField.getText().trim();
        System.out.println("Texte de recherche: " + rechercheText);

        String requete = "SELECT * FROM service WHERE 1=1";
        List<Object> parameters = new ArrayList<>();


        if (!rechercheText.isEmpty()) {
            requete += " AND (nom LIKE ? OR type LIKE ? OR responsable LIKE ? OR telephone LIKE ? OR email LIKE ?)";

            for (int i = 0; i < 5; i++) {
                parameters.add("%" + rechercheText + "%");
            }
        }
        requete += " ORDER BY idService DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(requete)) {
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                ObservableList<Service> services = FXCollections.observableArrayList();
                while (rs.next()) {
                    services.add(new Service(
                            rs.getInt("idService"),
                            rs.getString("nom"),
                            rs.getString("type"),
                            rs.getString("responsable"),
                            rs.getString("telephone"),
                            rs.getString("email")
                    ));
                }


                servicesTable.setItems(services);


                if (services.isEmpty()) {
                    afficherAlerte("Information", "Aucun service trouvé avec les critères donnés.", Alert.AlertType.INFORMATION);
                }
            }
        } catch (SQLException e) {
            afficherAlerte("Erreur BD", "Recherche échouée: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void ajout(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/nouveauservice.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.showAndWait();
            chargerServicesDepuisBD();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Chargement page ajout service échoué: " + e.getMessage(), Alert.AlertType.ERROR);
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
            afficherAlerte("Erreur", "Retour à l'accueil échoué: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void afficherDetailsService(Service service) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/detailduservice.fxml"));
            Parent root = loader.load();
            detailservicecontroller controller = loader.getController();
            controller.setService(service);
            controller.setParentController(this);
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Détails du Service");
            stage.showAndWait();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Impossible d'ouvrir les détails du service: " + e.getMessage(), Alert.AlertType.ERROR);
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
