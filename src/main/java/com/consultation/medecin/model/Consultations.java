package com.consultation.medecin.model;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

/**
 * Row of {@code consultations}. The *Id fields are what forms and the database use; patient, medecin,
 * etablissement, parametres and ordonnance are filled when reading, for display and for the API.
 */
public class Consultations {
    private Integer id;
    private Integer patientId;
    private Integer medecinId;
    private Integer etablissementId;

    @JsonFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    private LocalDateTime dateConsultation;

    private String motif;
    private String diagnostic;
    private String observations;

    private Patient patient;
    private Medecins medecin;
    private Etablissements etablissement;
    private Parametres parametres;
    private Ordonnances ordonnance;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public Integer getPatientId() { return patientId; }
    public void setPatientId(Integer patientId) { this.patientId = patientId; }
    public Integer getMedecinId() { return medecinId; }
    public void setMedecinId(Integer medecinId) { this.medecinId = medecinId; }
    public Integer getEtablissementId() { return etablissementId; }
    public void setEtablissementId(Integer etablissementId) { this.etablissementId = etablissementId; }
    public LocalDateTime getDateConsultation() { return dateConsultation; }
    public void setDateConsultation(LocalDateTime dateConsultation) { this.dateConsultation = dateConsultation; }
    public String getMotif() { return motif; }
    public void setMotif(String motif) { this.motif = motif; }
    public String getDiagnostic() { return diagnostic; }
    public void setDiagnostic(String diagnostic) { this.diagnostic = diagnostic; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
    public Patient getPatient() { return patient; }
    public void setPatient(Patient patient) { this.patient = patient; }
    public Medecins getMedecin() { return medecin; }
    public void setMedecin(Medecins medecin) { this.medecin = medecin; }
    public Etablissements getEtablissement() { return etablissement; }
    public void setEtablissement(Etablissements etablissement) { this.etablissement = etablissement; }
    public Parametres getParametres() { return parametres; }
    public void setParametres(Parametres parametres) { this.parametres = parametres; }
    public Ordonnances getOrdonnance() { return ordonnance; }
    public void setOrdonnance(Ordonnances ordonnance) { this.ordonnance = ordonnance; }
}
