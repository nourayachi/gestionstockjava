package com.isimm.stock.controller;

import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

public class StatistiquesController implements Initializable {

    private static final Logger logger = Logger.getLogger(StatistiquesController.class.getName());

    @FXML private BarChart<String, Number> chartProduitsPopulaires;
    @FXML private PieChart chartRepartitionTypes;
    @FXML private PieChart chartRepartitionFournisseurs;
    @FXML private LineChart<String, Number> chartEvolutionStock;
    @FXML private ComboBox<String> periodeCombo;
    @FXML private VBox containerStats;
    @FXML private Button btnRetour;
    @FXML private ProgressIndicator progressIndicator;

    @Override
    public void initialize(URL location, ResourceBundle resources) {
        setupUI();
        loadDataAsync();
    }

    private void setupUI() {

        periodeCombo.getItems().addAll(
                "7 derniers jours",
                "30 derniers jours",
                "3 derniers mois",
                "6 derniers mois",
                "Cette année",
                "Toutes les données"
        );
        periodeCombo.setValue("6 derniers mois");


        initializeCharts();


        progressIndicator.setVisible(false);
    }

    private void initializeCharts() {

        chartProduitsPopulaires.setTitle("Top 5 des produits les plus consommés");
        chartRepartitionTypes.setTitle("Répartition par type d'article");
        chartRepartitionFournisseurs.setTitle("Répartition par fournisseur");
        chartEvolutionStock.setTitle("Évolution des stocks");


        CategoryAxis xAxis = (CategoryAxis) chartProduitsPopulaires.getXAxis();
        xAxis.setLabel("Produits");
        NumberAxis yAxis = (NumberAxis) chartProduitsPopulaires.getYAxis();
        yAxis.setLabel("Quantité consommée");
    }

    private void loadDataAsync() {
        progressIndicator.setVisible(true);

        new Thread(() -> {
            try {
                if (!testDatabaseConnection()) {
                    Platform.runLater(() -> {
                        showAlert("Erreur de connexion", "Impossible de se connecter à la base de données");
                        progressIndicator.setVisible(false);
                    });
                    return;
                }


                loadStatistics();

                Platform.runLater(() -> progressIndicator.setVisible(false));

            } catch (Exception e) {
                Platform.runLater(() -> {
                    showAlert("Erreur", "Une erreur est survenue lors du chargement des données");
                    progressIndicator.setVisible(false);
                    logger.log(Level.SEVERE, "Erreur lors du chargement des données", e);
                });
            }
        }).start();
    }

    private void loadStatistics() {
        loadPopularProductsChart();
        loadTypeDistribution();
        loadSupplierDistribution();
        loadStockEvolution();
    }

    private void loadPopularProductsChart() {
        String query = "SELECT a.designation, SUM(m.quantite) as total " +
                "FROM mouvement m " +
                "JOIN article a ON m.idArticle = a.idArticle " +
                "WHERE m.type = 'sortie' " + getPeriodFilter() +
                " GROUP BY a.designation " +
                "ORDER BY total DESC LIMIT 5";

        executeChartQuery(query, chartProduitsPopulaires, "Produits les plus consommés",
                rs -> new XYChart.Data<>(rs.getString("designation"), rs.getInt("total")));
    }

