package com.isimm.stock.controller;

import javafx.beans.property.*;

public class LigneCommandeInterne {
    private final IntegerProperty idLigne = new SimpleIntegerProperty();
    private final IntegerProperty idCommande = new SimpleIntegerProperty();
    private final IntegerProperty idArticle = new SimpleIntegerProperty();
    private final IntegerProperty quantite = new SimpleIntegerProperty();
    private final StringProperty designationArticle = new SimpleStringProperty();

    public LigneCommandeInterne() {}

    public LigneCommandeInterne(int idLigne, int idCommande, int idArticle, int quantite) {
        this.idLigne.set(idLigne);
        this.idCommande.set(idCommande);
        this.idArticle.set(idArticle);
        this.quantite.set(quantite);
    }

    // Getters et Setters
    public int getIdLigne() { return idLigne.get(); }
    public void setIdLigne(int id) { this.idLigne.set(id); }
    public IntegerProperty idLigneProperty() { return idLigne; }

    public int getIdCommande() { return idCommande.get(); }
    public void setIdCommande(int id) { this.idCommande.set(id); }
    public IntegerProperty idCommandeProperty() { return idCommande; }

    public int getIdArticle() { return idArticle.get(); }
    public void setIdArticle(int id) { this.idArticle.set(id); }
    public IntegerProperty idArticleProperty() { return idArticle; }

    public int getQuantite() { return quantite.get(); }
    public void setQuantite(int quantite) { this.quantite.set(quantite); }
    public IntegerProperty quantiteProperty() { return quantite; }

    public String getDesignationArticle() { return designationArticle.get(); }
    public void setDesignationArticle(String designation) { this.designationArticle.set(designation); }
    public StringProperty designationArticleProperty() { return designationArticle; }
}