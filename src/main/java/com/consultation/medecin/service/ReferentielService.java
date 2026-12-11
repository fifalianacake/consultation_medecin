package com.consultation.medecin.service;

import com.consultation.medecin.model.Etablissements;
import com.consultation.medecin.model.Medecins;
import com.consultation.medecin.model.Medicaments;
import com.consultation.medecin.repository.EtablissementRepository;
import com.consultation.medecin.repository.MedecinRepository;
import com.consultation.medecin.repository.MedicamentRepository;

import java.util.List;

public class ReferentielService {
    private final MedecinRepository medecins = new MedecinRepository();
    private final EtablissementRepository etablissements = new EtablissementRepository();
    private final MedicamentRepository medicaments = new MedicamentRepository();

    public List<Medecins> getMedecins() { return medecins.findAll(); }

    public Medecins getMedecin(Integer id) {
        return medecins.findById(required(id)).orElseThrow(() -> notFound("Medecin", id));
    }

    public int saveMedecin(Medecins m) {
        requireNom(m == null ? null : m.getNom());
        return medecins.save(m);
    }

    public void deleteMedecin(Integer id) { medecins.delete(required(id)); }

    public List<Etablissements> getEtablissements() { return etablissements.findAll(); }

    public Etablissements getEtablissement(Integer id) {
        return etablissements.findById(required(id)).orElseThrow(() -> notFound("Etablissement", id));
    }

    public int saveEtablissement(Etablissements e) {
        requireNom(e == null ? null : e.getNom());
        return etablissements.save(e);
    }

    public void deleteEtablissement(Integer id) { etablissements.delete(required(id)); }

    public List<Medicaments> getMedicaments() { return medicaments.findAll(); }

    public Medicaments getMedicament(Integer id) {
        return medicaments.findById(required(id)).orElseThrow(() -> notFound("Medicament", id));
    }

    public int saveMedicament(Medicaments m) {
        requireNom(m == null ? null : m.getNom());
        return medicaments.save(m);
    }

    public void deleteMedicament(Integer id) { medicaments.delete(required(id)); }

    static int required(Integer id) {
        if (id == null) {
            throw new IllegalArgumentException("Le parametre 'id' est obligatoire");
        }
        return id;
    }

    private static void requireNom(String nom) {
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le champ 'nom' est obligatoire");
        }
    }

    static IllegalArgumentException notFound(String what, Integer id) {
        return new IllegalArgumentException(what + " introuvable : " + id);
    }
}
