package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.event.ActionEvent;
import javafx.scene.control.*;
import javafx.stage.Stage;
import java.io.IOException;

public class detailfournisseurcontroller {

    @FXML private Button btannuler;
    @FXML private Button btmodifier;
    @FXML private Button bteffacer;

    @FXML private Label adresseLabel;
    @FXML private Label emailLabel;
    @FXML private Label nomLabel;
    @FXML private Label telephoneLabel;
    @FXML private Label idFournisseurLabel;

    private Fournisseur fournisseurSelectionne;
    private gestiondesfournisseurscontroller parentController;


    public void setFournisseur(Fournisseur fournisseur) {
        this.fournisseurSelectionne = fournisseur;


        idFournisseurLabel.setText(String.valueOf(fournisseur.getIdFournisseur()));
        nomLabel.setText(fournisseur.getNom());
        telephoneLabel.setText(fournisseur.getTelephone());
        emailLabel.setText(fournisseur.getEmail());
        adresseLabel.setText(fournisseur.getAdresse());
    }


    public void setParentController(gestiondesfournisseurscontroller parent) {
        this.parentController = parent;
    }

    @FXML
    void annuler(ActionEvent event) {
        fermerFenetre();
    }

    @FXML
    void effacer(ActionEvent event) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer ce fournisseur ?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                supprimerFournisseurDeBD(fournisseurSelectionne.getIdFournisseur());
                if (parentController != null) {
                    parentController.refreshTable();
                }
                fermerFenetre();
            }
        });
    }

    @FXML
    void modifier(ActionEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/modificationfournisseur.fxml"));
            Parent root = loader.load();

            modificationfournisseurcontroller controller = loader.getController();
            controller.setFournisseur(fournisseurSelectionne);
            controller.setParentController(parentController);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier Fournisseur");
            stage.showAndWait();

            // Rafraîchir les données
            Fournisseur updated = chargerFournisseurParId(fournisseurSelectionne.getIdFournisseur());
            if (updated != null) {
                fournisseurSelectionne = updated;
                setFournisseur(updated);
            }

        } catch (IOException e) {
            showAlert("Erreur FXML", "Impossible de charger la fenêtre de modification : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void fermerFenetre() {
        Stage stage = (Stage) btannuler.getScene().getWindow();
        stage.close();
    }

    private Fournisseur chargerFournisseurParId(int id) {
        try (var conn = DB.getConnection()) {
            var stmt = conn.prepareStatement("SELECT * FROM fournisseur WHERE idFournisseur = ?");
            stmt.setInt(1, id);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return new Fournisseur(
                        rs.getInt("idFournisseur"),
                        rs.getString("nom"),
                        rs.getString("adresse"),
                        rs.getString("telephone"),
                        rs.getString("email")
                );
            }
        } catch (Exception e) {
            showAlert("Erreur BD", "Impossible de charger le fournisseur depuis la base : " + e.getMessage(), Alert.AlertType.ERROR);
        }
        return null;
    }

    private void supprimerFournisseurDeBD(int id) {
        try (var conn = DB.getConnection()) {
            var stmt = conn.prepareStatement("DELETE FROM fournisseur WHERE idFournisseur = ?");
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (Exception e) {
            showAlert("Erreur BD", "Erreur lors de la suppression du fournisseur : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
