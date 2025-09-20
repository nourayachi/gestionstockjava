package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class donneesdulocalcontroller {

    @FXML private Label ID;
    @FXML private Button btannul;
    @FXML private Button bteffac;
    @FXML private Button btmodif;
    @FXML private Label emplac;
    @FXML private Label nom;

    private Locale selectedLocal;
    private gestiondeslocauxcontroller parentController;


    public void initialiserDonnees(Locale local) {
        selectedLocal = local;
        ID.setText(String.valueOf(local.getIdLocal()));
        nom.setText(local.getNomLocal());
        emplac.setText(local.getEmplacement());
    }


    public void reloadLocalDetails(Locale local) {
        initialiserDonnees(local);
    }


    public void setParentController(gestiondeslocauxcontroller controller) {
        parentController = controller;
    }

    @FXML
    void annuler(MouseEvent event) {
        Stage stage = (Stage) btannul.getScene().getWindow();
        stage.close();
    }

    @FXML
    void effacer(MouseEvent event) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmation de suppression");
        alert.setHeaderText("Êtes-vous sûr de vouloir supprimer ce local ?");
        alert.setContentText("Cette action est irréversible.");

        if (alert.showAndWait().get() == ButtonType.OK) {
            String requete = "DELETE FROM local WHERE idLocal = ?";
            try (Connection conn = DB.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(requete)) {
                stmt.setInt(1, selectedLocal.getIdLocal());
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    parentController.refreshTable();
                    Stage stage = (Stage) bteffac.getScene().getWindow();
                    stage.close();
                } else {
                    afficherAlerte("Erreur", "Échec de la suppression du local.", Alert.AlertType.ERROR);
                }
            } catch (SQLException e) {
                afficherAlerte("Erreur Base de Données", "Échec de la suppression du local: " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    void modifier(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/modificationlocal.fxml"));
            Parent root = loader.load();

            modificationlocalcontroller controller = loader.getController();
            controller.setLocal(selectedLocal);
            controller.setParentController(parentController);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier Local");
            stage.showAndWait();


            parentController.refreshTable();
            reloadLocalDetails(selectedLocal);

        } catch (IOException e) {
            afficherAlerte("Erreur", "Impossible d'ouvrir la fenêtre de modification : " + e.getMessage(), Alert.AlertType.ERROR);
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
