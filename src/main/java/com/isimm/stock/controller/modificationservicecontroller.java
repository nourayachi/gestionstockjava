package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.event.ActionEvent;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class modificationservicecontroller {

    private Service selectedService;
    private gestiondesservicescontroller parentController;

    @FXML private Button btannuler;
    @FXML private Button btmodifier;
    @FXML private TextField nomField;
    @FXML private TextField responsableField;
    @FXML private TextField telephoneField;
    @FXML private TextField emailField;
    @FXML private ComboBox<String> typeCombo;

    @FXML
    public void initialize() {

        typeCombo.getItems().addAll("Technique",
                "Administratif",
                "Opérationnel",
                "Support");
    }

    public void setService(Service service) {
        this.selectedService = service;
        if (service != null) {
            // Populate the form fields with the selected service data
            nomField.setText(service.getNom());
            responsableField.setText(service.getResponsable());
            telephoneField.setText(service.getTelephone());
            emailField.setText(service.getEmail());
            typeCombo.setValue(service.getType());
        }
    }

    public void setParentController(gestiondesservicescontroller controller) {
        this.parentController = controller;
    }

    @FXML
    void annuler(ActionEvent event) {
        closeWindow();
    }

    @FXML
    void modifier(ActionEvent event) {
        if (validateInput()) {
            updateServiceFromForm();
            updateServiceInDatabase();

            if (parentController != null) {
                parentController.refreshTable();
            }

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Service modifié avec succès");
            closeWindow();
        }
    }


    private void updateServiceFromForm() {

        selectedService.setNom(nomField.getText().trim());
        selectedService.setResponsable(responsableField.getText().trim());
        selectedService.setTelephone(telephoneField.getText().trim());
        selectedService.setEmail(emailField.getText().trim());
        selectedService.setType(typeCombo.getValue());
    }

    private void updateServiceInDatabase() {

        String query = "UPDATE service SET nom = ?, type = ?, responsable = ?, telephone = ?, email = ? WHERE idService = ?";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, selectedService.getNom());
            stmt.setString(2, selectedService.getType());
            stmt.setString(3, selectedService.getResponsable());
            stmt.setString(4, selectedService.getTelephone());
            stmt.setString(5, selectedService.getEmail());
            stmt.setInt(6, selectedService.getIdService());

            stmt.executeUpdate();

        } catch (SQLException e) {

            showAlert(Alert.AlertType.ERROR, "Erreur BD", "Échec de la mise à jour : " + e.getMessage());
        }
    }

    private boolean validateInput() {

        StringBuilder errors = new StringBuilder();

        if (nomField.getText().trim().isEmpty()) {
            errors.append("- Le nom du service est obligatoire\n");
        }
        if (responsableField.getText().trim().isEmpty()) {
            errors.append("- Le responsable est obligatoire\n");
        }
        if (telephoneField.getText().trim().isEmpty()) {
            errors.append("- Le téléphone est obligatoire\n");
        }
        if (emailField.getText().trim().isEmpty()) {
            errors.append("- L'email est obligatoire\n");
        }
        if (typeCombo.getValue() == null || typeCombo.getValue().trim().isEmpty()) {
            errors.append("- Le type est obligatoire\n");
        }

        if (errors.length() > 0) {
            // Show validation errors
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
