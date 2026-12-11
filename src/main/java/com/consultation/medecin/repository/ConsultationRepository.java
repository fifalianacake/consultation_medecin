package com.consultation.medecin.repository;

import com.consultation.medecin.model.Consultations;
import com.consultation.medecin.model.Etablissements;
import com.consultation.medecin.model.Medecins;
import com.consultation.medecin.model.Parametres;
import com.consultation.medecin.model.Patient;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ConsultationRepository {
    private static final String SELECT = """
            SELECT c.id, c.patient_id, c.medecin_id, c.etablissement_id, c.date_consultation,
                   c.motif, c.diagnostic, c.observations,
                   p.nom AS p_nom, p.prenom AS p_prenom,
                   m.nom AS m_nom, m.prenom AS m_prenom, m.specialite AS m_specialite,
                   e.nom AS e_nom,
                   pa.id AS pa_id, pa.temperature, pa.tension_systolique, pa.tension_diastolique,
                   pa.poids, pa.pouls
            FROM consultations c
            JOIN patients p ON p.id = c.patient_id
            JOIN medecins m ON m.id = c.medecin_id
            JOIN etablissements e ON e.id = c.etablissement_id
            LEFT JOIN parametres pa ON pa.consultation_id = c.id
            """;
    private static final String ORDER = " ORDER BY c.date_consultation DESC, c.id DESC";

    public List<Consultations> findAll() {
        return Jdbc.list(SELECT + ORDER, ConsultationRepository::map);
    }

    public List<Consultations> findByPatient(int patientId) {
        return Jdbc.list(SELECT + " WHERE c.patient_id = ?" + ORDER, ConsultationRepository::map, patientId);
    }

    public Optional<Consultations> findById(int id) {
        return Jdbc.one(SELECT + " WHERE c.id = ?", ConsultationRepository::map, id);
    }

    public int save(Consultations c) {
        if (c.getId() == null) {
            return Jdbc.returningId("""
                    INSERT INTO consultations (patient_id, medecin_id, etablissement_id, date_consultation,
                                               motif, diagnostic, observations)
                    VALUES (?, ?, ?, COALESCE(?::timestamp, CURRENT_TIMESTAMP), ?, ?, ?) RETURNING id""",
                    c.getPatientId(), c.getMedecinId(), c.getEtablissementId(), c.getDateConsultation(),
                    c.getMotif(), c.getDiagnostic(), c.getObservations());
        }
        return Jdbc.returningId("""
                UPDATE consultations SET patient_id = ?, medecin_id = ?, etablissement_id = ?,
                       date_consultation = COALESCE(?::timestamp, date_consultation),
                       motif = ?, diagnostic = ?, observations = ?
                WHERE id = ? RETURNING id""",
                c.getPatientId(), c.getMedecinId(), c.getEtablissementId(), c.getDateConsultation(),
                c.getMotif(), c.getDiagnostic(), c.getObservations(), c.getId());
    }

    public void delete(int id) {
        Jdbc.update("DELETE FROM consultations WHERE id = ?", id);
    }

    public void saveParametres(int consultationId, Parametres p) {
        if (p == null || p.isEmpty()) {
            Jdbc.update("DELETE FROM parametres WHERE consultation_id = ?", consultationId);
            return;
        }
        Jdbc.update("""
                INSERT INTO parametres (consultation_id, temperature, tension_systolique, tension_diastolique, poids, pouls)
                VALUES (?, ?, ?, ?, ?, ?)
                ON CONFLICT (consultation_id) DO UPDATE SET temperature = EXCLUDED.temperature,
                    tension_systolique = EXCLUDED.tension_systolique, tension_diastolique = EXCLUDED.tension_diastolique,
                    poids = EXCLUDED.poids, pouls = EXCLUDED.pouls""",
                consultationId, p.getTemperature(), p.getTensionSystolique(), p.getTensionDiastolique(),
                p.getPoids(), p.getPouls());
    }

    public int countByPatient(int patientId) {
        return Jdbc.one("SELECT count(*) FROM consultations WHERE patient_id = ?", rs -> rs.getInt(1), patientId)
                .orElse(0);
    }

    private static Consultations map(ResultSet rs) throws SQLException {
        Consultations c = new Consultations();
        c.setId(rs.getInt("id"));
        c.setPatientId(rs.getInt("patient_id"));
        c.setMedecinId(rs.getInt("medecin_id"));
        c.setEtablissementId(rs.getInt("etablissement_id"));
        c.setDateConsultation(Jdbc.getDateTime(rs, "date_consultation"));
        c.setMotif(rs.getString("motif"));
        c.setDiagnostic(rs.getString("diagnostic"));
        c.setObservations(rs.getString("observations"));

        Patient patient = new Patient();
        patient.setId(c.getPatientId());
        patient.setNom(rs.getString("p_nom"));
        patient.setPrenom(rs.getString("p_prenom"));
        c.setPatient(patient);

        Medecins medecin = new Medecins();
        medecin.setId(c.getMedecinId());
        medecin.setNom(rs.getString("m_nom"));
        medecin.setPrenom(rs.getString("m_prenom"));
        medecin.setSpecialite(rs.getString("m_specialite"));
        c.setMedecin(medecin);

        Etablissements etablissement = new Etablissements();
        etablissement.setId(c.getEtablissementId());
        etablissement.setNom(rs.getString("e_nom"));
        c.setEtablissement(etablissement);

        Integer parametresId = Jdbc.getInteger(rs, "pa_id");
        if (parametresId != null) {
            Parametres p = new Parametres();
            p.setId(parametresId);
            p.setConsultationId(c.getId());
            p.setTemperature(Jdbc.getDouble(rs, "temperature"));
            p.setTensionSystolique(Jdbc.getInteger(rs, "tension_systolique"));
            p.setTensionDiastolique(Jdbc.getInteger(rs, "tension_diastolique"));
            p.setPoids(Jdbc.getDouble(rs, "poids"));
            p.setPouls(Jdbc.getInteger(rs, "pouls"));
            c.setParametres(p);
        }
        return c;
    }
}
