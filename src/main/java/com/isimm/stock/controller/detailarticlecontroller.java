package com.isimm.stock.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;

public class detailarticlecontroller {

    @FXML private Button bteffacer;
    @FXML private Button btmodifier;
    @FXML private Button btretour;
    @FXML private Label date;
    @FXML private Label des;
    @FXML private Label etat;
    @FXML private Label ref;
    @FXML private Label stock;
    @FXML private Label stockmin;
    @FXML private Label type;

    @FXML private TableView<RepartitionLocal> tableview;
    @FXML private TableColumn<RepartitionLocal, String> localColumn;
    @FXML private TableColumn<RepartitionLocal, String> emplacementColumn;
    @FXML private TableColumn<RepartitionLocal, Integer> quantiteColumn;

    private Article currentArticle;
    private gestiondesarticlescontroller parentController;

    public void initialize() {
        localColumn.setCellValueFactory(new PropertyValueFactory<>("nomLocal"));
        emplacementColumn.setCellValueFactory(new PropertyValueFactory<>("emplacement"));
        quantiteColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));
    }

    @FXML
    void retour(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondesarticles.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) btretour.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void modifier(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/modifierunarticle.fxml"));
            Parent root = loader.load();
            modifierarticlecontroller controller = loader.getController();
            controller.setArticle(currentArticle);
            controller.setParentController(parentController);
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Modifier Article");
            stage.showAndWait();
            setArticle(currentArticle);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    void effacer(MouseEvent event) {
        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Confirmation de suppression");
        confirmation.setHeaderText(null);
        confirmation.setContentText("Êtes-vous sûr de vouloir supprimer cet article ?");
        confirmation.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                supprimerArticleDeBD(currentArticle.getId());
                if (parentController != null) {
                    parentController.refreshTable();
                }
                fermerFenetre();


            }
        });

    }

    @FXML
    void ouvrirFenetreAffectation(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/affecterarticlelocal.fxml"));
            Parent root = loader.load();

            affecterarticlelocalcontroller controller = loader.getController();
            controller.setArticle(currentArticle);

            Stage stage = new Stage();
            stage.setTitle("Affecter Article à un Local");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            loadRepartitionParLocal(currentArticle.getId());

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible d'ouvrir la fenêtre d'affectation.");
        }
    }

    private void supprimerArticleDeBD(int articleId) {
        String query = "DELETE FROM article WHERE idArticle = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, articleId);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                showAlert(Alert.AlertType.INFORMATION, "Succès", "Article supprimé avec succès.");
            } else {
                showAlert(Alert.AlertType.WARNING, "Échec", "Aucun article trouvé à supprimer.");
            }
        } catch (SQLException e) {
            showAlert(Alert.AlertType.ERROR, "Erreur BD", "Erreur lors de la suppression: " + e.getMessage());
        }
    }

    private void fermerFenetre() {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondesarticles.fxml"));
            Parent root = loader.load();


            Stage stage = (Stage) bteffacer.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion des articles");
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Erreur", "Impossible de charger la page de gestion des articles : " + e.getMessage());
        }
    }


    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public void setArticle(Article article) {
        this.currentArticle = article;
        ref.setText(article.getReference());
        des.setText(article.getDesignation());
        type.setText(article.getType());
        stock.setText(String.valueOf(article.getStock()));
        stockmin.setText(String.valueOf(article.getStockMin()));
        etat.setText(article.getEtat());
        date.setText(article.getDateCreation() != null ? article.getDateCreation().toString() : "Aucune");
        loadRepartitionParLocal(article.getId());
    }

    private void loadRepartitionParLocal(int idArticle) {
        ObservableList<RepartitionLocal> repartitionList = FXCollections.observableArrayList();
        String query = "SELECT l.nomLocal, l.emplacement, al.quantite " +
                "FROM article_local al " +
                "JOIN local l ON al.idLocal = l.idLocal " +
                "WHERE al.idArticle = ?";
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idArticle);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                repartitionList.add(new RepartitionLocal(
                        rs.getString("nomLocal"),
                        rs.getString("emplacement"),
                        rs.getInt("quantite")
                ));
            }
            tableview.setItems(repartitionList);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void setParentController(gestiondesarticlescontroller controller) {
        this.parentController = controller;
    }

    public static class RepartitionLocal {
        private final String nomLocal;
        private final String emplacement;
        private final int quantite;

        public RepartitionLocal(String nomLocal, String emplacement, int quantite) {
            this.nomLocal = nomLocal;
            this.emplacement = emplacement;
            this.quantite = quantite;
        }

        public String getNomLocal() {
            return nomLocal;
        }

        public String getEmplacement() {
            return emplacement;
        }

        public int getQuantite() {
            return quantite;
        }
    }
}
