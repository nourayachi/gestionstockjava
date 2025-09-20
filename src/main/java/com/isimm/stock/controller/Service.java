package com.isimm.stock.controller;

public class Service {
    private int idService;
    private String nom;
    private String type;
    private String responsable;
    private String telephone;
    private String email;

    public Service(int idService, String nom, String type, String responsable, String telephone, String email) {
        this.idService = idService;
        this.nom = nom;
        this.type = type;
        this.responsable = responsable;
        this.telephone = telephone;
        this.email = email;
    }

    public int getIdService() {
        return idService;
    }

    public void setIdService(int idService) {
        this.idService = idService;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public String getResponsable() {
        return responsable;
    }

    public void setResponsable(String responsable) {
        this.responsable = responsable;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
