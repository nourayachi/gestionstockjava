package com.isimm.stock.controller;


import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.event.ActionEvent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import java.io.IOException;
import java.sql.*;

public class nouveaulocalcontroller {

    @FXML private Button btajouter;
    @FXML private Button btannuler;
    @FXML private TextField emp;
    @FXML private TextField nom;

    @FXML
    void annuler(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondeslocaux.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btannuler.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean validateLocalFields() {
        return !nom.getText().isEmpty() &&
                !emp.getText().isEmpty();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    void ajouterLocal(ActionEvent event) {
        if (!validateLocalFields()) {
            showAlert("Champs vides", "Veuillez remplir tous les champs avant d'ajouter le local.", Alert.AlertType.WARNING);
            return;
        }

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO local (nomLocal, emplacement) VALUES (?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, nom.getText());
                pstmt.setString(2, emp.getText());

                int rowsInserted = pstmt.executeUpdate();

                if (rowsInserted > 0) {
                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int newId = generatedKeys.getInt(1);
                            Locale newLocale = new Locale(
                                    newId,
                                    nom.getText(),
                                    emp.getText()
                            );
                            showAlert("Succès", "Local ajouté avec succès", Alert.AlertType.INFORMATION);
                            Stage stage = (Stage) btajouter.getScene().getWindow();
                            stage.close();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            handleDatabaseError(e);
        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue : " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void handleDatabaseError(SQLException e) {
        if (e.getMessage().contains("Field 'idLocal' doesn't have a default value")) {
            showAlert("Erreur BD", "Le champ idLocal n'est pas configuré pour auto-incrémenter.", Alert.AlertType.ERROR);
        } else {
            showAlert("Erreur BD", "Erreur lors de l'ajout du local : " + e.getMessage(), Alert.AlertType.ERROR);
        }
        e.printStackTrace();
    }
}