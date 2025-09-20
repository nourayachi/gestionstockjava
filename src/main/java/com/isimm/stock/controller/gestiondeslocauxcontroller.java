package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;


import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class gestiondeslocauxcontroller {

    @FXML private Button ajout;
    @FXML private ImageView rech;
    @FXML private Button retour;
    @FXML private TextField rechercheField;
    @FXML private TableView<Locale> locauxTable;
    @FXML private TableColumn<Locale, Integer> idLocalColumn;
    @FXML private TableColumn<Locale, String> nomLocalColumn;
    @FXML private TableColumn<Locale, String> emplacementColumn;

    @FXML
    public void initialize() {
        configurerColonnesTable();
        chargerLocauxDepuisBD();

        locauxTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && locauxTable.getSelectionModel().getSelectedItem() != null) {
                Locale selectedLocal = locauxTable.getSelectionModel().getSelectedItem();
                afficherDetailsLocal(selectedLocal);  // Ouvrir la fenêtre avec les détails
            }
        });
    }

    private void configurerColonnesTable() {
        idLocalColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleIntegerProperty(cellData.getValue().getIdLocal()).asObject());
        nomLocalColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getNomLocal()));
        emplacementColumn.setCellValueFactory(cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getEmplacement()));
    }

    public void refreshTable() {
        chargerLocauxDepuisBD();
    }

    private void chargerLocauxDepuisBD() {
        String requete = "SELECT idLocal, nomLocal, emplacement FROM local ORDER BY idLocal DESC";
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(requete);
             ResultSet rs = stmt.executeQuery()) {
            ObservableList<Locale> locaux = FXCollections.observableArrayList();
            while (rs.next()) {
                Locale local = new Locale(
                        rs.getInt("idLocal"),
                        rs.getString("nomLocal"),
                        rs.getString("emplacement")
                );
                locaux.add(local);
            }
            locauxTable.setItems(locaux);
        } catch (SQLException e) {
            afficherAlerte("Erreur Base de Données", "Échec du chargement des locaux: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void rech(MouseEvent event) {
        String rechercheText = rechercheField.getText().trim();
        StringBuilder requete = new StringBuilder("SELECT idLocal, nomLocal, emplacement FROM local WHERE 1=1");
        List<Object> parameters = new ArrayList<>();
        if (!rechercheText.isEmpty()) {
            requete.append(" AND (nomLocal LIKE ? OR emplacement LIKE ?)");
            parameters.add("%" + rechercheText + "%");
            parameters.add("%" + rechercheText + "%");
        }
        requete.append(" ORDER BY idLocal DESC");

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(requete.toString())) {
            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }
            try (ResultSet rs = stmt.executeQuery()) {
                ObservableList<Locale> locaux = FXCollections.observableArrayList();
                while (rs.next()) {
                    Locale local = new Locale(
                            rs.getInt("idLocal"),
                            rs.getString("nomLocal"),
                            rs.getString("emplacement")
                    );
                    locaux.add(local);
                }
                locauxTable.setItems(locaux);
                if (locaux.isEmpty()) {
                    afficherAlerte("Information", "Aucun local trouvé avec les critères sélectionnés.", Alert.AlertType.INFORMATION);
                }
            }
        } catch (SQLException e) {
            afficherAlerte("Erreur Base de Données", "Échec de la recherche des locaux: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void effacerFiltres(MouseEvent event) {
        rechercheField.clear();
        chargerLocauxDepuisBD();
    }

    @FXML
    void ajout(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/nouveaulocal.fxml"));
            Parent root = loader.load();
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.showAndWait();
            chargerLocauxDepuisBD();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Échec du chargement de la page d'ajout de local: " + e.getMessage(), Alert.AlertType.ERROR);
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
            afficherAlerte("Erreur", "Échec du retour à la gestion de stock: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    private void afficherDetailsLocal(Locale local) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/donneesdulocal.fxml"));
            Parent root = loader.load();
            donneesdulocalcontroller controller = loader.getController();
            controller.initialiserDonnees(local);
            controller.setParentController(this);
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Détails du Local");
            stage.showAndWait();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Impossible d'ouvrir la fenêtre des détails du local : " + e.getMessage(), Alert.AlertType.ERROR);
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
