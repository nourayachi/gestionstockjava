package com.isimm.stock.controller;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseEvent;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class GestionCommandesExternesController {


    @FXML private TableView<CommandeExterne> commandesTable;
    @FXML private TableColumn<CommandeExterne, Integer> idColumn;
    @FXML private TableColumn<CommandeExterne, String> fournisseurColumn;
    @FXML private TableColumn<CommandeExterne, LocalDateTime> dateCommandeColumn;
    @FXML private TableColumn<CommandeExterne, String> statutColumn;
    @FXML private TableColumn<CommandeExterne, Number> montantColumn;

    @FXML private Button btnNouvelleCommande;
    @FXML private Button btnValider;
    @FXML private Button btnAnnuler;
    @FXML private Button btnRetour;
    @FXML private TextField rechercheField;

    private ObservableList<CommandeExterne> commandes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurerColonnesTable();
        chargerCommandesDepuisBD();
        configurerEcouteurs();
    }

    private void configurerColonnesTable() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idCommandeProperty().asObject());
        fournisseurColumn.setCellValueFactory(cellData -> {
            Fournisseur fournisseur = trouverFournisseurParId(cellData.getValue().getIdFournisseur());
            return new SimpleStringProperty(fournisseur != null ? fournisseur.getNom() : "Inconnu");
        });
        dateCommandeColumn.setCellValueFactory(cellData -> cellData.getValue().dateCommandeProperty());
        statutColumn.setCellValueFactory(cellData -> cellData.getValue().statutProperty());
        montantColumn.setCellValueFactory(cellData -> cellData.getValue().montantTotalProperty());
    }

    private void configurerEcouteurs() {
        commandesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean commandeSelectionnee = newSelection != null;
            btnValider.setDisable(!commandeSelectionnee || !"en_attente".equals(newSelection.getStatut()));
            btnAnnuler.setDisable(!commandeSelectionnee || !"en_attente".equals(newSelection.getStatut()));
        });
    }


    private void chargerCommandesDepuisBD() {
        String query = "SELECT * FROM commande_externe ORDER BY date_commande DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            commandes.clear();
            while (rs.next()) {
                CommandeExterne commande = creerCommandeDepuisResultSet(conn, rs);
                commandes.add(commande);
            }

            commandesTable.setItems(commandes);
        } catch (SQLException e) {
            afficherAlerte("Erreur BD", "Chargement des commandes échoué: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private CommandeExterne creerCommandeDepuisResultSet(Connection conn, ResultSet rs) throws SQLException {
        CommandeExterne commande = new CommandeExterne(
                rs.getInt("id_commande"),
                rs.getInt("id_fournisseur"),
                rs.getTimestamp("date_commande").toLocalDateTime(),
                rs.getTimestamp("date_livraison_prevue") != null ? rs.getTimestamp("date_livraison_prevue").toLocalDateTime() : null,
                rs.getTimestamp("date_livraison_reelle") != null ? rs.getTimestamp("date_livraison_reelle").toLocalDateTime() : null,
                rs.getString("statut"),
                rs.getDouble("montant_total"),
                rs.getString("notes")
        );
        commande.setLignesCommande(chargerLignesCommande(conn, commande.getIdCommande()));
        return commande;
    }

    private List<LigneCommandeExterne> chargerLignesCommande(Connection conn, int idCommande) throws SQLException {
        List<LigneCommandeExterne> lignes = new ArrayList<>();
        String query = "SELECT l.*, a.designation FROM ligne_commande_externe l " +
                "JOIN article a ON l.id_article = a.idArticle " +
                "WHERE l.id_commande = ?";

        try (PreparedStatement stmt = conn.prepareStatement(query)) {
            stmt.setInt(1, idCommande);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    lignes.add(creerLigneCommandeDepuisResultSet(rs));
                }
            }
        }
        return lignes;
    }

    private LigneCommandeExterne creerLigneCommandeDepuisResultSet(ResultSet rs) throws SQLException {
        LigneCommandeExterne ligne = new LigneCommandeExterne(
                rs.getInt("id_ligne"),
                rs.getInt("id_commande"),
                rs.getInt("id_article"),
                rs.getInt("quantite_commandee"),
                rs.getInt("quantite_recue"),
                rs.getDouble("prix_unitaire")
        );
        ligne.setDesignationArticle(rs.getString("designation"));
        return ligne;
    }

    @FXML
    private void rechercherCommandes(MouseEvent event) {
        String searchText = rechercheField.getText().trim();


        if (searchText.isEmpty()) {
            chargerCommandesDepuisBD();
            return;
        }


        String query = "SELECT ce.*, f.nom AS nom_fournisseur FROM commande_externe ce " +
                "JOIN fournisseur f ON ce.id_fournisseur = f.idFournisseur " +
                "WHERE CAST(ce.id_commande AS CHAR) LIKE ? " +
                "OR ce.statut LIKE ? " +
                "OR f.nom LIKE ? " +
                "ORDER BY ce.date_commande DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query)) {


            String searchPattern = "%" + searchText + "%";
            stmt.setString(1, searchPattern);
            stmt.setString(2, searchPattern);
            stmt.setString(3, searchPattern);

            ResultSet rs = stmt.executeQuery();
            commandes.clear();

            while (rs.next()) {
                commandes.add(creerCommandeDepuisResultSet(conn, rs));
            }


            if (commandes.isEmpty()) {
                afficherAlerte("Information", "Aucun résultat trouvé pour : " + searchText, Alert.AlertType.INFORMATION);
            }

        } catch (SQLException e) {
            afficherAlerte("Erreur", "Recherche échouée: " + e.getMessage(), Alert.AlertType.ERROR);
            e.printStackTrace();
        }
    }
    @FXML
    private void nouvelleCommande(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/nouvelleCommandeExterne.fxml"));
            Parent root = loader.load();

            NouvelleCommandeExterneController controller = loader.getController();
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Nouvelle commande externe");
            stage.showAndWait();

            refreshTable();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Ouverture formulaire échouée: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void validerCommande(MouseEvent event) {
        CommandeExterne commande = commandesTable.getSelectionModel().getSelectedItem();
        if (commande != null && "en_attente".equals(commande.getStatut())) {
            if (validerCommandeEnBD(commande)) {
                afficherAlerte("Succès", "Commande validée avec succès", Alert.AlertType.INFORMATION);
                refreshTable();
            }
        }
    }

    @FXML
    private void annulerCommande(MouseEvent event) {
        CommandeExterne commande = commandesTable.getSelectionModel().getSelectedItem();
        if (commande != null && "en_attente".equals(commande.getStatut())) {
            if (annulerCommandeEnBD(commande)) {
                afficherAlerte("Succès", "Commande annulée avec succès", Alert.AlertType.INFORMATION);
                refreshTable();
            }
        }
    }

    @FXML
    private void retour(MouseEvent event) {
        try {
            Parent root = FXMLLoader.load(getClass().getResource("/Fxml/gestiondestock.fxml"));
            Stage stage = (Stage) btnRetour.getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Retour impossible: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }


    private boolean validerCommandeEnBD(CommandeExterne commande) {
        Connection conn = null;
        try {
            conn = DB.getConnection();
            conn.setAutoCommit(false);

            mettreAJourStatutCommande(conn, commande.getIdCommande(), "validee");
            mettreAJourStockArticles(conn, commande.getLignesCommande());
            enregistrerHistorique(conn, commande.getIdCommande(), "validation", "Commande validée");

            conn.commit();
            return true;
        } catch (SQLException e) {
            rollbackTransaction(conn);
            afficherAlerte("Erreur BD", "Validation échouée: " + e.getMessage(), Alert.AlertType.ERROR);
            return false;
        } finally {
            restoreAutoCommit(conn);
        }
    }

    private boolean annulerCommandeEnBD(CommandeExterne commande) {
        try (Connection conn = DB.getConnection()) {
            mettreAJourStatutCommande(conn, commande.getIdCommande(), "annulee");
            enregistrerHistorique(conn, commande.getIdCommande(), "annulation", "Commande annulée");
            return true;
        } catch (SQLException e) {
            afficherAlerte("Erreur BD", "Annulation échouée: " + e.getMessage(), Alert.AlertType.ERROR);
            return false;
        }
    }

    private void mettreAJourStatutCommande(Connection conn, int idCommande, String statut) throws SQLException {
        String sql = "UPDATE commande_externe SET statut = ? WHERE id_commande = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, statut);
            stmt.setInt(2, idCommande);
            stmt.executeUpdate();
        }
    }

    private void mettreAJourStockArticles(Connection conn, List<LigneCommandeExterne> lignes) throws SQLException {
        String sql = "UPDATE article SET stockactuel = stockactuel + ? WHERE idArticle = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (LigneCommandeExterne ligne : lignes) {
                stmt.setInt(1, ligne.getQuantiteCommandee());
                stmt.setInt(2, ligne.getIdArticle());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void enregistrerHistorique(Connection conn, int idCommande, String action, String details) throws SQLException {
        String sql = "INSERT INTO historique_commandes (id_commande, action, date_action, details) VALUES (?, ?, NOW(), ?)";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCommande);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
        }
    }


    private Fournisseur trouverFournisseurParId(int idFournisseur) {
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM fournisseur WHERE idFournisseur = ?")) {
            stmt.setInt(1, idFournisseur);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Fournisseur(
                        rs.getInt("idFournisseur"),
                        rs.getString("nom"),
                        rs.getString("adresse"),
                        rs.getString("telephone"),
                        rs.getString("email")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    private void rollbackTransaction(Connection conn) {
        try {
            if (conn != null) conn.rollback();
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void restoreAutoCommit(Connection conn) {
        try {
            if (conn != null) conn.setAutoCommit(true);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alerte = new Alert(type);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }

    public void refreshTable() {
        chargerCommandesDepuisBD();
    }
}