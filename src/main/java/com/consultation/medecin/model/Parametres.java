package com.consultation.medecin.model;

import com.fasterxml.jackson.annotation.JsonIgnore;

public class Parametres {
    private Integer id;
    private Integer consultationId;
    private Double temperature;
    private Integer tensionSystolique;
    private Integer tensionDiastolique;
    private Double poids;
    private Integer pouls;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getConsultationId() { return consultationId; }
    public void setConsultationId(Integer consultationId) { this.consultationId = consultationId; }
    public Double getTemperature() { return temperature; }
    public void setTemperature(Double temperature) { this.temperature = temperature; }
    public Integer getTensionSystolique() { return tensionSystolique; }
    public void setTensionSystolique(Integer tensionSystolique) { this.tensionSystolique = tensionSystolique; }
    public Integer getTensionDiastolique() { return tensionDiastolique; }
    public void setTensionDiastolique(Integer tensionDiastolique) { this.tensionDiastolique = tensionDiastolique; }
    public Double getPoids() { return poids; }
    public void setPoids(Double poids) { this.poids = poids; }
    public Integer getPouls() { return pouls; }
    public void setPouls(Integer pouls) { this.pouls = pouls; }

    @JsonIgnore
    public boolean isEmpty() {
        return temperature == null && tensionSystolique == null && tensionDiastolique == null
                && poids == null && pouls == null;
    }

    public String getTension() {
        if (tensionSystolique == null && tensionDiastolique == null) {
            return "";
        }
        return (tensionSystolique == null ? "?" : tensionSystolique) + "/"
                + (tensionDiastolique == null ? "?" : tensionDiastolique);
    }
}
