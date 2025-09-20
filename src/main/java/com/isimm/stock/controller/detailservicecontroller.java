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

public class detailservicecontroller {

    @FXML private Button btannuler;
    @FXML private Button bteffacer;
    @FXML private Button btmodifier;

    @FXML private Label emailLabel;
    @FXML private Label nomLabel;
    @FXML private Label responsableLabel;
    @FXML private Label telephoneLabel;
    @FXML private Label typeLabel;

    private Service serviceSelectionne;
    private gestiondesservicescontroller parentController;

    public void setService(Service service) {
        this.serviceSelectionne = service;

        // Mise à jour des labels
        nomLabel.setText(service.getNom());
        typeLabel.setText(service.getType());
        responsableLabel.setText(service.getResponsable());
        telephoneLabel.setText(service.getTelephone());
        emailLabel.setText(service.getEmail());
    }

    public void setParentController(gestiondesservicescontroller parent) {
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
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer ce service ?");

        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                supprimerServiceDeBD(serviceSelectionne.getIdService());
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
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/modificationservice.fxml"));
            Parent root = loader.load();

            modificationservicecontroller controller = loader.getController();
            controller.setService(serviceSelectionne);
            controller.setParentController(parentController);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier Service");
            stage.showAndWait();


            Service updated = chargerServiceParId(serviceSelectionne.getIdService());
            if (updated != null) {
                serviceSelectionne = updated;
                setService(updated);
            }

        } catch (IOException e) {
            showAlert("Erreur FXML", "Impossible de charger la fenêtre de modification : " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private void fermerFenetre() {
        Stage stage = (Stage) btannuler.getScene().getWindow();
        stage.close();
    }

    private Service chargerServiceParId(int id) {
        try (var conn = DB.getConnection()) {
            var stmt = conn.prepareStatement("SELECT * FROM service WHERE idService = ?");
            stmt.setInt(1, id);
            var rs = stmt.executeQuery();
            if (rs.next()) {
                return new Service(
                        rs.getInt("idService"),
                        rs.getString("nom"),
                        rs.getString("type"),
                        rs.getString("responsable"),
                        rs.getString("telephone"),
                        rs.getString("email")
                );
            }
        } catch (Exception e) {
            showAlert("Erreur BD", "Impossible de charger le service depuis la base : " + e.getMessage(), Alert.AlertType.ERROR);
        }
        return null;
    }

    private void supprimerServiceDeBD(int id) {
        try (var conn = DB.getConnection()) {
            var stmt = conn.prepareStatement("DELETE FROM service WHERE idService = ?");
            stmt.setInt(1, id);
            stmt.executeUpdate();
        } catch (Exception e) {
            showAlert("Erreur BD", "Erreur lors de la suppression du service : " + e.getMessage(), Alert.AlertType.ERROR);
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
