package com.isimm.stock.controller;

import javafx.beans.property.*;
import java.time.LocalDate;

public class Article {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty reference = new SimpleStringProperty();
    private final StringProperty designation = new SimpleStringProperty();
    private final IntegerProperty stock = new SimpleIntegerProperty();
    private final IntegerProperty stockMin = new SimpleIntegerProperty();
    private final StringProperty etat = new SimpleStringProperty();
    private final StringProperty type = new SimpleStringProperty();
    private final ObjectProperty<LocalDate> dateCreation = new SimpleObjectProperty<>();

    public Article(int id, String reference, String designation, int stock, int stockMin, String etat, String type, LocalDate dateCreation) {
        this.id.set(id);
        this.reference.set(reference);
        this.designation.set(designation);
        this.stock.set(stock);
        this.stockMin.set(stockMin);
        this.etat.set(etat);
        this.type.set(type);
        this.dateCreation.set(dateCreation);
    }

    public IntegerProperty idProperty() { return id; }
    public StringProperty referenceProperty() { return reference; }
    public StringProperty designationProperty() { return designation; }
    public IntegerProperty stockProperty() { return stock; }
    public IntegerProperty stockMinProperty() { return stockMin; }
    public StringProperty etatProperty() { return etat; }
    public StringProperty typeProperty() { return type; }
    public ObjectProperty<LocalDate> dateCreationProperty() { return dateCreation; }

    public int getId() { return id.get(); }
    public String getReference() { return reference.get(); }
    public String getDesignation() { return designation.get(); }
    public int getStock() { return stock.get(); }
    public int getStockMin() { return stockMin.get(); }
    public String getEtat() { return etat.get(); }
    public String getType() { return type.get(); }
    public LocalDate getDateCreation() { return dateCreation.get(); }

    public void setId(int id) { this.id.set(id); }
    public void setReference(String reference) { this.reference.set(reference); }
    public void setDesignation(String designation) { this.designation.set(designation); }
    public void setStock(int stock) { this.stock.set(stock); }
    public void setStockMin(int stockMin) { this.stockMin.set(stockMin); }
    public void setEtat(String etat) { this.etat.set(etat); }
    public void setType(String type) { this.type.set(type); }
    public void setDateCreation(LocalDate dateCreation) { this.dateCreation.set(dateCreation); }
}