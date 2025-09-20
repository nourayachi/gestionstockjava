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

public class ajoutarticleController {

    @FXML private DatePicker date;
    @FXML private Button btajouter;
    @FXML private Button btannuler;
    @FXML private TextField des;
    @FXML private ComboBox<String> etat;
    @FXML private TextField ref;
    @FXML private TextField stock;
    @FXML private TextField stockmin;
    @FXML private ComboBox<String> type;

    @FXML
    public void initialize() {
        etat.getItems().addAll("consommable", "durable");
        type.getItems().addAll("critique", "normal");
        etat.setValue("consommable");
        type.setValue("normal");
    }

    @FXML
    void annuler(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondesarticles.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btannuler.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private boolean validateArticleFields() {
        return !ref.getText().isEmpty() &&
                !des.getText().isEmpty() &&
                !stock.getText().isEmpty() &&
                !stockmin.getText().isEmpty() &&
                etat.getValue() != null &&
                type.getValue() != null;
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void ajouterArticle(ActionEvent event) {
        if (!validateArticleFields()) {
            showAlert("Champs vides", "Veuillez remplir tous les champs obligatoires avant d'ajouter l'article.", Alert.AlertType.WARNING);
            return;
        }

        try (Connection conn = DB.getConnection()) {
            String sql = "INSERT INTO article (reference, designation, stockactuel, stockmin, etat, type, datePeremption) VALUES (?, ?, ?, ?, ?, ?, ?)";

            try (PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, ref.getText());
                pstmt.setString(2, des.getText());
                pstmt.setInt(3, Integer.parseInt(stock.getText()));
                pstmt.setInt(4, Integer.parseInt(stockmin.getText()));
                pstmt.setString(5, etat.getValue());
                pstmt.setString(6, type.getValue());

                if (date.getValue() != null) {
                    pstmt.setDate(7, java.sql.Date.valueOf(date.getValue()));
                } else {
                    pstmt.setNull(7, Types.DATE);
                }

                int rowsInserted = pstmt.executeUpdate();

                if (rowsInserted > 0) {
                    try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                        if (generatedKeys.next()) {
                            int newId = generatedKeys.getInt(1);
                            Article newArticle = new Article(
                                    newId,
                                    ref.getText(),
                                    des.getText(),
                                    Integer.parseInt(stock.getText()),
                                    Integer.parseInt(stockmin.getText()),
                                    etat.getValue(),
                                    type.getValue(),
                                    date.getValue() // may be null
                            );
                            showAlert("Succès", "Article ajouté avec succès", Alert.AlertType.INFORMATION);
                            Stage stage = (Stage) btajouter.getScene().getWindow();
                            stage.close();
                            // Charger la nouvelle interface après fermeture
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondesarticles.fxml"));
                            Parent root = loader.load();
                            Stage newStage = new Stage();
                            newStage.setScene(new Scene(root));
                            newStage.setTitle("Gestion des articles");
                            newStage.show();
                        }
                    }
                }
            }
        } catch (SQLException e) {
            handleDatabaseError(e);
        } catch (NumberFormatException e) {
            showAlert("Erreur de format", "Les champs stock doivent être des nombres valides", Alert.AlertType.ERROR);
        } catch (Exception e) {
            showAlert("Erreur", "Une erreur est survenue : " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }

    private void handleDatabaseError(SQLException e) {
        if (e.getMessage().contains("Field 'idArticle' doesn't have a default value")) {
            showAlert("Erreur BD", "Le champ idArticle n'est pas configuré pour auto-incrémenter.", Alert.AlertType.ERROR);
        } else {
            showAlert("Erreur BD", "Erreur lors de l'ajout de l'article : " + e.getMessage(), Alert.AlertType.ERROR);
        }
        e.printStackTrace();
    }
}
