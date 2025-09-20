package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class loginController {

    @FXML
    private Button connect;

    @FXML
    private PasswordField password;

    @FXML
    private ImageView quitter;

    @FXML
    private TextField user;

    @FXML
    void connect(MouseEvent event) {
        String username = user.getText();
        String pwd = password.getText();

        if (username.isEmpty() || pwd.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Champs vides", "Veuillez entrer le nom d'utilisateur et le mot de passe.");
        } else if (username.equals("admin") && pwd.equals("admin123")) {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondestock.fxml"));
                Parent root = loader.load();
                Stage stage = (Stage) connect.getScene().getWindow();
                stage.setScene(new Scene(root));
                stage.show();
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            showAlert(Alert.AlertType.ERROR, "Erreur", "Nom d'utilisateur ou mot de passe incorrect");
        }
    }

    @FXML
    void quitter(MouseEvent event) {
        Stage stage = (Stage) quitter.getScene().getWindow();
        stage.close();
    }

    private void showAlert(Alert.AlertType type, String title, String content) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
