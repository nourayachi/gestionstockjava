package com.isimm.stock.controller;

public class ArticleLocalView {
    private String nomLocal;
    private String emplacement;
    private int quantite;

    public ArticleLocalView(String nomLocal, String emplacement, int quantite) {
        this.nomLocal = nomLocal;
        this.emplacement = emplacement;
        this.quantite = quantite;
    }

    public String getNomLocal() { return nomLocal; }
    public String getEmplacement() { return emplacement; }
    public int getQuantite() { return quantite; }
}
