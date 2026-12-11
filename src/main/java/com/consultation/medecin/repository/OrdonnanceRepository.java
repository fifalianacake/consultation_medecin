package com.consultation.medecin.repository;

import com.consultation.medecin.model.Medicaments;
import com.consultation.medecin.model.OrdonnanceDetails;
import com.consultation.medecin.model.Ordonnances;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class OrdonnanceRepository {
    private static final String SELECT_LIGNE = """
            SELECT d.id, d.ordonnance_id, d.medicament_id, d.posologie, d.duree_jours, d.quantite,
                   md.nom AS md_nom, md.forme AS md_forme, md.dosage AS md_dosage
            FROM ordonnance_details d
            JOIN medicaments md ON md.id = d.medicament_id
            """;

    public Optional<Ordonnances> findByConsultation(int consultationId) {
        Optional<Ordonnances> ordonnance = Jdbc.one(
                "SELECT id, consultation_id, date_emission FROM ordonnances WHERE consultation_id = ?",
                OrdonnanceRepository::mapOrdonnance, consultationId);
        ordonnance.ifPresent(o -> o.setLignes(Jdbc.list(SELECT_LIGNE + " WHERE d.ordonnance_id = ? ORDER BY d.id",
                OrdonnanceRepository::mapLigne, o.getId())));
        return ordonnance;
    }

    public int ensureForConsultation(int consultationId) {
        return Jdbc.returningId("""
                INSERT INTO ordonnances (consultation_id) VALUES (?)
                ON CONFLICT (consultation_id) DO UPDATE SET consultation_id = EXCLUDED.consultation_id
                RETURNING id""", consultationId);
    }

    public void deleteByConsultation(int consultationId) {
        Jdbc.update("DELETE FROM ordonnances WHERE consultation_id = ?", consultationId);
    }

    public Optional<OrdonnanceDetails> findLigne(int id) {
        return Jdbc.one(SELECT_LIGNE + " WHERE d.id = ?", OrdonnanceRepository::mapLigne, id);
    }

    public Optional<Integer> consultationOfLigne(int ligneId) {
        return Jdbc.one("""
                SELECT o.consultation_id FROM ordonnance_details d
                JOIN ordonnances o ON o.id = d.ordonnance_id WHERE d.id = ?""", rs -> rs.getInt(1), ligneId);
    }

    public int saveLigne(OrdonnanceDetails d) {
        if (d.getId() == null) {
            return Jdbc.returningId("""
                    INSERT INTO ordonnance_details (ordonnance_id, medicament_id, posologie, duree_jours, quantite)
                    VALUES (?, ?, ?, ?, ?) RETURNING id""",
                    d.getOrdonnanceId(), d.getMedicamentId(), d.getPosologie(), d.getDureeJours(), d.getQuantite());
        }
        return Jdbc.returningId("""
                UPDATE ordonnance_details SET medicament_id = ?, posologie = ?, duree_jours = ?, quantite = ?
                WHERE id = ? RETURNING id""",
                d.getMedicamentId(), d.getPosologie(), d.getDureeJours(), d.getQuantite(), d.getId());
    }

    public void deleteLigne(int id) {
        Jdbc.update("DELETE FROM ordonnance_details WHERE id = ?", id);
    }

    private static Ordonnances mapOrdonnance(ResultSet rs) throws SQLException {
        Ordonnances o = new Ordonnances();
        o.setId(rs.getInt("id"));
        o.setConsultationId(rs.getInt("consultation_id"));
        o.setDateEmission(Jdbc.getDateTime(rs, "date_emission"));
        return o;
    }

    private static OrdonnanceDetails mapLigne(ResultSet rs) throws SQLException {
        OrdonnanceDetails d = new OrdonnanceDetails();
        d.setId(rs.getInt("id"));
        d.setOrdonnanceId(rs.getInt("ordonnance_id"));
        d.setMedicamentId(rs.getInt("medicament_id"));
        d.setPosologie(rs.getString("posologie"));
        d.setDureeJours(Jdbc.getInteger(rs, "duree_jours"));
        d.setQuantite(Jdbc.getInteger(rs, "quantite"));
        Medicaments m = new Medicaments();
        m.setId(d.getMedicamentId());
        m.setNom(rs.getString("md_nom"));
        m.setForme(rs.getString("md_forme"));
        m.setDosage(rs.getString("md_dosage"));
        d.setMedicament(m);
        return d;
    }
}
