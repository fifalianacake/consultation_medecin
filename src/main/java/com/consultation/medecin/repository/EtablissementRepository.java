package com.consultation.medecin.repository;

import com.consultation.medecin.model.Etablissements;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class EtablissementRepository {
    private static final String SELECT = "SELECT id, nom, adresse, telephone FROM etablissements";

    public List<Etablissements> findAll() {
        return Jdbc.list(SELECT + " ORDER BY nom", EtablissementRepository::map);
    }

    public Optional<Etablissements> findById(int id) {
        return Jdbc.one(SELECT + " WHERE id = ?", EtablissementRepository::map, id);
    }

    public int save(Etablissements e) {
        if (e.getId() == null) {
            return Jdbc.returningId("INSERT INTO etablissements (nom, adresse, telephone) VALUES (?, ?, ?) RETURNING id",
                    e.getNom(), e.getAdresse(), e.getTelephone());
        }
        return Jdbc.returningId("UPDATE etablissements SET nom = ?, adresse = ?, telephone = ? WHERE id = ? RETURNING id",
                e.getNom(), e.getAdresse(), e.getTelephone(), e.getId());
    }

    public void delete(int id) {
        Jdbc.update("DELETE FROM etablissements WHERE id = ?", id);
    }

    static Etablissements map(ResultSet rs) throws SQLException {
        Etablissements e = new Etablissements();
        e.setId(rs.getInt("id"));
        e.setNom(rs.getString("nom"));
        e.setAdresse(rs.getString("adresse"));
        e.setTelephone(rs.getString("telephone"));
        return e;
    }
}
