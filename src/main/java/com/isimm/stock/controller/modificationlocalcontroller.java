package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class modificationlocalcontroller {

    private Locale selectedLocal;
    private gestiondeslocauxcontroller parentController;

    @FXML private Button btannuler;
    @FXML private Button btmodifier;
    @FXML private TextField emp;
    @FXML private TextField nomLoc;

    @FXML
    void initialize() {

    }

    public void setLocal(Locale local) {
        this.selectedLocal = local;
        if (local != null) {
            nomLoc.setText(local.getNomLocal());
            emp.setText(local.getEmplacement());
        }
    }

    public void setParentController(gestiondeslocauxcontroller controller) {
        this.parentController = controller;
    }

    @FXML
    void annuler(MouseEvent event) {
        closeWindow();
    }

    @FXML
    void modifier(MouseEvent event) {
        if (validateInput()) {
            updateLocalFromForm();
            updateLocalInDatabase();

            if (parentController != null) {
                parentController.refreshTable();
            }

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Local modifié avec succès");
            closeWindow();
        }
    }

    private void updateLocalFromForm() {
        selectedLocal.setNomLocal(nomLoc.getText().trim());
        selectedLocal.setEmplacement(emp.getText().trim());
    }

    private void updateLocalInDatabase() {
        String query = "UPDATE local SET nomLocal = ?, emplacement = ? WHERE idLocal = ?";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, selectedLocal.getNomLocal());
            stmt.setString(2, selectedLocal.getEmplacement());
            stmt.setInt(3, selectedLocal.getIdLocal());

            stmt.executeUpdate();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur BD", "Échec de la mise à jour : " + e.getMessage());
        }
    }

    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();

        if (nomLoc.getText().trim().isEmpty()) {
            errors.append("- Le nom du local est obligatoire\n");
        }
        if (emp.getText().trim().isEmpty()) {
            errors.append("- L'emplacement est obligatoire\n");
        }

        if (errors.length() > 0) {
            showAlert(Alert.AlertType.ERROR, "Erreurs de validation", errors.toString());
            return false;
        }

        return true;
    }

    private void showAlert(Alert.AlertType alertType, String title, String message) {
        Alert alert = new Alert(alertType);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void closeWindow() {
        Stage stage = (Stage) btannuler.getScene().getWindow();
        stage.close();
    }
}
