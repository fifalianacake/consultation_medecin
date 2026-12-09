package com.consultation.medecin.controller;

import com.consultation.medecin.config.AppConfig;
import com.consultation.medecin.model.Patient;
import com.consultation.medecin.service.PatientNotFoundException;
import com.consultation.medecin.service.PatientService;
import framework.annotation.Controller;
import framework.annotation.Url;
import framework.upload.UploadedFile;
import framework.util.ModAndView;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * HTML pages for patients: liste, saisie (create/edit form) and fiche (detail with QR code).
 * Views are in WEB-INF/views/patients.
 */
@Controller
public class PatientPageController {
    private final PatientService service = new PatientService();
    private final String cdnPatientRoot =
            AppConfig.get("app.cdn.patient-root", "APP_CDN_PATIENT_ROOT", "/usr/local/cdn/patient");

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
            mav.addValue("hasQrCode", Files.isRegularFile(qrPath(patient.getId())));
            return mav;
        } catch (IllegalArgumentException | PatientNotFoundException e) {
            return new ModAndView("redirect:/patients");
        }
    }

    /** The QR code image of patient {@code id}, written by PatientQrGenerator. */
    @Url(value = "/patients/qrcode", method = "GET")
    public Object qrcode(Integer id, HttpServletResponse response) throws IOException {
        Path file = id == null ? null : qrPath(id);
        if (file == null || !Files.isRegularFile(file)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "QR code introuvable";
        }
        return new UploadedFile(file.getFileName().toString(), "image/jpeg", Files.readAllBytes(file));
    }

    /** Empty form, or the form filled with patient {@code id} to edit it. */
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

    /** Creates the patient, or updates it when the form carries an {@code id}; then shows its fiche. */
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
        } catch (IllegalArgumentException | PatientNotFoundException e) {
            // unknown or missing id: nothing to delete
        }
        return new ModAndView("redirect:/patients");
    }

    /** Same location as PatientQrGenerator: {root}/{id}/qrcode/{id}-qrcode.jpg */
    private Path qrPath(Integer id) {
        return Paths.get(cdnPatientRoot, String.valueOf(id), "qrcode", id + "-qrcode.jpg");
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
