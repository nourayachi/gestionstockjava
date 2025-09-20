package com.isimm.stock.controller;


import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.sql.*;

public class affecterarticlelocalcontroller {

    @FXML private ComboBox<Locale> localComboBox;
    @FXML private TextField quantiteField;

    private Article article;

    public void initialize() {
        loadLocaux();

        // Personnalisation de l'affichage des locaux dans le ComboBox
        localComboBox.setConverter(new StringConverter<Locale>() {
            @Override
            public String toString(Locale local) {
                return (local != null) ? local.getNomLocal() + " - " + local.getEmplacement() : "";
            }

            @Override
            public Locale fromString(String string) {
                return null; // Pas nécessaire ici
            }
        });
    }

    public void setArticle(Article article) {
        this.article = article;
    }

    private void loadLocaux() {
        ObservableList<Locale> locaux = FXCollections.observableArrayList();
        String query = "SELECT idLocal, nomLocal, emplacement FROM local";
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                Locale local = new Locale(rs.getInt("idLocal"), rs.getString("nomLocal"), rs.getString("emplacement"));
                locaux.add(local);
            }
            localComboBox.setItems(locaux);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void affecter() {
        Locale selectedLocal = localComboBox.getValue();
        String quantiteText = quantiteField.getText();

        if (selectedLocal == null || quantiteText.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Champs requis", "Veuillez choisir un local et entrer une quantité.");
            return;
        }

        try {
            int quantite = Integer.parseInt(quantiteText);
            if (quantite <= 0) throw new NumberFormatException();

            String query = "INSERT INTO article_local (idArticle, idLocal, quantite) VALUES (?, ?, ?) " +
                    "ON DUPLICATE KEY UPDATE quantite = quantite + ?";
            try (Connection conn = DB.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query)) {
                stmt.setInt(1, article.getId());
                stmt.setInt(2, selectedLocal.getIdLocal());
                stmt.setInt(3, quantite);
                stmt.setInt(4, quantite);
                stmt.executeUpdate();
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Affectation réussie !");
                ((Stage) quantiteField.getScene().getWindow()).close();
            }
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.ERROR, "Quantité invalide", "Veuillez entrer une quantité numérique positive.");
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur BD", e.getMessage());
        }
    }

    private void showAlert(Alert.AlertType type, String titre, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
