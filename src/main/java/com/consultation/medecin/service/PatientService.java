package com.consultation.medecin.service;

import com.consultation.medecin.messaging.PatientQrPublisher;
import com.consultation.medecin.model.Patient;
import com.consultation.medecin.repository.PatientRepository;

import java.util.List;

public class PatientService {
    private final PatientRepository repository;

    public PatientService() {
        this(new PatientRepository());
    }

    public PatientService(PatientRepository repository) {
        this.repository = repository;
    }

    public List<Patient> getAll() {
        return repository.findAll();
    }

    public Patient getById(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Le parametre 'id' est obligatoire");
        }
        return repository.findById(id).orElseThrow(() -> new PatientNotFoundException(id));
    }

    /** Saves the patient, then asks the QR worker (through RabbitMQ) to create its QR code. */
    public Patient create(Patient patient) {
        validate(patient);
        Patient saved = repository.insert(patient);
        PatientQrPublisher.get().publish(saved.getId());
        return saved;
    }

    public Patient update(Integer id, Patient patient) {
        validate(patient);
        Patient existing = getById(id);
        existing.setNom(patient.getNom());
        existing.setPrenom(patient.getPrenom());
        existing.setDateNaissance(patient.getDateNaissance());
        existing.setSexe(patient.getSexe());
        existing.setTelephone(patient.getTelephone());
        existing.setAdresse(patient.getAdresse());
        return repository.update(existing);
    }

    public void delete(Integer id) {
        repository.delete(getById(id).getId());
    }

    private static void validate(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Les donnees du patient sont obligatoires");
        }
        if (isBlank(patient.getNom())) {
            throw new IllegalArgumentException("Le champ 'nom' est obligatoire");
        }
        if (isBlank(patient.getPrenom())) {
            throw new IllegalArgumentException("Le champ 'prenom' est obligatoire");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
