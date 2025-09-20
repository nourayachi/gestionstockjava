package com.isimm.stock.controller;

public class Locale {
    private int idLocal;
    private String nomLocal;
    private String emplacement;

    public Locale(int idLocal, String nomLocal, String emplacement) {
        this.idLocal = idLocal;
        this.nomLocal = nomLocal;
        this.emplacement = emplacement;
    }

    // Getters et setters
    public int getIdLocal() {
        return idLocal;
    }

    public void setIdLocal(int idLocal) {
        this.idLocal = idLocal;
    }

    public String getNomLocal() {
        return nomLocal;
    }

    public void setNomLocal(String nomLocal) {
        this.nomLocal = nomLocal;
    }

    public String getEmplacement() {
        return emplacement;
    }

    public void setEmplacement(String emplacement) {
        this.emplacement = emplacement;
    }
}