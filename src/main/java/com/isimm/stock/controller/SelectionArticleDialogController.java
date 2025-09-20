package com.isimm.stock.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Stage;
import java.sql.*;

public class SelectionArticleDialogController {
    @FXML private TableView<Article> articlesTable;
    @FXML private TableColumn<Article, Integer> idCol;
    @FXML private TableColumn<Article, String> designationCol;
    @FXML private TableColumn<Article, Integer> stockCol;

    private Article articleSelectionne;

    @FXML
    public void initialize() {
        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        designationCol.setCellValueFactory(new PropertyValueFactory<>("designation"));
        stockCol.setCellValueFactory(new PropertyValueFactory<>("stock"));
    }

    public void chargerArticles() {
        try (Connection conn = DB.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT idArticle, designation, stockactuel FROM article")) {

            ObservableList<Article> articles = FXCollections.observableArrayList();
            while (rs.next()) {
                Article a = new Article(
                        rs.getInt("idArticle"),
                        "",
                        rs.getString("designation"),
                        rs.getInt("stockactuel"),
                        0,
                        "",
                        "",
                        null
                );
                articles.add(a);
            }
            articlesTable.setItems(articles);
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void selectionnerArticle() {
        articleSelectionne = articlesTable.getSelectionModel().getSelectedItem();
        ((Stage) articlesTable.getScene().getWindow()).close();
    }

    public Article getArticleSelectionne() {
        return articleSelectionne;
    }
    @FXML
    private void fermerDialog() {
        ((Stage) articlesTable.getScene().getWindow()).close();
    }
}