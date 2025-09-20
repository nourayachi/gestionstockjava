package com.isimm.stock.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import javafx.util.Callback;

import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class InventaireController implements Initializable {

    @FXML private TableView<ArticleLocalView> inventaireTable;
    @FXML private TableColumn<ArticleLocalView, String> articleColumn;
    @FXML private TableColumn<ArticleLocalView, String> localColumn;
    @FXML private TableColumn<ArticleLocalView, String> emplacementColumn;
    @FXML private TableColumn<ArticleLocalView, Integer> quantiteColumn;

    @FXML private ComboBox<String> typeInventaireCombo;
    @FXML private ComboBox<Locale> localCombo;
    @FXML private ComboBox<String> typeArticleCombo;
    @FXML private Button btnActualiser;
    @FXML private Button btnGenererBilan;
    @FXML private Button btnRetour;
    @FXML private Label lblTotalStocks;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        configurerTableau();
        initialiserComposants();
        chargerDonneesInitiales();
    }

    private void configurerTableau() {
        articleColumn.setCellValueFactory(cellData -> {
            String nomLocal = cellData.getValue().getNomLocal();
            String articles = getArticlesPourLocal(nomLocal);
            return new SimpleStringProperty(articles);
        });

        localColumn.setCellValueFactory(new PropertyValueFactory<>("nomLocal"));
        emplacementColumn.setCellValueFactory(new PropertyValueFactory<>("emplacement"));
        quantiteColumn.setCellValueFactory(new PropertyValueFactory<>("quantite"));

        articleColumn.setStyle("-fx-alignment: CENTER_LEFT;");
        quantiteColumn.setStyle("-fx-alignment: CENTER_RIGHT;");
    }

    private String getArticlesPourLocal(String nomLocal) {
        StringBuilder sb = new StringBuilder();
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT a.designation, al.quantite, a.etat " +
                             "FROM article_local al " +
                             "JOIN article a ON al.idArticle = a.idArticle " +
                             "JOIN local l ON al.idLocal = l.idLocal " +
                             "WHERE l.nomLocal = ? " +
                             "ORDER BY a.designation")) {

            stmt.setString(1, nomLocal);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                if (sb.length() > 0) sb.append("\n");
                sb.append("- ").append(rs.getString("designation"))
                        .append(" (")
                        .append(rs.getInt("quantite"))
                        .append(" - ")
                        .append(rs.getString("etat"))
                        .append(")");
            }
        } catch (SQLException e) {
            afficherErreur("Erreur", "Chargement des articles impossible", e);
        }
        return sb.toString();
    }

    private void initialiserComposants() {
        // Configuration des ComboBox
        typeInventaireCombo.getItems().addAll(
                "Vue globale (bilan annuel)",
                "Vue détaillée par local"
        );
        typeInventaireCombo.setValue("Vue globale (bilan annuel)");

        // Correction du ComboBox typeArticleCombo
        typeArticleCombo.getItems().addAll("Tous", "Consommable", "Durable");
        typeArticleCombo.setValue("Tous");

        // Style des boutons
        btnRetour.setStyle("-fx-background-color: #f44336; -fx-text-fill: white; -fx-font-weight: bold;");

        configurerComboBoxLocal();
        gererEvenements();
    }

    private void configurerComboBoxLocal() {
        localCombo.setCellFactory(new Callback<ListView<Locale>, ListCell<Locale>>() {
            @Override
            public ListCell<Locale> call(ListView<Locale> param) {
                return new ListCell<Locale>() {
                    @Override
                    protected void updateItem(Locale item, boolean empty) {
                        super.updateItem(item, empty);
                        setText(item == null ? "" : item.getNomLocal());
                    }
                };
            }
        });

        localCombo.setButtonCell(new ListCell<Locale>() {
            @Override
            protected void updateItem(Locale item, boolean empty) {
                super.updateItem(item, empty);
                setText(item == null ? "" : item.getNomLocal());
            }
        });

        chargerLocaux();
    }

    private void chargerLocaux() {
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM local ORDER BY nomLocal");
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<Locale> locaux = FXCollections.observableArrayList();
            while (rs.next()) {
                locaux.add(new Locale(
                        rs.getInt("idLocal"),
                        rs.getString("nomLocal"),
                        rs.getString("emplacement")
                ));
            }

            localCombo.setItems(locaux);
            if (!locaux.isEmpty()) {
                localCombo.getSelectionModel().selectFirst();
            }
        } catch (SQLException e) {
            afficherErreur("Erreur", "Chargement des locaux impossible", e);
        }
    }

    private void gererEvenements() {
        typeInventaireCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            boolean modeDetail = newVal.contains("détaillée");
            localCombo.setDisable(!modeDetail);
            typeArticleCombo.setDisable(!modeDetail);
            chargerDonneesInitiales();
        });

        localCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && typeInventaireCombo.getValue().contains("détaillée")) {
                chargerDonneesInitiales();
            }
        });

        typeArticleCombo.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null && typeInventaireCombo.getValue().contains("détaillée")) {
                chargerDonneesInitiales();
            }
        });
    }

    private void chargerDonneesInitiales() {
        if (typeInventaireCombo.getValue().contains("globale")) {
            chargerVueGlobale();
        } else {
            chargerVueDetaillee();
        }
        calculerTotalStocks();
    }

    private void chargerVueGlobale() {
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                     "SELECT l.nomLocal, l.emplacement, SUM(al.quantite) as quantite " +
                             "FROM article_local al " +
                             "JOIN local l ON al.idLocal = l.idLocal " +
                             "GROUP BY l.nomLocal, l.emplacement");
             ResultSet rs = stmt.executeQuery()) {

            ObservableList<ArticleLocalView> data = FXCollections.observableArrayList();
            while (rs.next()) {
                data.add(new ArticleLocalView(
                        rs.getString("nomLocal"),
                        rs.getString("emplacement"),
                        rs.getInt("quantite")
                ));
            }
            inventaireTable.setItems(data);
        } catch (SQLException e) {
            afficherErreur("Erreur", "Chargement de la vue globale impossible", e);
        }
    }

    private void chargerVueDetaillee() {
        try {
            StringBuilder query = new StringBuilder(
                    "SELECT l.nomLocal, l.emplacement, SUM(al.quantite) as quantite " +
                            "FROM article_local al " +
                            "JOIN local l ON al.idLocal = l.idLocal " +
                            "JOIN article a ON al.idArticle = a.idArticle " +
                            "WHERE 1=1 "
            );

            if (localCombo.getValue() != null) {
                query.append("AND l.idLocal = ? ");
            }

            if (!typeArticleCombo.getValue().equals("Tous")) {
                String etat = typeArticleCombo.getValue().equals("Consommable") ? "consommable" : "durable";
                query.append("AND a.etat = ? ");
            }

            query.append("GROUP BY l.nomLocal, l.emplacement ORDER BY l.nomLocal");

            try (Connection conn = DB.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(query.toString())) {

                int paramIndex = 1;
                if (localCombo.getValue() != null) {
                    stmt.setInt(paramIndex++, localCombo.getValue().getIdLocal());
                }
                if (!typeArticleCombo.getValue().equals("Tous")) {
                    String etat = typeArticleCombo.getValue().equals("Consommable") ? "consommable" : "durable";
                    stmt.setString(paramIndex, etat);
                }

                ResultSet rs = stmt.executeQuery();
                ObservableList<ArticleLocalView> data = FXCollections.observableArrayList();
                while (rs.next()) {
                    data.add(new ArticleLocalView(
                            rs.getString("nomLocal"),
                            rs.getString("emplacement"),
                            rs.getInt("quantite")
                    ));
                }
                inventaireTable.setItems(data);
            }
        } catch (SQLException e) {
            afficherErreur("Erreur", "Chargement de la vue détaillée impossible", e);
        }
    }

    private void calculerTotalStocks() {
        int total = inventaireTable.getItems().stream()
                .mapToInt(ArticleLocalView::getQuantite)
                .sum();
        lblTotalStocks.setText(String.valueOf(total));
    }

    @FXML
    private void actualiserAffichage() {
        chargerDonneesInitiales();
    }

    @FXML
    private void genererBilanAnnuel() {
        try {
            String typeRapport = typeInventaireCombo.getValue().contains("globale")
                    ? "Bilan annuel des stocks"
                    : "Inventaire détaillé par local";

            afficherAlerte("Rapport généré",
                    typeRapport + " créé avec succès\nTotal stocks: " + lblTotalStocks.getText(),
                    Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            afficherErreur("Erreur", "Échec de génération du rapport", e);
        }
    }

    @FXML
    private void retourGestionStock() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Fxml/gestiondestock.fxml"));
            Stage stage = (Stage) btnRetour.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            afficherErreur("Erreur", "Impossible de retourner à la page de gestion", e);
        }
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void afficherErreur(String titre, String message, Exception e) {
        System.err.println(message + ": " + e.getMessage());
        afficherAlerte(titre, message + "\nDétails: " + e.getMessage(), Alert.AlertType.ERROR);
    }}