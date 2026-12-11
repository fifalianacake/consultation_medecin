package com.consultation.medecin.repository;

import com.consultation.medecin.model.Medicaments;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MedicamentRepository {
    private static final String SELECT = "SELECT id, nom, forme, dosage FROM medicaments";

    public List<Medicaments> findAll() {
        return Jdbc.list(SELECT + " ORDER BY nom", MedicamentRepository::map);
    }

    public Optional<Medicaments> findById(int id) {
        return Jdbc.one(SELECT + " WHERE id = ?", MedicamentRepository::map, id);
    }

    public int save(Medicaments m) {
        if (m.getId() == null) {
            return Jdbc.returningId("INSERT INTO medicaments (nom, forme, dosage) VALUES (?, ?, ?) RETURNING id",
                    m.getNom(), m.getForme(), m.getDosage());
        }
        return Jdbc.returningId("UPDATE medicaments SET nom = ?, forme = ?, dosage = ? WHERE id = ? RETURNING id",
                m.getNom(), m.getForme(), m.getDosage(), m.getId());
    }

    public void delete(int id) {
        Jdbc.update("DELETE FROM medicaments WHERE id = ?", id);
    }

    static Medicaments map(ResultSet rs) throws SQLException {
        Medicaments m = new Medicaments();
        m.setId(rs.getInt("id"));
        m.setNom(rs.getString("nom"));
        m.setForme(rs.getString("forme"));
        m.setDosage(rs.getString("dosage"));
        return m;
    }
}
