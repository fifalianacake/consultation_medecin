package com.consultation.medecin.repository;

import com.consultation.medecin.model.Medecins;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class MedecinRepository {
    private static final String SELECT = "SELECT id, nom, prenom, specialite, telephone FROM medecins";

    public List<Medecins> findAll() {
        return Jdbc.list(SELECT + " ORDER BY nom, prenom", MedecinRepository::map);
    }

    public Optional<Medecins> findById(int id) {
        return Jdbc.one(SELECT + " WHERE id = ?", MedecinRepository::map, id);
    }

    public int save(Medecins m) {
        if (m.getId() == null) {
            return Jdbc.returningId("INSERT INTO medecins (nom, prenom, specialite, telephone) "
                    + "VALUES (?, ?, ?, ?) RETURNING id", m.getNom(), m.getPrenom(), m.getSpecialite(), m.getTelephone());
        }
        return Jdbc.returningId("UPDATE medecins SET nom = ?, prenom = ?, specialite = ?, telephone = ? "
                + "WHERE id = ? RETURNING id", m.getNom(), m.getPrenom(), m.getSpecialite(), m.getTelephone(), m.getId());
    }

    public void delete(int id) {
        Jdbc.update("DELETE FROM medecins WHERE id = ?", id);
    }

    static Medecins map(ResultSet rs) throws SQLException {
        Medecins m = new Medecins();
        m.setId(rs.getInt("id"));
        m.setNom(rs.getString("nom"));
        m.setPrenom(rs.getString("prenom"));
        m.setSpecialite(rs.getString("specialite"));
        m.setTelephone(rs.getString("telephone"));
        return m;
    }
}
