package com.consultation.medecin.model;

public class OrdonnanceDetails {
    private Integer id;
    private Integer ordonnanceId;
    private Integer medicamentId;
    private String posologie;
    private Integer dureeJours;
    private Integer quantite;

    private Medicaments medicament;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getOrdonnanceId() { return ordonnanceId; }
    public void setOrdonnanceId(Integer ordonnanceId) { this.ordonnanceId = ordonnanceId; }
    public Integer getMedicamentId() { return medicamentId; }
    public void setMedicamentId(Integer medicamentId) { this.medicamentId = medicamentId; }
    public String getPosologie() { return posologie; }
    public void setPosologie(String posologie) { this.posologie = posologie; }
    public Integer getDureeJours() { return dureeJours; }
    public void setDureeJours(Integer dureeJours) { this.dureeJours = dureeJours; }
    public Integer getQuantite() { return quantite; }
    public void setQuantite(Integer quantite) { this.quantite = quantite; }
    public Medicaments getMedicament() { return medicament; }
    public void setMedicament(Medicaments medicament) { this.medicament = medicament; }
}
