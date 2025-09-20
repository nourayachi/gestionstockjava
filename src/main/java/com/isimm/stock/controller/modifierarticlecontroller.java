package com.isimm.stock.controller;


import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextField;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import java.sql.*;
import java.time.LocalDate;

public class modifierarticlecontroller {

    private Article currentArticle;
    private gestiondesarticlescontroller parentController;

    @FXML private Button btannuler;
    @FXML private Button btmodifier;
    @FXML private DatePicker date;
    @FXML private TextField des;
    @FXML private ComboBox<String> etat;
    @FXML private TextField ref;
    @FXML private TextField stock;
    @FXML private TextField stockmin;
    @FXML private ComboBox<String> type;

    @FXML
    void initialize() {
        type.getItems().addAll("critique", "normal");
        etat.getItems().addAll("consommable", "durable");
        etat.setValue("consommable");
        type.setValue("normal");
        date.setShowWeekNumbers(false);
        date.setPromptText("jj/mm/aaaa");
    }

    public void setArticle(Article article) {
        this.currentArticle = article;
        ref.setText(article.getReference());
        des.setText(article.getDesignation());
        type.setValue(article.getType());
        stock.setText(String.valueOf(article.getStock()));
        stockmin.setText(String.valueOf(article.getStockMin()));
        etat.setValue(article.getEtat());
        date.setValue(article.getDateCreation());
    }

    public void setParentController(gestiondesarticlescontroller controller) {
        this.parentController = controller;
    }

    @FXML
    void annuler(MouseEvent event) {
        closeWindow();
    }

    @FXML
    void modifier(MouseEvent event) {
        if (validateInput()) {
            updateArticleFromForm();
            updateArticleInDatabase();

            if (parentController != null) {
                parentController.refreshTable();
            }

            showAlert(Alert.AlertType.INFORMATION, "Succès", "Article modifié avec succès");
            closeWindow();
        }
    }

    private void updateArticleFromForm() {
        currentArticle.setReference(ref.getText());
        currentArticle.setDesignation(des.getText());
        currentArticle.setType(type.getValue());
        currentArticle.setStock(Integer.parseInt(stock.getText()));
        currentArticle.setStockMin(Integer.parseInt(stockmin.getText()));
        currentArticle.setEtat(etat.getValue());
        currentArticle.setDateCreation(date.getValue());
    }

    private void updateArticleInDatabase() {
        String query = "UPDATE article SET reference = ?, designation = ?, type = ?, stockactuel = ?, stockmin = ?, etat = ?, datePeremption = ? WHERE idArticle = ?";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, currentArticle.getReference());
            stmt.setString(2, currentArticle.getDesignation());
            stmt.setString(3, currentArticle.getType());
            stmt.setInt(4, currentArticle.getStock());
            stmt.setInt(5, currentArticle.getStockMin());
            stmt.setString(6, currentArticle.getEtat());

            if (currentArticle.getDateCreation() != null) {
                stmt.setDate(7, Date.valueOf(currentArticle.getDateCreation()));
            } else {
                stmt.setNull(7, Types.DATE);
            }

            stmt.setInt(8, currentArticle.getId());
            stmt.executeUpdate();

        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur BD", "Échec de la mise à jour: " + e.getMessage());
        }
    }

    private boolean validateInput() {
        StringBuilder errors = new StringBuilder();

        if (ref.getText().isEmpty()) {
            errors.append("- Référence est obligatoire\n");
        }
        if (des.getText().isEmpty()) {
            errors.append("- Désignation est obligatoire\n");
        }
        if (type.getValue() == null) {
            errors.append("- Type est obligatoire\n");
        }
        if (stock.getText().isEmpty()) {
            errors.append("- Stock actuel est obligatoire\n");
        }
        if (stockmin.getText().isEmpty()) {
            errors.append("- Stock minimal est obligatoire\n");
        }
        if (etat.getValue() == null) {
            errors.append("- État est obligatoire\n");
        }

        try {
            int stockValue = Integer.parseInt(stock.getText());
            if (stockValue < 0) {
                errors.append("- Le stock actuel doit être positif\n");
            }
        } catch (NumberFormatException e) {
            errors.append("- Stock actuel doit être un nombre valide\n");
        }

        try {
            int stockMinValue = Integer.parseInt(stockmin.getText());
            if (stockMinValue < 0) {
                errors.append("- Le stock minimal doit être positif\n");
            }

            if (!stock.getText().isEmpty()) {
                int currentStock = Integer.parseInt(stock.getText());
                if (currentStock < stockMinValue) {
                    errors.append("- Le stock actuel ne doit pas être inférieur au stock minimal\n");
                }
            }
        } catch (NumberFormatException e) {
            errors.append("- Stock minimal doit être un nombre valide\n");
        }

        if (date.getValue() != null && date.getValue().isBefore(LocalDate.now())) {
            errors.append("- La date d'expiration ne peut pas être dans le passé\n");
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