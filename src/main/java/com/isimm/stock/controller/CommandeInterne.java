package com.isimm.stock.controller;

import javafx.beans.property.*;
import java.time.LocalDateTime;
import java.util.List;

public class CommandeInterne {
    private final IntegerProperty idCommande = new SimpleIntegerProperty();
    private final IntegerProperty idService = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDateTime> dateCommande = new SimpleObjectProperty<>();
    private final StringProperty statut = new SimpleStringProperty();
    private final StringProperty notes = new SimpleStringProperty();
    private List<LigneCommandeInterne> lignesCommande;

    public CommandeInterne() {}

    public CommandeInterne(int idCommande, int idService, LocalDateTime dateCommande,
                           String statut, String notes) {
        this.idCommande.set(idCommande);
        this.idService.set(idService);
        this.dateCommande.set(dateCommande);
        this.statut.set(statut);
        this.notes.set(notes);
    }


    public int getIdCommande() { return idCommande.get(); }
    public void setIdCommande(int id) { this.idCommande.set(id); }
    public IntegerProperty idCommandeProperty() { return idCommande; }

    public int getIdService() { return idService.get(); }
    public void setIdService(int id) { this.idService.set(id); }
    public IntegerProperty idServiceProperty() { return idService; }

    public LocalDateTime getDateCommande() { return dateCommande.get(); }
    public void setDateCommande(LocalDateTime date) { this.dateCommande.set(date); }
    public ObjectProperty<LocalDateTime> dateCommandeProperty() { return dateCommande; }

    public String getStatut() { return statut.get(); }
    public void setStatut(String statut) { this.statut.set(statut); }
    public StringProperty statutProperty() { return statut; }

    public String getNotes() { return notes.get(); }
    public void setNotes(String notes) { this.notes.set(notes); }
    public StringProperty notesProperty() { return notes; }

    public List<LigneCommandeInterne> getLignesCommande() { return lignesCommande; }
    public void setLignesCommande(List<LigneCommandeInterne> lignesCommande) {
        this.lignesCommande = lignesCommande;
    }
}