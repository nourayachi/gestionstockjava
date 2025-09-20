package com.isimm.stock.controller;

import javafx.beans.property.*;
import java.time.LocalDateTime;

public class HistoriqueCommande {
    private final IntegerProperty idHistorique = new SimpleIntegerProperty();
    private final IntegerProperty idCommande = new SimpleIntegerProperty();
    private final StringProperty action = new SimpleStringProperty();
    private final ObjectProperty<LocalDateTime> dateAction = new SimpleObjectProperty<>();
    private final IntegerProperty idUtilisateur = new SimpleIntegerProperty();
    private final StringProperty details = new SimpleStringProperty();

    public HistoriqueCommande() {}

    public HistoriqueCommande(int idHistorique, int idCommande, String action,
                              LocalDateTime dateAction, int idUtilisateur, String details) {
        this.idHistorique.set(idHistorique);
        this.idCommande.set(idCommande);
        this.action.set(action);
        this.dateAction.set(dateAction);
        this.idUtilisateur.set(idUtilisateur);
        this.details.set(details);
    }

    // Getters et Setters
    public int getIdHistorique() { return idHistorique.get(); }
    public void setIdHistorique(int id) { this.idHistorique.set(id); }
    public IntegerProperty idHistoriqueProperty() { return idHistorique; }

    public int getIdCommande() { return idCommande.get(); }
    public void setIdCommande(int id) { this.idCommande.set(id); }
    public IntegerProperty idCommandeProperty() { return idCommande; }

    public String getAction() { return action.get(); }
    public void setAction(String action) { this.action.set(action); }
    public StringProperty actionProperty() { return action; }

    public LocalDateTime getDateAction() { return dateAction.get(); }
    public void setDateAction(LocalDateTime date) { this.dateAction.set(date); }
    public ObjectProperty<LocalDateTime> dateActionProperty() { return dateAction; }

    public int getIdUtilisateur() { return idUtilisateur.get(); }
    public void setIdUtilisateur(int id) { this.idUtilisateur.set(id); }
    public IntegerProperty idUtilisateurProperty() { return idUtilisateur; }

    public String getDetails() { return details.get(); }
    public void setDetails(String details) { this.details.set(details); }
    public StringProperty detailsProperty() { return details; }
}