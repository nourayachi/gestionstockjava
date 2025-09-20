package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.event.ActionEvent;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class modificationfournisseurcontroller {

    @FXML private Button btModifier;
    @FXML private Button btAnnuler;

    @FXML private TextField nom;
    @FXML private TextField telephone;
    @FXML private TextField email;
    @FXML private TextField adresse;

    private Fournisseur fournisseurSelectionne;
    private gestiondesfournisseurscontroller parentController;

    public void setFournisseur(Fournisseur fournisseur) {
        this.fournisseurSelectionne = fournisseur;

        nom.setText(fournisseur.getNom());
        adresse.setText(fournisseur.getAdresse());
        telephone.setText(fournisseur.getTelephone());
        email.setText(fournisseur.getEmail());
    }

    public void setParentController(gestiondesfournisseurscontroller parent) {
        this.parentController = parent;
    }

    @FXML
    void annuler(ActionEvent event) {
        fermerFenetre();
    }

    @FXML
    void modifier(ActionEvent event) {
        String nomFournisseur = nom.getText();
        String adresseFournisseur = adresse.getText();
        String telephoneFournisseur = telephone.getText();
        String emailFournisseur = email.getText();

        if (nomFournisseur.isEmpty() || adresseFournisseur.isEmpty() || telephoneFournisseur.isEmpty() || emailFournisseur.isEmpty()) {
            showAlert("Erreur", "Tous les champs doivent être remplis", Alert.AlertType.ERROR);
            return;
        }
        if (mettreAJourFournisseur(fournisseurSelectionne.getIdFournisseur(), nomFournisseur, adresseFournisseur, telephoneFournisseur, emailFournisseur)) {
            if (parentController != null) {
                parentController.refreshTable();
            }
            fermerFenetre();
        } else {
            showAlert("Erreur", "Impossible de mettre à jour le fournisseur", Alert.AlertType.ERROR);
        }
    }

    private boolean mettreAJourFournisseur(int id, String nom, String adresse, String telephone, String email) {
        try (var conn = DB.getConnection()) {
            var stmt = conn.prepareStatement("UPDATE fournisseur SET nom = ?, adresse = ?, telephone = ?, email = ? WHERE idFournisseur = ?");
            stmt.setString(1, nom);
            stmt.setString(2, adresse);
            stmt.setString(3, telephone);
            stmt.setString(4, email);
            stmt.setInt(5, id);
            int rowsUpdated = stmt.executeUpdate();
            return rowsUpdated > 0;
        } catch (Exception e) {
            showAlert("Erreur BD", "Erreur lors de la mise à jour du fournisseur : " + e.getMessage(), Alert.AlertType.ERROR);
        }
        return false;
    }

    private void fermerFenetre() {
        Stage stage = (Stage) btAnnuler.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
