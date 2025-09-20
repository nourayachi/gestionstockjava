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

public class GestionCommandesInternesController {

    @FXML private TableView<CommandeInterne> commandesTable;
    @FXML private TableColumn<CommandeInterne, Integer> idColumn;
    @FXML private TableColumn<CommandeInterne, String> serviceColumn;
    @FXML private TableColumn<CommandeInterne, LocalDateTime> dateColumn;
    @FXML private TableColumn<CommandeInterne, String> statutColumn;

    @FXML private Button btnNouvelleCommande;
    @FXML private Button btnValider;
    @FXML private Button btnAnnuler;
    @FXML private Button btnRetour;
    @FXML private TextField rechercheField;

    private ObservableList<CommandeInterne> commandes = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configurerColonnesTable();
        chargerCommandesDepuisBD();
        configurerEcouteurs();
    }

    private void configurerColonnesTable() {
        idColumn.setCellValueFactory(cellData -> cellData.getValue().idCommandeProperty().asObject());
        serviceColumn.setCellValueFactory(cellData -> {
            Service service = trouverServiceParId(cellData.getValue().getIdService());
            return new SimpleStringProperty(service != null ? service.getNom() : "Inconnu");
        });
        dateColumn.setCellValueFactory(cellData -> cellData.getValue().dateCommandeProperty());
        statutColumn.setCellValueFactory(cellData -> cellData.getValue().statutProperty());
    }

    private void configurerEcouteurs() {
        commandesTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            boolean commandeSelectionnee = newSelection != null;
            btnValider.setDisable(!commandeSelectionnee || !"en_attente".equals(newSelection.getStatut()));
            btnAnnuler.setDisable(!commandeSelectionnee || !"en_attente".equals(newSelection.getStatut()));
        });
    }

    private void chargerCommandesDepuisBD() {
        String query = "SELECT * FROM commande_interne ORDER BY date_commande DESC";

        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement(query);
             ResultSet rs = stmt.executeQuery()) {

            commandes.clear();
            while (rs.next()) {
                CommandeInterne commande = creerCommandeDepuisResultSet(conn, rs);
                commandes.add(commande);
            }

            commandesTable.setItems(commandes);
        } catch (SQLException e) {
            afficherAlerte("Erreur BD", "Chargement des commandes échoué: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    private CommandeInterne creerCommandeDepuisResultSet(Connection conn, ResultSet rs) throws SQLException {
        CommandeInterne commande = new CommandeInterne(
                rs.getInt("id_commande"),
                rs.getInt("id_service"),
                rs.getTimestamp("date_commande").toLocalDateTime(),
                rs.getString("statut"),
                rs.getString("notes")
        );
        commande.setLignesCommande(chargerLignesCommande(conn, commande.getIdCommande()));
        return commande;
    }

    private List<LigneCommandeInterne> chargerLignesCommande(Connection conn, int idCommande) throws SQLException {
        List<LigneCommandeInterne> lignes = new ArrayList<>();
        String query = "SELECT l.*, a.designation FROM ligne_commande_interne l " +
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

    private LigneCommandeInterne creerLigneCommandeDepuisResultSet(ResultSet rs) throws SQLException {
        LigneCommandeInterne ligne = new LigneCommandeInterne(
                rs.getInt("id_ligne"),
                rs.getInt("id_commande"),
                rs.getInt("id_article"),
                rs.getInt("quantite")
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

        String query = "SELECT ci.*, s.nom AS nom_service FROM commande_interne ci " +
                "JOIN service s ON ci.id_service = s.idService " +
                "WHERE CAST(ci.id_commande AS CHAR) LIKE ? " +
                "OR ci.statut LIKE ? " +
                "OR s.nom LIKE ? " +
                "ORDER BY ci.date_commande DESC";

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
        }
    }

    @FXML
    private void nouvelleCommande(MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/Fxml/nouvelleCommandeInterne.fxml"));
            Parent root = loader.load();

            NouvelleCommandeInterneController controller = loader.getController();
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Nouvelle commande interne");
            stage.showAndWait();

            refreshTable();
        } catch (IOException e) {
            afficherAlerte("Erreur", "Ouverture formulaire échouée: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void validerCommande(MouseEvent event) {
        CommandeInterne commande = commandesTable.getSelectionModel().getSelectedItem();
        if (commande != null && "en_attente".equals(commande.getStatut())) {
            if (validerCommandeEnBD(commande)) {
                afficherAlerte("Succès", "Commande validée avec succès", Alert.AlertType.INFORMATION);
                refreshTable();
            }
        }
    }

    @FXML
    private void annulerCommande(MouseEvent event) {
        CommandeInterne commande = commandesTable.getSelectionModel().getSelectedItem();
        if (commande != null && "en_attente".equals(commande.getStatut())) {
            if (annulerCommandeEnBD(commande)) {
                afficherAlerte("Succès", "Commande annulée avec succès", Alert.AlertType.INFORMATION);
                refreshTable();
            }
        }
    }

    private boolean validerCommandeEnBD(CommandeInterne commande) {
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

    private boolean annulerCommandeEnBD(CommandeInterne commande) {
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
        String sql = "UPDATE commande_interne SET statut = ? WHERE id_commande = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, statut);
            stmt.setInt(2, idCommande);
            stmt.executeUpdate();
        }
    }

    private void mettreAJourStockArticles(Connection conn, List<LigneCommandeInterne> lignes) throws SQLException {
        String sql = "UPDATE article SET stockactuel = stockactuel - ? WHERE idArticle = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (LigneCommandeInterne ligne : lignes) {
                stmt.setInt(1, ligne.getQuantite());
                stmt.setInt(2, ligne.getIdArticle());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    private void enregistrerHistorique(Connection conn, int idCommande, String action, String details) throws SQLException {
        String sql = "INSERT INTO historique_commandes_internes (id_commande, action, date_action, details) " +
                "VALUES (?, ?, NOW(), ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, idCommande);
            stmt.setString(2, action);
            stmt.setString(3, details);
            stmt.executeUpdate();
        }
    }

    private Service trouverServiceParId(int idService) {
        try (Connection conn = DB.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM service WHERE idService = ?")) {
            stmt.setInt(1, idService);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return new Service(
                        rs.getInt("idService"),
                        rs.getString("nom"),
                        rs.getString("type"),
                        rs.getString("responsable"),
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

    public void refreshTable() {
        chargerCommandesDepuisBD();
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alerte = new Alert(type);
        alerte.setTitle(titre);
        alerte.setHeaderText(null);
        alerte.setContentText(message);
        alerte.showAndWait();
    }
}