    private void loadStockEvolution() {
        String query = "SELECT DATE_FORMAT(date, '%Y-%m') as mois, " +
                "SUM(CASE WHEN type = 'entree' THEN quantite ELSE 0 END) as entrees, " +
                "SUM(CASE WHEN type = 'sortie' THEN quantite ELSE 0 END) as sorties " +
                "FROM mouvement " +
                "WHERE date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) " +
                "GROUP BY DATE_FORMAT(date, '%Y-%m') " +
                "ORDER BY mois";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();
            XYChart.Series<String, Number> inSeries = new XYChart.Series<>();
            inSeries.setName("Entrées");

            XYChart.Series<String, Number> outSeries = new XYChart.Series<>();
            outSeries.setName("Sorties");

            while (rs.next()) {
                inSeries.getData().add(new XYChart.Data<>(
                        rs.getString("mois"),
                        rs.getInt("entrees")));

                outSeries.getData().add(new XYChart.Data<>(
                        rs.getString("mois"),
                        rs.getInt("sorties")));
            }

            Platform.runLater(() -> {
                chartEvolutionStock.getData().clear();
                if (!inSeries.getData().isEmpty() || !outSeries.getData().isEmpty()) {
                    chartEvolutionStock.getData().addAll(inSeries, outSeries);
                }
            });
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors du chargement de l'évolution des stocks", e);
        }
    }

    private String getPeriodFilter() {
        switch(periodeCombo.getValue()) {
            case "7 derniers jours": return "AND date >= DATE_SUB(CURDATE(), INTERVAL 7 DAY) ";
            case "30 derniers jours": return "AND date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY) ";
            case "3 derniers mois": return "AND date >= DATE_SUB(CURDATE(), INTERVAL 3 MONTH) ";
            case "6 derniers mois": return "AND date >= DATE_SUB(CURDATE(), INTERVAL 6 MONTH) ";
            case "Cette année": return "AND YEAR(date) = YEAR(CURDATE()) ";
            default: return "";
        }
    }

    private void loadTypeDistribution() {
        String query = "SELECT type, COUNT(*) as count FROM article GROUP BY type";
        executePieChartQuery(query, chartRepartitionTypes,
                rs -> new PieChart.Data(rs.getString("type"), rs.getInt("count")));
    }

    private void loadSupplierDistribution() {
        String query = "SELECT f.nom, COUNT(ce.id_commande) as count " +
                "FROM commande_externe ce " +
                "JOIN fournisseur f ON ce.id_fournisseur = f.idFournisseur " +
                "GROUP BY f.nom";
        executePieChartQuery(query, chartRepartitionFournisseurs,
                rs -> new PieChart.Data(rs.getString("nom"), rs.getInt("count")));
    }

    private interface ResultSetChartDataProcessor {
        XYChart.Data<String, Number> process(ResultSet rs) throws SQLException;
    }

    private void executeChartQuery(String query, XYChart<String, Number> chart,
                                   String seriesName, ResultSetChartDataProcessor processor) {
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();
            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName(seriesName);

            while (rs.next()) {
                series.getData().add(processor.process(rs));
            }

            Platform.runLater(() -> {
                chart.getData().clear();
                chart.getData().add(series);
            });
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'exécution de la requête: " + query, e);
        }
    }

    private interface ResultSetPieDataProcessor {
        PieChart.Data process(ResultSet rs) throws SQLException;
    }

    private void executePieChartQuery(String query, PieChart chart,
                                      ResultSetPieDataProcessor processor) {
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {

            ResultSet rs = stmt.executeQuery();
            ObservableList<PieChart.Data> data = FXCollections.observableArrayList();

            while (rs.next()) {
                data.add(processor.process(rs));
            }

            Platform.runLater(() -> chart.setData(data));
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur lors de l'exécution de la requête: " + query, e);
        }
    }

    @FXML
    private void handleApplyFilters() {
        loadDataAsync();
    }

    @FXML
    private void handleExportPDF() {
        progressIndicator.setVisible(true);


        Platform.runLater(() -> {
            WritableImage snapshot = containerStats.snapshot(new SnapshotParameters(), null);


            new Thread(() -> {
                try {

                    BufferedImage bufferedImage = SwingFXUtils.fromFXImage(snapshot, null);


                    Platform.runLater(() -> {
                        FileChooser fileChooser = new FileChooser();
                        fileChooser.setTitle("Enregistrer le rapport");
                        fileChooser.getExtensionFilters().add(
                                new FileChooser.ExtensionFilter("Fichiers PNG", "*.png"));

                        String defaultFileName = "rapport_stock_" +
                                LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd")) + ".png";
                        fileChooser.setInitialFileName(defaultFileName);

                        File file = fileChooser.showSaveDialog(containerStats.getScene().getWindow());

                        if (file != null) {
                            try {
                                ImageIO.write(bufferedImage, "png", file);
                                showAlert("Export réussi", "Le rapport a été exporté avec succès !");
                            } catch (IOException e) {
                                logger.log(Level.SEVERE, "Erreur lors de l'export de l'image", e);
                                showAlert("Erreur d'export", "Une erreur est survenue lors de l'export : " + e.getMessage());
                            }
                        }

                        progressIndicator.setVisible(false);
                    });
                } catch (Exception e) {
                    logger.log(Level.SEVERE, "Erreur lors du traitement de l'image", e);
                    Platform.runLater(() -> {
                        showAlert("Erreur", "Une erreur est survenue lors de la génération du rapport.");
                        progressIndicator.setVisible(false);
                    });
                }
            }).start();
        });
    }


    @FXML
    private void handleReturn() {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Fxml/gestiondestock.fxml"));
            Stage stage = (Stage) btnRetour.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (Exception e) {
            showAlert("Erreur", "Impossible de retourner à la page de gestion: " + e.getMessage());
            logger.log(Level.SEVERE, "Erreur lors du retour à la page de gestion", e);
        }
    }

    private void showAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle(title);
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

    private boolean testDatabaseConnection() {
        try (Connection conn = DB.getConnection()) {
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Erreur de connexion à la base de données", e);
            return false;
        }
    }
}