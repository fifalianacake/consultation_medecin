package com.consultation.medecin.controller;

import com.consultation.medecin.config.AppConfig;
import com.consultation.medecin.model.Patient;
import com.consultation.medecin.service.ConsultationService;
import com.consultation.medecin.service.PatientNotFoundException;
import com.consultation.medecin.service.PatientService;
import framework.annotation.Controller;
import framework.annotation.Url;
import framework.util.ModAndView;

@Controller
public class PatientPageController {
    private final PatientService service = new PatientService();
    private final ConsultationService consultations = new ConsultationService();
    private final String cdnPatientUrl = AppConfig.get("app.cdn.patient-url", "http://cdn.localhost:8080/patient");

    @Url(value = "/", method = "GET")
    public ModAndView home() {
        return new ModAndView("redirect:/patients");
    }

    @Url(value = "/patients", method = "GET")
    public ModAndView liste() {
        ModAndView mav = new ModAndView("patients/liste");
        mav.addValue("patients", service.getAll());
        return mav;
    }

    @Url(value = "/patients/fiche", method = "GET")
    public ModAndView fiche(Integer id) {
        try {
            Patient patient = service.getById(id);
            ModAndView mav = new ModAndView("patients/fiche");
            mav.addValue("patient", patient);
            mav.addValue("qrCodeUrl", qrCodeUrl(patient.getId()));
            mav.addValue("consultations", consultations.getHistorique(patient.getId()));
            return mav;
        } catch (IllegalArgumentException | PatientNotFoundException e) {
            return new ModAndView("redirect:/patients");
        }
    }

    @Url(value = "/patients/saisie", method = "GET")
    public ModAndView saisie(Integer id) {
        if (id == null) {
            return form(new Patient(), null);
        }
        try {
            return form(service.getById(id), null);
        } catch (PatientNotFoundException e) {
            return new ModAndView("redirect:/patients");
        }
    }

    @Url(value = "/patients/save", method = "POST")
    public ModAndView save(Integer id, Patient patient) {
        try {
            Patient saved = id == null ? service.create(patient) : service.update(id, patient);
            return new ModAndView("redirect:/patients/fiche?id=" + saved.getId());
        } catch (IllegalArgumentException | PatientNotFoundException e) {
            return form(patient == null ? new Patient() : patient, e.getMessage());
        }
    }

    @Url(value = "/patients/supprimer", method = "POST")
    public ModAndView supprimer(Integer id) {
        try {
            service.delete(id);
            return Pages.redirect("/patients");
        } catch (IllegalArgumentException | PatientNotFoundException e) {
            return Pages.redirectWithError("/patients", e.getMessage());
        }
        
    

    
    
        String qrCodeUrl(Integer id) {
    return cdnPatientUrl + "/" + id + "/qrcode/" + id + "-qrcode.jpg";
    }

    private static ModAndView form(Patient patient, String error) {
        ModAndView mav = new ModAndView("patients/saisie");
        mav.addValue("patient", patient);
        if (error != null) {
            mav.addValue("error", error);
        }
        return mav;
    }
}
