package com.isimm.stock.controller;

import javafx.beans.property.SimpleDoubleProperty;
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
import javafx.util.Pair;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDate;
import java.util.Optional;

public class NouvelleCommandeExterneController {
    @FXML private ComboBox<Fournisseur> fournisseurCombo;
    @FXML private DatePicker dateLivraisonPicker;
    @FXML private TextArea notesArea;
    @FXML private TableView<LigneCommandeExterne> articlesTable;
    @FXML private TableColumn<LigneCommandeExterne, String> articleCol;
    @FXML private TableColumn<LigneCommandeExterne, Number> quantiteCol;
    @FXML private TableColumn<LigneCommandeExterne, Number> prixCol;
    @FXML private TableColumn<LigneCommandeExterne, Number> totalCol;
    @FXML private TableColumn<LigneCommandeExterne, Void> actionsCol;
    @FXML private Label totalLabel;

    private GestionCommandesExternesController parentController;
    private ObservableList<LigneCommandeExterne> lignesCommande = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configureTableColumns();
        chargerFournisseurs();
        dateLivraisonPicker.setValue(LocalDate.now().plusDays(7));
    }

    private void configureTableColumns() {
        articleCol.setCellValueFactory(new PropertyValueFactory<>("designationArticle"));
        quantiteCol.setCellValueFactory(new PropertyValueFactory<>("quantiteCommandee"));
        prixCol.setCellValueFactory(new PropertyValueFactory<>("prixUnitaire"));
        totalCol.setCellValueFactory(cellData ->
                new SimpleDoubleProperty(cellData.getValue().getQuantiteCommandee() * cellData.getValue().getPrixUnitaire())
        );

        articlesTable.setItems(lignesCommande);


        actionsCol.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("Supprimer");

            {
                deleteBtn.getStyleClass().add("delete-button");
                deleteBtn.setOnAction(event -> {
                    LigneCommandeExterne ligne = getTableView().getItems().get(getIndex());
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

    private void chargerFournisseurs() {
        try (Connection conn = DB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM fournisseur ORDER BY nom")) {

            ObservableList<Fournisseur> fournisseurs = FXCollections.observableArrayList();
            while (rs.next()) {
                Fournisseur f = new Fournisseur(
                        rs.getInt("idFournisseur"),
                        rs.getString("nom"),
                        rs.getString("adresse"),
                        rs.getString("telephone"),
                        rs.getString("email")
                );
                fournisseurs.add(f);
            }

            fournisseurCombo.setItems(fournisseurs);

            fournisseurCombo.setCellFactory(param -> new ListCell<Fournisseur>() {
                @Override
                protected void updateItem(Fournisseur item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getIdFournisseur() + " - " + item.getNom());
                    }
                }
            });

            fournisseurCombo.setButtonCell(new ListCell<Fournisseur>() {
                @Override
                protected void updateItem(Fournisseur item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getIdFournisseur() + " - " + item.getNom());
                    }
                }
            });

        } catch (SQLException e) {
            afficherAlerte("Erreur", "Chargement des fournisseurs échoué: " + e.getMessage(), Alert.AlertType.ERROR);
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

                LigneCommandeExterne ligne = new LigneCommandeExterne();
                ligne.setIdArticle(articleSelectionne.getId());
                ligne.setDesignationArticle(articleSelectionne.getDesignation());


                Optional<Pair<Integer, Double>> result = showQuantitePrixDialog();
                if (result.isPresent()) {
                    ligne.setQuantiteCommandee(result.get().getKey());
                    ligne.setPrixUnitaire(result.get().getValue());
                    lignesCommande.add(ligne);
                    updateTotal();
                }
            }
        } catch (IOException e) {
            afficherAlerte("Erreur", "Impossible d'ouvrir la sélection d'articles", Alert.AlertType.ERROR);
        }
    }

    private Optional<Pair<Integer, Double>> showQuantitePrixDialog() {
        TextInputDialog dialog = new TextInputDialog("1");
        dialog.setTitle("Détails de l'article");
        dialog.setHeaderText("Entrez la quantité et le prix unitaire");
        dialog.setContentText("Quantité:");

        Optional<String> result = dialog.showAndWait();
        if (result.isPresent()) {
            try {
                int quantite = Integer.parseInt(result.get());
                TextInputDialog prixDialog = new TextInputDialog("0.0");
                prixDialog.setTitle("Prix unitaire");
                prixDialog.setHeaderText(null);
                prixDialog.setContentText("Prix unitaire:");

                Optional<String> prixResult = prixDialog.showAndWait();
                if (prixResult.isPresent()) {
                    double prix = Double.parseDouble(prixResult.get());
                    return Optional.of(new Pair<>(quantite, prix));
                }
            } catch (NumberFormatException e) {
                afficherAlerte("Erreur", "Veuillez entrer des valeurs numériques valides", Alert.AlertType.ERROR);
            }
        }
        return Optional.empty();
    }
    @FXML
    private void enregistrerCommande() {
        if (fournisseurCombo.getValue() == null) {
            afficherAlerte("Erreur", "Veuillez sélectionner un fournisseur", Alert.AlertType.ERROR);
            return;
        }

        if (lignesCommande.isEmpty()) {
            afficherAlerte("Erreur", "Veuillez ajouter au moins un article", Alert.AlertType.ERROR);
            return;
        }

        try (Connection conn = DB.getConnection()) {
            conn.setAutoCommit(false);

            // Vérifier que tous les articles existent
            for (LigneCommandeExterne ligne : lignesCommande) {
                if (!articleExists(conn, ligne.getIdArticle())) {
                    afficherAlerte("Erreur", "L'article avec ID " + ligne.getIdArticle() + " n'existe pas",
                            Alert.AlertType.ERROR);
                    return;
                }
            }

            String sqlCommande = "INSERT INTO commande_externe (id_fournisseur, date_commande, date_livraison_prevue, statut, montant_total, notes) " +
                    "VALUES (?, NOW(), ?, 'en_attente', ?, ?)";

            try (PreparedStatement stmt = conn.prepareStatement(sqlCommande, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setInt(1, fournisseurCombo.getValue().getIdFournisseur());
                stmt.setDate(2, Date.valueOf(dateLivraisonPicker.getValue()));
                stmt.setDouble(3, calculerTotal());
                stmt.setString(4, notesArea.getText());

                int affectedRows = stmt.executeUpdate();
                if (affectedRows == 0) {
                    throw new SQLException("Échec de la création de la commande");
                }

                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        int idCommande = rs.getInt(1);


                        String sqlLigne = "INSERT INTO ligne_commande_externe (id_commande, id_article, quantite_commandee, prix_unitaire) " +
                                "VALUES (?, ?, ?, ?)";

                        try (PreparedStatement stmtLigne = conn.prepareStatement(sqlLigne)) {
                            for (LigneCommandeExterne ligne : lignesCommande) {
                                stmtLigne.setInt(1, idCommande);
                                stmtLigne.setInt(2, ligne.getIdArticle());
                                stmtLigne.setInt(3, ligne.getQuantiteCommandee());
                                stmtLigne.setDouble(4, ligne.getPrixUnitaire());
                                stmtLigne.addBatch();
                            }
                            stmtLigne.executeBatch();
                        }

                        enregistrerHistorique(conn, idCommande, "creation", "Commande créée");
                        conn.commit();
                        afficherAlerte("Succès", "Commande enregistrée avec succès", Alert.AlertType.INFORMATION);
                        fermer();
                    }
                }
            }
        } catch (SQLException e) {
            String message = "Erreur lors de l'enregistrement";
            if (e.getMessage().contains("foreign key constraint fails")) {
                message += "\nUn ou plusieurs articles référencés n'existent pas dans la base de données";
            } else {
                message += ": " + e.getMessage();
            }
            afficherAlerte("Erreur", message, Alert.AlertType.ERROR);
        }
    }

    private boolean articleExists(Connection conn, int idArticle) throws SQLException {
        String sql = "SELECT COUNT(*) FROM article WHERE idArticle = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idArticle);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    private double calculerTotal() {
        return lignesCommande.stream()
                .mapToDouble(l -> l.getQuantiteCommandee() * l.getPrixUnitaire())
                .sum();
    }

    private void updateTotal() {
        totalLabel.setText(String.format("%.2f DT", calculerTotal()));
    }

    private void enregistrerHistorique(Connection conn, int idCommande, String action, String details) throws SQLException {
        String sql = "INSERT INTO historique_commandes (id_commande, action, date_action, details) " +
                "VALUES (?, ?, NOW(), ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCommande);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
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

    public void setParentController(GestionCommandesExternesController parentController) {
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