package com.consultation.medecin.repository;

import com.consultation.medecin.config.Database;
import com.consultation.medecin.model.Patient;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Plain JDBC access to the {@code patients} table. */
public class PatientRepository {

    private static final String COLUMNS =
            "id, nom, prenom, date_naissance, sexe, telephone, adresse, date_creation";

    public List<Patient> findAll() {
        String sql = "SELECT " + COLUMNS + " FROM patients ORDER BY id";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Patient> patients = new ArrayList<>();
            while (rs.next()) {
                patients.add(map(rs));
            }
            return patients;
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to read patients", e);
        }
    }

    public Optional<Patient> findById(Integer id) {
        String sql = "SELECT " + COLUMNS + " FROM patients WHERE id = ?";
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(map(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to read patient " + id, e);
        }
    }

    public Patient insert(Patient patient) {
        String sql = "INSERT INTO patients (nom, prenom, date_naissance, sexe, telephone, adresse) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING " + COLUMNS;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindFields(ps, patient);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return map(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to create patient", e);
        }
    }

    public Patient update(Patient patient) {
        String sql = "UPDATE patients SET nom = ?, prenom = ?, date_naissance = ?, sexe = ?, "
                + "telephone = ?, adresse = ? WHERE id = ? RETURNING " + COLUMNS;
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            bindFields(ps, patient);
            ps.setInt(7, patient.getId());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return map(rs);
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to update patient " + patient.getId(), e);
        }
    }

    public void delete(Integer id) {
        try (Connection c = Database.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM patients WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Unable to delete patient " + id, e);
        }
    }

    private static void bindFields(PreparedStatement ps, Patient p) throws SQLException {
        ps.setString(1, p.getNom());
        ps.setString(2, p.getPrenom());
        if (p.getDateNaissance() != null) {
            ps.setDate(3, Date.valueOf(p.getDateNaissance()));
        } else {
            ps.setNull(3, Types.DATE);
        }
        ps.setString(4, p.getSexe());
        ps.setString(5, p.getTelephone());
        ps.setString(6, p.getAdresse());
    }

    private static Patient map(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setNom(rs.getString("nom"));
        p.setPrenom(rs.getString("prenom"));
        Date naissance = rs.getDate("date_naissance");
        p.setDateNaissance(naissance != null ? naissance.toLocalDate() : null);
        p.setSexe(rs.getString("sexe"));
        p.setTelephone(rs.getString("telephone"));
        p.setAdresse(rs.getString("adresse"));
        Timestamp creation = rs.getTimestamp("date_creation");
        p.setDateCreation(creation != null ? creation.toLocalDateTime() : null);
        return p;
    }
}
