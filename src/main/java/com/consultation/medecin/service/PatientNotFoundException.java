package com.consultation.medecin.service;

public class PatientNotFoundException extends RuntimeException {
    public PatientNotFoundException(Integer id) {
        super("Patient introuvable: " + id);
    }
}
