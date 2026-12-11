package com.consultation.medecin.controller;

import com.consultation.medecin.model.Etablissements;
import com.consultation.medecin.model.Medecins;
import com.consultation.medecin.model.Medicaments;
import com.consultation.medecin.service.ReferentielService;
import framework.annotation.Controller;
import framework.annotation.Url;
import framework.util.ModAndView;

import static com.consultation.medecin.controller.Pages.redirect;
import static com.consultation.medecin.controller.Pages.redirectWithError;
import static com.consultation.medecin.controller.Pages.view;

@Controller
public class ReferentielPageController {
    private final ReferentielService service = new ReferentielService();


    @Url(value = "/medecins", method = "GET")
    public ModAndView medecins() {
        return view("medecins/liste", "medecins", service.getMedecins());
    }

    @Url(value = "/medecins/saisie", method = "GET")
    public ModAndView medecinSaisie(Integer id) {
        try {
            return view("medecins/saisie", "medecin", id == null ? new Medecins() : service.getMedecin(id));
        } catch (IllegalArgumentException e) {
            return redirectWithError("/medecins", e.getMessage());
        }
    }

    @Url(value = "/medecins/save", method = "POST")
    public ModAndView medecinSave(Medecins medecin) {
        try {
            service.saveMedecin(medecin);
            return redirect("/medecins");
        } catch (IllegalArgumentException e) {
            return view("medecins/saisie", "medecin", medecin == null ? new Medecins() : medecin, "error", e.getMessage());
        }
    }

    @Url(value = "/medecins/supprimer", method = "POST")
    public ModAndView medecinSupprimer(Integer id) {
        try {
            service.deleteMedecin(id);
            return redirect("/medecins");
        } catch (IllegalArgumentException e) {
            return redirectWithError("/medecins", e.getMessage());
        }
    }


    @Url(value = "/etablissements", method = "GET")
    public ModAndView etablissements() {
        return view("etablissements/liste", "etablissements", service.getEtablissements());
    }

    @Url(value = "/etablissements/saisie", method = "GET")
    public ModAndView etablissementSaisie(Integer id) {
        try {
            return view("etablissements/saisie", "etablissement",
                    id == null ? new Etablissements() : service.getEtablissement(id));
        } catch (IllegalArgumentException e) {
            return redirectWithError("/etablissements", e.getMessage());
        }
    }

    @Url(value = "/etablissements/save", method = "POST")
    public ModAndView etablissementSave(Etablissements etablissement) {
        try {
            service.saveEtablissement(etablissement);
            return redirect("/etablissements");
        } catch (IllegalArgumentException e) {
            return view("etablissements/saisie", "etablissement",
                    etablissement == null ? new Etablissements() : etablissement, "error", e.getMessage());
        }
    }

    @Url(value = "/etablissements/supprimer", method = "POST")
    public ModAndView etablissementSupprimer(Integer id) {
        try {
            service.deleteEtablissement(id);
            return redirect("/etablissements");
        } catch (IllegalArgumentException e) {
            return redirectWithError("/etablissements", e.getMessage());
        }
    }


    @Url(value = "/medicaments", method = "GET")
    public ModAndView medicaments() {
        return view("medicaments/liste", "medicaments", service.getMedicaments());
    }

    @Url(value = "/medicaments/saisie", method = "GET")
    public ModAndView medicamentSaisie(Integer id) {
        try {
            return view("medicaments/saisie", "medicament", id == null ? new Medicaments() : service.getMedicament(id));
        } catch (IllegalArgumentException e) {
            return redirectWithError("/medicaments", e.getMessage());
        }
    }

    @Url(value = "/medicaments/save", method = "POST")
    public ModAndView medicamentSave(Medicaments medicament) {
        try {
            service.saveMedicament(medicament);
            return redirect("/medicaments");
        } catch (IllegalArgumentException e) {
            return view("medicaments/saisie", "medicament",
                    medicament == null ? new Medicaments() : medicament, "error", e.getMessage());
        }
    }

    @Url(value = "/medicaments/supprimer", method = "POST")
    public ModAndView medicamentSupprimer(Integer id) {
        try {
            service.deleteMedicament(id);
            return redirect("/medicaments");
        } catch (IllegalArgumentException e) {
            return redirectWithError("/medicaments", e.getMessage());
        }
    }
}
