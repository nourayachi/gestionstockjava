package com.isimm.stock.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class gestiondesarticlescontroller {

    @FXML private TableView<Article> articlesTable;
    @FXML private TableColumn<Article, Integer> idColumn;
    @FXML private TableColumn<Article, String> referenceColumn;
    @FXML private TableColumn<Article, String> designationColumn;
    @FXML private TableColumn<Article, String> typeColumn;
    @FXML private TableColumn<Article, Integer> quantiteColumn;
    @FXML private TableColumn<Article, Integer> stockMinColumn;
    @FXML private TableColumn<Article, String> statutColumn;
    @FXML private TableColumn<Article, LocalDate> expirationColumn;
    @FXML private Button ajout;
    @FXML private ImageView rech;
    @FXML private Button retour;
    @FXML private TextField rechercheField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private CheckBox critiquesCheck;

    @FXML
    public void initialize() {
        configurerColonnesTable();
        chargerArticlesDepuisBD();
        configurerFiltres();

        articlesTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && articlesTable.getSelectionModel().getSelectedItem() != null) {
                Article selectedArticle = articlesTable.getSelectionModel().getSelectedItem();
                afficherDetailArticle(selectedArticle);
            }
        });
    }

    private void configurerColonnesTable() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idProperty().asObject());
        referenceColumn.setCellValueFactory(cellData -> cellData.getValue().referenceProperty());
        designationColumn.setCellValueFactory(cellData -> cellData.getValue().designationProperty());
        typeColumn.setCellValueFactory(cellData -> cellData.getValue().typeProperty());
        quantiteColumn.setCellValueFactory(cellData -> cellData.getValue().stockProperty().asObject());
        stockMinColumn.setCellValueFactory(cellData -> cellData.getValue().stockMinProperty().asObject());
        statutColumn.setCellValueFactory(cellData -> cellData.getValue().etatProperty());
        expirationColumn.setCellValueFactory(cellData -> cellData.getValue().dateCreationProperty());
    }

    private void configurerFiltres() {
        typeCombo.getItems().addAll("Tous", "Consommable", "Durable");
        typeCombo.setValue("Tous");
    }

    private void chargerArticlesDepuisBD() {
        String requete = "SELECT idArticle, reference, designation, stockactuel, stockmin, etat, type, datePeremption FROM article ORDER BY idArticle DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(requete);
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<Article> articles = FXCollections.observableArrayList();

            while (rs.next()) {
                Article article = new Article(
                        rs.getInt("idArticle"),
                        rs.getString("reference"),
                        rs.getString("designation"),
                        rs.getInt("stockactuel"),
                        rs.getInt("stockmin"),
                        rs.getString("etat"),
                        rs.getString("type"),
                        rs.getDate("datePeremption") != null ? rs.getDate("datePeremption").toLocalDate() : null
                );
                articles.add(article);
            }

            articlesTable.setItems(articles);

        } catch (SQLException e) {
            afficherAlerte("Erreur Base de Données", "Échec du chargement des articles: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void rech(MouseEvent event) {
        String rechercheText = rechercheField.getText().trim();
        String typeSelection = typeCombo.getValue();
        boolean seulementCritiques = critiquesCheck.isSelected();

        StringBuilder requete = new StringBuilder(
                "SELECT idArticle, reference, designation, stockactuel, stockmin, etat, type, datePeremption " +
                        "FROM article WHERE 1=1"
        );

        List<Object> parameters = new ArrayList<>();

        if (!rechercheText.isEmpty()) {
            try {
                int idRecherche = Integer.parseInt(rechercheText);
                requete.append(" AND (idArticle = ? OR reference LIKE ? OR designation LIKE ?)");
                parameters.add(idRecherche);
                parameters.add("%" + rechercheText + "%");
                parameters.add("%" + rechercheText + "%");
            } catch (NumberFormatException e) {
                requete.append(" AND (reference LIKE ? OR designation LIKE ?)");
                parameters.add("%" + rechercheText + "%");
                parameters.add("%" + rechercheText + "%");
            }
        }

        if (seulementCritiques) {
            requete.append(" AND type = ?");
            parameters.add("Critique");
        }

        if (typeSelection != null && !typeSelection.equals("Tous") && !typeSelection.isEmpty()) {
            if (typeSelection.equalsIgnoreCase("Durable") || typeSelection.equalsIgnoreCase("Consommable")) {
                requete.append(" AND etat = ?");
                parameters.add(typeSelection);
            }
        }

        requete.append(" ORDER BY idArticle DESC");

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(requete.toString())) {

            for (int i = 0; i < parameters.size(); i++) {
                stmt.setObject(i + 1, parameters.get(i));
            }

            try (ResultSet rs = stmt.executeQuery()) {
                ObservableList<Article> articles = FXCollections.observableArrayList();

                while (rs.next()) {
                    Article article = new Article(
                            rs.getInt("idArticle"),
                            rs.getString("reference"),
                            rs.getString("designation"),
                            rs.getInt("stockactuel"),
                            rs.getInt("stockmin"),
                            rs.getString("etat"),
                            rs.getString("type"),
                            rs.getDate("datePeremption") != null ? rs.getDate("datePeremption").toLocalDate() : null
                    );
                    articles.add(article);
                }

                articlesTable.setItems(articles);

                if (articles.isEmpty()) {
                    afficherAlerte("Information", "Aucun article trouvé avec les critères sélectionnés.", Alert.AlertType.INFORMATION);
                }
            }
        } catch (SQLException e) {
            afficherAlerte("Erreur Base de Données", "Échec de la recherche: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void effacerFiltres(MouseEvent event) {
        rechercheField.clear();
        typeCombo.setValue("Tous");
        critiquesCheck.setSelected(false);
        chargerArticlesDepuisBD();
    }

    public void refreshTable() {
        chargerArticlesDepuisBD();
    }

    private void afficherDetailArticle(Article article) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/detaildunarticle.fxml"));
            Parent root = loader.load();

            detailarticlecontroller controller = loader.getController();
            controller.setArticle(article);
            controller.setParentController(this);

            Stage newStage = new Stage();
            newStage.setScene(new Scene(root));
            newStage.setTitle("Détail de l'article");
            newStage.show();


            Stage currentStage = (Stage) articlesTable.getScene().getWindow();
            currentStage.close();

        } catch (IOException e) {
            afficherAlerte("Erreur", "Impossible d'afficher les détails de l'article: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    @FXML
    void ajout(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/nouveauarticle.fxml"));
            Parent root = loader.load();
            Stage newStage = new Stage();
            newStage.setScene(new Scene(root));
            newStage.setTitle("Ajout d'un nouvel article");
            newStage.show();

            // Fermer la fenêtre actuelle
            Stage currentStage = (Stage) ajout.getScene().getWindow();
            currentStage.close();

        } catch (IOException e) {
            afficherAlerte("Erreur", "Échec du chargement de la page d'ajout: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    void retour(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/gestiondestock.fxml"));
            Parent root = loader.load();
            Stage stage = (Stage) retour.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.setTitle("Gestion de stock");
            stage.show();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Échec du retour à la gestion de stock: " + e.getMessage(), Alert.AlertType.ERROR);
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
