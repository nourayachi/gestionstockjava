package com.isimm.stock.controller;

import javafx.beans.property.SimpleIntegerProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.util.Optional;

public class NouvelleCommandeInterneController {
    @FXML private ComboBox<Service> serviceCombo;
    @FXML private TextArea notesArea;
    @FXML private TableView<LigneCommandeInterne> articlesTable;
    @FXML private TableColumn<LigneCommandeInterne, String> articleCol;
    @FXML private TableColumn<LigneCommandeInterne, Number> quantiteCol;
    @FXML private TableColumn<LigneCommandeInterne, Void> actionsCol;
    @FXML private Label totalLabel;

    private GestionCommandesInternesController parentController;
    private ObservableList<LigneCommandeInterne> lignesCommande = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configureTableColumns();
        chargerServices();
    }

    private void configureTableColumns() {
        articleCol.setCellValueFactory(new PropertyValueFactory<>("designationArticle"));
        quantiteCol.setCellValueFactory(new PropertyValueFactory<>("quantite"));

        articlesTable.setItems(lignesCommande);

        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");

            {
                deleteBtn.getStyleClass().add("delete-button");
                deleteBtn.setOnAction(event -> {
                    LigneCommandeInterne ligne = getTableView().getItems().get(getIndex());
                    lignesCommande.remove(ligne);
                    updateTotal();
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    setGraphic(deleteBtn);
                }
            }
        });
    }

    private void chargerServices() {
        try (Connection conn = DB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM service ORDER BY nom")) {

            ObservableList<Service> services = FXCollections.observableArrayList();
            while (rs.next()) {
                Service s = new Service(
                        rs.getInt("idService"),
                        rs.getString("nom"),
                        rs.getString("type"),
                        rs.getString("responsable"),
                        rs.getString("telephone"),
                        rs.getString("email")
                );
                services.add(s);
            }

            serviceCombo.setItems(services);
            serviceCombo.setCellFactory(param -> new ListCell<Service>() {
                @Override
                protected void updateItem(Service item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getIdService() + " - " + item.getNom());
                    }
                }
            });

            serviceCombo.setButtonCell(new ListCell<Service>() {
                @Override
                protected void updateItem(Service item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getIdService() + " - " + item.getNom());
                    }
                }
            });

        } catch (SQLException e) {
            afficherAlerte("Erreur", "Chargement des services échoué: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void ajouterArticle() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/SelectionArticleDialog.fxml"));
            Parent root = loader.load();

            SelectionArticleDialogController controller = loader.getController();
            controller.chargerArticles();

            Stage dialogStage = new Stage();
            dialogStage.initModality(Modality.APPLICATION_MODAL);
            dialogStage.setScene(new Scene(root));
            dialogStage.showAndWait();

            Article articleSelectionne = controller.getArticleSelectionne();
            if (articleSelectionne != null) {
                Optional<Integer> quantite = demanderQuantite();
                if (quantite.isPresent()) {
                    LigneCommandeInterne ligne = new LigneCommandeInterne();
                    ligne.setIdArticle(articleSelectionne.getId());
                    ligne.setDesignationArticle(articleSelectionne.getDesignation());
                    ligne.setQuantite(quantite.get());
                    lignesCommande.add(ligne);
                    updateTotal();
                }
            }
        } catch (IOException e) {
            afficherAlerte("Erreur", "Impossible d'ouvrir la sélection d'articles", Alert.AlertType.ERROR);
        }
    }

    private Optional<Integer> demanderQuantite() {
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Quantité");
        dialog.setHeaderText("Entrez la quantité demandée");
        dialog.setContentText("Quantité:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                return Optional.of(Integer.parseInt(result.get()));
            } catch (NumberFormatException e) {
                afficherAlerte("Erreur", "Veuillez entrer un nombre valide", Alert.AlertType.ERROR);
            }
        }
        return Optional.empty();
    }

    @FXML
    private void enregistrerCommande() {
        if (serviceCombo.getValue() == null) {
            afficherAlerte("Erreur", "Veuillez sélectionner un service", Alert.AlertType.ERROR);
            return;
        }

        if (lignesCommande.isEmpty()) {
            afficherAlerte("Erreur", "Veuillez ajouter au moins un article", Alert.AlertType.ERROR);
            return;
        }

        Connection conn = null;
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false);

            // Vérification du stock
            for (LigneCommandeInterne ligne : lignesCommande) {
                if (!verifierStockDisponible(conn, ligne.getIdArticle(), ligne.getQuantite())) {
                    afficherAlerte("Erreur", "Stock insuffisant pour: " + ligne.getDesignationArticle(),
                            Alert.AlertType.ERROR);
                    return;
                }
            }

            // Enregistrement de la commande
            int idCommande = enregistrerCommandePrincipale(conn);

            // Enregistrement des lignes
            enregistrerLignesCommande(conn, idCommande);

            // Historique
            enregistrerHistoriqueInterne(conn, idCommande, "creation", "Commande créée");

            conn.commit();
            afficherAlerte("Succès", "Commande enregistrée avec succès", Alert.AlertType.INFORMATION);
            fermer();

        } catch (SQLException e) {
            rollbackTransaction(conn);
            afficherAlerte("Erreur", "Erreur d'enregistrement: " + e.getMessage(), Alert.AlertType.ERROR);
        } finally {
            closeConnection(conn);
        }
    }

    private int enregistrerCommandePrincipale(Connection conn) throws SQLException {
        String sql = "INSERT INTO commande_interne (id_service, date_commande, statut, notes) " +
                "VALUES (?, NOW(), 'en_attente', ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, serviceCombo.getValue().getIdService());
            stmt.setString(2, notesArea.getText());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        throw new SQLException("Échec de la création de la commande");
    }

    private void enregistrerLignesCommande(Connection conn, int idCommande) throws SQLException {
        String sql = "INSERT INTO ligne_commande_interne (id_commande, id_article, quantite) " +
                "VALUES (?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (LigneCommandeInterne ligne : lignesCommande) {
                stmt.setInt(1, idCommande);
                stmt.setInt(2, ligne.getIdArticle());
                stmt.setInt(3, ligne.getQuantite());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void enregistrerHistoriqueInterne(Connection conn, int idCommande, String action, String details)
            throws SQLException {
        String sql = "INSERT INTO historique_commandes_internes (id_commande, action, date_action, details) " +
                "VALUES (?, ?, NOW(), ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCommande);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
        }
    }

    private boolean verifierStockDisponible(Connection conn, int idArticle, int quantite) throws SQLException {
        String sql = "SELECT stockactuel FROM article WHERE idArticle = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idArticle);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt("stockactuel") >= quantite;
            }
        }
    }

    private void updateTotal() {
        int total = lignesCommande.stream()
                .mapToInt(LigneCommandeInterne::getQuantite)
                .sum();
        totalLabel.setText(total + " articles");
    }

    private void rollbackTransaction(Connection conn) {
        try {
            if (conn != null) conn.rollback();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void closeConnection(Connection conn) {
        try {
            if (conn != null) {
                conn.setAutoCommit(true);
                conn.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void annuler() {
        fermer();
    }

    private void fermer() {
        Stage stage = (Stage) totalLabel.getScene().getWindow();
        stage.close();
    }

    public void setParentController(GestionCommandesInternesController parentController) {
        this.parentController = parentController;
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alerte = new Alert(type);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}