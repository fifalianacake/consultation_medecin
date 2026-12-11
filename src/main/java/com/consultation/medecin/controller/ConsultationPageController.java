package com.consultation.medecin.controller;

import com.consultation.medecin.model.Consultations;
import com.consultation.medecin.model.OrdonnanceDetails;
import com.consultation.medecin.model.Parametres;
import com.consultation.medecin.service.ConsultationService;
import com.consultation.medecin.service.PatientNotFoundException;
import com.consultation.medecin.service.PatientService;
import com.consultation.medecin.service.ReferentielService;
import framework.annotation.Controller;
import framework.annotation.Url;
import framework.util.ModAndView;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

import static com.consultation.medecin.controller.Pages.redirect;
import static com.consultation.medecin.controller.Pages.redirectWithError;
import static com.consultation.medecin.controller.Pages.view;


@Controller
public class ConsultationPageController {
    private final ConsultationService service = new ConsultationService();
    private final PatientService patients = new PatientService();
    private final ReferentielService referentiel = new ReferentielService();

    @Url(value = "/consultations", method = "GET")
    public ModAndView liste(Integer patientId) {
        try {
            return view("consultations/liste",
                    "consultations", service.getAll(patientId),
                    "patient", patientId == null ? null : patients.getById(patientId));
        } catch (PatientNotFoundException e) {
            return redirectWithError("/consultations", e.getMessage());
        }
    }

    @Url(value = "/consultations/fiche", method = "GET")
    public ModAndView fiche(Integer id) {
        try {
            return view("consultations/fiche",
                    "consultation", service.get(id),
                    "medicaments", referentiel.getMedicaments());
        } catch (IllegalArgumentException e) {
            return redirectWithError("/consultations", e.getMessage());
        }
    }

    @Url(value = "/consultations/saisie", method = "GET")
    public ModAndView saisie(Integer id, Integer patientId) {
        Consultations consultation;
        if (id != null) {
            try {
                consultation = service.get(id);
            } catch (IllegalArgumentException e) {
                return redirectWithError("/consultations", e.getMessage());
            }
        } else {
            consultation = new Consultations();
            consultation.setPatientId(patientId);
            consultation.setDateConsultation(LocalDateTime.now().truncatedTo(ChronoUnit.MINUTES));
        }
        return form(consultation, consultation.getParametres(), null);
    }

    @Url(value = "/consultations/save", method = "POST")
    public ModAndView save(Consultations consultation, Parametres parametres) {
        try {
            int id = service.save(consultation, parametres);
            return redirect("/consultations/fiche?id=" + id);
        } catch (IllegalArgumentException e) {
            return form(consultation == null ? new Consultations() : consultation, parametres, e.getMessage());
        }
    }

    @Url(value = "/consultations/supprimer", method = "POST")
    public ModAndView supprimer(Integer id, Integer patientId) {
        String back = patientId == null ? "/consultations" : "/patients/fiche?id=" + patientId;
        try {
            service.delete(id);
            return redirect(back);
        } catch (IllegalArgumentException e) {
            return redirectWithError(back, e.getMessage());
        }
    }

    @Url(value = "/consultations/ordonnance/ligne/save", method = "POST")
    public ModAndView ligneSave(Integer consultationId, OrdonnanceDetails ligne) {
        String fiche = "/consultations/fiche?id=" + consultationId;
        try {
            service.saveLigne(consultationId, ligne);
            return redirect(fiche);
        } catch (IllegalArgumentException e) {
            if (ligne != null && ligne.getId() != null) {
                return ligneForm(consultationId, ligne, e.getMessage());
            }
            return redirectWithError(fiche, e.getMessage());
        }
    }

    @Url(value = "/consultations/ordonnance/ligne", method = "GET")
    public ModAndView ligne(Integer id) {
        try {
            return ligneForm(service.consultationOfLigne(id), service.getLigne(id), null);
        } catch (IllegalArgumentException e) {
            return redirectWithError("/consultations", e.getMessage());
        }
    }

    @Url(value = "/consultations/ordonnance/ligne/supprimer", method = "POST")
    public ModAndView ligneSupprimer(Integer id, Integer consultationId) {
        String fiche = "/consultations/fiche?id=" + consultationId;
        try {
            service.deleteLigne(id);
            return redirect(fiche);
        } catch (IllegalArgumentException e) {
            return redirectWithError(fiche, e.getMessage());
        }
    }

    @Url(value = "/consultations/ordonnance/supprimer", method = "POST")
    public ModAndView ordonnanceSupprimer(Integer consultationId) {
        String fiche = "/consultations/fiche?id=" + consultationId;
        try {
            service.deleteOrdonnance(consultationId);
            return redirect(fiche);
        } catch (IllegalArgumentException e) {
            return redirectWithError(fiche, e.getMessage());
        }
    }

    private ModAndView form(Consultations consultation, Parametres parametres, String error) {
        return view("consultations/saisie",
                "consultation", consultation,
                "parametres", parametres == null ? new Parametres() : parametres,
                "patients", patients.getAll(),
                "medecins", referentiel.getMedecins(),
                "etablissements", referentiel.getEtablissements(),
                "error", error);
    }

    private ModAndView ligneForm(Integer consultationId, OrdonnanceDetails ligne, String error) {
        return view("consultations/ligne",
                "consultationId", consultationId,
                "ligne", ligne,
                "medicaments", referentiel.getMedicaments(),
                "error", error);
    }
}
