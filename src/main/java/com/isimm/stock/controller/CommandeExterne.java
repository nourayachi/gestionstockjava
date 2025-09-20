package com.isimm.stock.controller;

import javafx.beans.property.*;
import java.time.LocalDateTime;
import java.util.List;

public class CommandeExterne {
    private final IntegerProperty idCommande = new SimpleIntegerProperty();
    private final IntegerProperty idFournisseur = new SimpleIntegerProperty();
    private final ObjectProperty<LocalDateTime> dateCommande = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> dateLivraisonPrevue = new SimpleObjectProperty<>();
    private final ObjectProperty<LocalDateTime> dateLivraisonReelle = new SimpleObjectProperty<>();
    private final StringProperty statut = new SimpleStringProperty();
    private final DoubleProperty montantTotal = new SimpleDoubleProperty();
    private final StringProperty notes = new SimpleStringProperty();
    private List<LigneCommandeExterne> lignesCommande;

    public CommandeExterne() {}

    public CommandeExterne(int idCommande, int idFournisseur, LocalDateTime dateCommande,
                           LocalDateTime dateLivraisonPrevue, LocalDateTime dateLivraisonReelle,
                           String statut, double montantTotal, String notes) {
        this.idCommande.set(idCommande);
        this.idFournisseur.set(idFournisseur);
        this.dateCommande.set(dateCommande);
        this.dateLivraisonPrevue.set(dateLivraisonPrevue);
        this.dateLivraisonReelle.set(dateLivraisonReelle);
        this.statut.set(statut);
        this.montantTotal.set(montantTotal);
        this.notes.set(notes);
    }

    // Getters et Setters
    public int getIdCommande() { return idCommande.get(); }
    public void setIdCommande(int id) { this.idCommande.set(id); }
    public IntegerProperty idCommandeProperty() { return idCommande; }

    public int getIdFournisseur() { return idFournisseur.get(); }
    public void setIdFournisseur(int id) { this.idFournisseur.set(id); }
    public IntegerProperty idFournisseurProperty() { return idFournisseur; }

    public LocalDateTime getDateCommande() { return dateCommande.get(); }
    public void setDateCommande(LocalDateTime date) { this.dateCommande.set(date); }
    public ObjectProperty<LocalDateTime> dateCommandeProperty() { return dateCommande; }

    public LocalDateTime getDateLivraisonPrevue() { return dateLivraisonPrevue.get(); }
    public void setDateLivraisonPrevue(LocalDateTime date) { this.dateLivraisonPrevue.set(date); }
    public ObjectProperty<LocalDateTime> dateLivraisonPrevueProperty() { return dateLivraisonPrevue; }

    public LocalDateTime getDateLivraisonReelle() { return dateLivraisonReelle.get(); }
    public void setDateLivraisonReelle(LocalDateTime date) { this.dateLivraisonReelle.set(date); }
    public ObjectProperty<LocalDateTime> dateLivraisonReelleProperty() { return dateLivraisonReelle; }

    public String getStatut() { return statut.get(); }
    public void setStatut(String statut) { this.statut.set(statut); }
    public StringProperty statutProperty() { return statut; }

    public double getMontantTotal() { return montantTotal.get(); }
    public void setMontantTotal(double montant) { this.montantTotal.set(montant); }
    public DoubleProperty montantTotalProperty() { return montantTotal; }

    public String getNotes() { return notes.get(); }
    public void setNotes(String notes) { this.notes.set(notes); }
    public StringProperty notesProperty() { return notes; }

    public List<LigneCommandeExterne> getLignesCommande() { return lignesCommande; }
    public void setLignesCommande(List<LigneCommandeExterne> lignesCommande) {
        this.lignesCommande = lignesCommande;
    }
}