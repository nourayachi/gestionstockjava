package com.isimm.stock.controller;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;

public class gestiondestockcontroller {

    @FXML
    private Button article;

    @FXML
    private ImageView close;

    @FXML
    private Button commandeexterne;

    @FXML
    private Button commandeinterne;

    @FXML
    private Button fournisseurs;

    @FXML
    private Button inventaire;

    @FXML
    private Button locaux;

    @FXML
    private Button services;

    @FXML
    private Button statistique;

    @FXML
    void article(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondesarticles.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) article.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void close(MouseEvent event) {
        Platform.exit();
    }

    @FXML
    void commandeexterne(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestionCommandesExternes.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) article.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void commandeinterne(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestionCommandesInternes.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) article.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void fournisseur(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondesfournisseurs.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) article.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void inventaire(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/inventaire.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) article.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void local(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondeslocaux.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) locaux.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void services(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondesservices.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) locaux.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void statistique(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/statistiques.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) locaux.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }

    }
}
