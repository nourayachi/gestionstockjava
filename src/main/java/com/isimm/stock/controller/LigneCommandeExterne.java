package com.isimm.stock.controller;

import javafx.beans.property.*;

public class LigneCommandeExterne {
    private final IntegerProperty idLigne = new SimpleIntegerProperty();
    private final IntegerProperty idCommande = new SimpleIntegerProperty();
    private final IntegerProperty idArticle = new SimpleIntegerProperty();
    private final IntegerProperty quantiteCommandee = new SimpleIntegerProperty();
    private final IntegerProperty quantiteRecue = new SimpleIntegerProperty();
    private final DoubleProperty prixUnitaire = new SimpleDoubleProperty();
    private final StringProperty designationArticle = new SimpleStringProperty();

    public LigneCommandeExterne() {}

    public LigneCommandeExterne(int idLigne, int idCommande, int idArticle,
                                int quantiteCommandee, int quantiteRecue,
                                double prixUnitaire) {
        this.idLigne.set(idLigne);
        this.idCommande.set(idCommande);
        this.idArticle.set(idArticle);
        this.quantiteCommandee.set(quantiteCommandee);
        this.quantiteRecue.set(quantiteRecue);
        this.prixUnitaire.set(prixUnitaire);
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

    public int getQuantiteCommandee() { return quantiteCommandee.get(); }
    public void setQuantiteCommandee(int quantite) { this.quantiteCommandee.set(quantite); }
    public IntegerProperty quantiteCommandeeProperty() { return quantiteCommandee; }

    public int getQuantiteRecue() { return quantiteRecue.get(); }
    public void setQuantiteRecue(int quantite) { this.quantiteRecue.set(quantite); }
    public IntegerProperty quantiteRecueProperty() { return quantiteRecue; }

    public double getPrixUnitaire() { return prixUnitaire.get(); }
    public void setPrixUnitaire(double prix) { this.prixUnitaire.set(prix); }
    public DoubleProperty prixUnitaireProperty() { return prixUnitaire; }

    public String getDesignationArticle() { return designationArticle.get(); }
    public void setDesignationArticle(String designation) { this.designationArticle.set(designation); }
    public StringProperty designationArticleProperty() { return designationArticle; }
}