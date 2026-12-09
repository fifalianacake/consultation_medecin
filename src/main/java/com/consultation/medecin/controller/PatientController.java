package com.consultation.medecin.controller;

import com.consultation.medecin.model.Patient;
import com.consultation.medecin.service.PatientNotFoundException;
import com.consultation.medecin.service.PatientService;
import framework.annotation.Controller;
import framework.annotation.Url;
import framework.annotation.WebAPI;

import javax.servlet.http.HttpServletResponse;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Patient REST API. The framework matches exact URLs and only handles GET and POST,
 * so the id is passed as the {@code id} query/form parameter.
 */
@Controller
public class PatientController {
    private final PatientService service = new PatientService();

    @Url(value = "/api/patients", method = "GET")
    @WebAPI
    public Object getAll() {
        return service.getAll();
    }

    @Url(value = "/api/patients/detail", method = "GET")
    @WebAPI
    public Object getById(Integer id, HttpServletResponse response) {
        return handle(response, HttpServletResponse.SC_OK, () -> service.getById(id));
    }

    /** Body: JSON ({@code Content-Type: application/json}) or form fields. */
    @Url(value = "/api/patients/create", method = "POST")
    @WebAPI
    public Object create(Patient patient, HttpServletResponse response) {
        return handle(response, HttpServletResponse.SC_CREATED, () -> service.create(patient));
    }

    @Url(value = "/api/patients/update", method = "POST")
    @WebAPI
    public Object update(Integer id, Patient patient, HttpServletResponse response) {
        return handle(response, HttpServletResponse.SC_OK, () -> service.update(id, patient));
    }

    @Url(value = "/api/patients/delete", method = "POST")
    @WebAPI
    public Object delete(Integer id, HttpServletResponse response) {
        return handle(response, HttpServletResponse.SC_OK, () -> {
            service.delete(id);
            return Map.of("deleted", id);
        });
    }

    private static Object handle(HttpServletResponse response, int successStatus, Supplier<Object> action) {
        try {
            Object result = action.get();
            response.setStatus(successStatus);
            return result;
        } catch (PatientNotFoundException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return Map.of("error", e.getMessage());
        } catch (IllegalArgumentException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            return Map.of("error", e.getMessage());
        }
    }
}
