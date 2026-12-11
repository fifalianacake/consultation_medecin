package com.consultation.medecin.service;

import com.consultation.medecin.model.Consultations;
import com.consultation.medecin.model.OrdonnanceDetails;
import com.consultation.medecin.model.Parametres;
import com.consultation.medecin.model.Patient;
import com.consultation.medecin.repository.ConsultationRepository;
import com.consultation.medecin.repository.OrdonnanceRepository;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static com.consultation.medecin.service.ReferentielService.notFound;
import static com.consultation.medecin.service.ReferentielService.required;

public class ConsultationService {
    private final ConsultationRepository consultations = new ConsultationRepository();
    private final OrdonnanceRepository ordonnances = new OrdonnanceRepository();
    private final PatientService patients = new PatientService();

    public List<Consultations> getAll(Integer patientId) {
        return patientId == null ? consultations.findAll() : consultations.findByPatient(patientId);
    }

    public Consultations get(Integer id) {
        Consultations c = consultations.findById(required(id)).orElseThrow(() -> notFound("Consultation", id));
        ordonnances.findByConsultation(c.getId()).ifPresent(c::setOrdonnance);
        return c;
    }

    public List<Consultations> getHistorique(int patientId) {
        List<Consultations> list = consultations.findByPatient(patientId);
        for (Consultations c : list) {
            ordonnances.findByConsultation(c.getId()).ifPresent(c::setOrdonnance);
        }
        return list;
    }

    public Map<String, Object> getFichePatient(Integer patientId) {
        Patient patient = patients.getById(patientId);
        Map<String, Object> fiche = new LinkedHashMap<>();
        fiche.put("patient", patient);
        fiche.put("consultations", getHistorique(patient.getId()));
        return fiche;
    }

    public int save(Consultations c, Parametres parametres) {
        if (c == null) {
            throw new IllegalArgumentException("Les donnees de la consultation sont obligatoires");
        }
        if (c.getPatientId() == null) throw new IllegalArgumentException("Choisissez un patient");
        if (c.getMedecinId() == null) throw new IllegalArgumentException("Choisissez un medecin");
        if (c.getEtablissementId() == null) throw new IllegalArgumentException("Choisissez un etablissement");
        validate(parametres); // before any write, so a refused value never leaves a half-saved consultation
        int id = consultations.save(c);
        consultations.saveParametres(id, parametres);
        return id;
    }

    public void delete(Integer id) {
        consultations.delete(required(id));
    }

    private static void validate(Parametres p) {
        if (p == null) {
            return;
        }
        if (p.getTemperature() != null && (p.getTemperature() < 30 || p.getTemperature() > 45)) {
            throw new IllegalArgumentException("La temperature doit etre entre 30 et 45 °C");
        }
        if (p.getPoids() != null && p.getPoids() <= 0) {
            throw new IllegalArgumentException("Le poids doit etre positif");
        }
        if (p.getPoids() != null && p.getPoids() >= 1000) {
            throw new IllegalArgumentException("Le poids doit etre inferieur a 1000 kg");
        }
        if (p.getPouls() != null && p.getPouls() <= 0) {
            throw new IllegalArgumentException("Le pouls doit etre positif");
        }
        if ((p.getTensionSystolique() != null && p.getTensionSystolique() <= 0)
                || (p.getTensionDiastolique() != null && p.getTensionDiastolique() <= 0)) {
            throw new IllegalArgumentException("La tension doit etre positive");
        }
    }


    public OrdonnanceDetails getLigne(Integer id) {
        return ordonnances.findLigne(required(id)).orElseThrow(() -> notFound("Ligne d'ordonnance", id));
    }

    public int consultationOfLigne(Integer ligneId) {
        return ordonnances.consultationOfLigne(required(ligneId))
                .orElseThrow(() -> notFound("Ligne d'ordonnance", ligneId));
    }


    public void saveLigne(Integer consultationId, OrdonnanceDetails ligne) {
        if (ligne == null || ligne.getMedicamentId() == null) {
            throw new IllegalArgumentException("Choisissez un medicament");
        }
        if (ligne.getPosologie() == null || ligne.getPosologie().isBlank()) {
            throw new IllegalArgumentException("Le champ 'posologie' est obligatoire");
        }
        if ((ligne.getDureeJours() != null && ligne.getDureeJours() <= 0)
                || (ligne.getQuantite() != null && ligne.getQuantite() <= 0)) {
            throw new IllegalArgumentException("La duree et la quantite doivent etre positives");
        }
        if (ligne.getId() == null) {
            get(consultationId); // the consultation must exist
            ligne.setOrdonnanceId(ordonnances.ensureForConsultation(consultationId));
        }
        ordonnances.saveLigne(ligne);
    }

    public void deleteLigne(Integer ligneId) {
        ordonnances.deleteLigne(required(ligneId));
    }

    public void deleteOrdonnance(Integer consultationId) {
        ordonnances.deleteByConsultation(required(consultationId));
    }
}
