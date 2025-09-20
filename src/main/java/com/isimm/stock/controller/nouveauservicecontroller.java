package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;

public class nouveauservicecontroller {

    @FXML private Button btajouter;
    @FXML private Button btannuler;
    @FXML private TextField email;
    @FXML private TextField nom;
    @FXML private TextField responsable;
    @FXML private TextField telephone;
    @FXML private ComboBox<String> typeComboBox;

    @FXML
    public void initialize() {

        typeComboBox.getItems().addAll("Technique",
                "Administratif",
                "Opérationnel",
                "Support");
    }

    @FXML
    void ajouter(MouseEvent event) {
        if (!validateFields()) {
            showAlert("Champs vides", "Veuillez remplir tous les champs avant d'ajouter le service.", Alert.AlertType.WARNING);
            return;
        }

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO service (nom, type, responsable, telephone, Email) VALUES (?, ?, ?, ?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, nom.getText());
                pstmt.setString(2, typeComboBox.getValue());
                pstmt.setString(3, responsable.getText());
                pstmt.setString(4, telephone.getText());
                pstmt.setString(5, email.getText());

                int rowsInserted = pstmt.executeUpdate();

                if (rowsInserted > 0) {
                    showAlert("Succès", "Service ajouté avec succès", Alert.AlertType.INFORMATION);
                    Stage stage = (Stage) btajouter.getScene().getWindow();
                    stage.close(); // ou navigate vers liste si tu préfères
                }
            }
        } catch (SQLException e) {
            handleDatabaseError(e);
        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue : " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    @FXML
    void annuler(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondesservices.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btannuler.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean validateFields() {
        return !nom.getText().isEmpty() &&
                typeComboBox.getValue() != null &&
                !responsable.getText().isEmpty() &&
                !telephone.getText().isEmpty() &&
                !email.getText().isEmpty();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void handleDatabaseError(SQLException e) {
        if (e.getMessage().contains("idService")) {
            showAlert("Erreur BD", "Le champ idService doit être auto-incrémenté.", Alert.AlertType.ERROR);
        } else {
            showAlert("Erreur BD", "Erreur lors de l'ajout du service : " + e.getMessage(), Alert.AlertType.ERROR);
        }
        e.printStackTrace();
    }
}
