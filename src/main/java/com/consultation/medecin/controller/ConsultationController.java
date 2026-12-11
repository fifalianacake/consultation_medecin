package com.consultation.medecin.controller;

import com.consultation.medecin.service.ConsultationService;
import com.consultation.medecin.service.PatientNotFoundException;
import framework.annotation.Controller;
import framework.annotation.Url;
import framework.annotation.WebAPI;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.function.Supplier;

@Controller
public class ConsultationController {
    private final ConsultationService service = new ConsultationService();

    @Url(value = "/api/patients/fiche", method = "GET")
    @WebAPI
    public Object fichePatient(Integer id, HttpServletResponse response) {
        return handle(response, () -> service.getFichePatient(id));
    }

    @Url(value = "/api/consultations", method = "GET")
    @WebAPI
    public Object consultations(Integer patientId, HttpServletResponse response) {
        return handle(response, () -> service.getAll(patientId));
    }

    @Url(value = "/api/consultations/detail", method = "GET")
    @WebAPI
    public Object consultation(Integer id, HttpServletResponse response) {
        return handle(response, () -> service.get(id));
    }

    private static Object handle(HttpServletResponse response, Supplier<Object> action) {
        try {
            return action.get();
        } catch (PatientNotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return Map.of("error", e.getMessage());
        } catch (IllegalArgumentException e) {
            response.setStatus(e.getMessage() != null && e.getMessage().contains("introuvable")
                    ? HttpServletResponse.SC_NOT_FOUND : HttpServletResponse.SC_BAD_REQUEST);
            return Map.of("error", e.getMessage());
        }
    }
}
