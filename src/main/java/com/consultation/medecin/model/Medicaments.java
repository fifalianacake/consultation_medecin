package com.consultation.medecin.model;

public class Medicaments {
    private Integer id;
    private String nom;
    private String forme;
    private String dosage;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getForme() { return forme; }
    public void setForme(String forme) { this.forme = forme; }
    public String getDosage() { return dosage; }
    public void setDosage(String dosage) { this.dosage = dosage; }
}
