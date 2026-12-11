<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.consultation.medecin.model.*" %>
<%@ page import="static com.consultation.medecin.util.Html.*" %>
<%
    Consultations c = (Consultations) request.getAttribute("consultation");
    Parametres pa = (Parametres) request.getAttribute("parametres");
    List<Patient> patients = (List<Patient>) request.getAttribute("patients");
    List<Medecins> medecins = (List<Medecins>) request.getAttribute("medecins");
    List<Etablissements> etablissements = (List<Etablissements>) request.getAttribute("etablissements");
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    boolean edit = c.getId() != null;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title><%= edit ? "Modifier une consultation" : "Nouvelle consultation" %></title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1><%= edit ? "Modifier la consultation n°" + c.getId() : "Nouvelle consultation" %></h1>

<% if (error != null) { %>
    <p class="error"><%= esc(error) %></p>
<% } %>
<% if (medecins.isEmpty() || etablissements.isEmpty()) { %>
    <p class="error">Ajoutez d'abord
        <% if (medecins.isEmpty()) { %><a href="<%= ctx %>/medecins/saisie">un médecin</a><% } %>
        <% if (medecins.isEmpty() && etablissements.isEmpty()) { %> et <% } %>
        <% if (etablissements.isEmpty()) { %><a href="<%= ctx %>/etablissements/saisie">un établissement</a><% } %>.
    </p>
<% } %>

<form class="edit" method="post" action="<%= ctx %>/consultations/save">
    <% if (edit) { %>
        <input type="hidden" name="id" value="<%= c.getId() %>">
    <% } %>

    <label>Patient *
        <select name="patientId" required>
            <option value="">-- choisir --</option>
            <% for (Patient p : patients) { %>
                <option value="<%= p.getId() %>" <%= selected(p.getId(), c.getPatientId()) %>><%= esc(p.getNom()) %> <%= esc(p.getPrenom()) %> (n°<%= p.getId() %>)</option>
            <% } %>
        </select>
    </label>
    <label>Médecin *
        <select name="medecinId" required>
            <option value="">-- choisir --</option>
            <% for (Medecins m : medecins) { %>
                <option value="<%= m.getId() %>" <%= selected(m.getId(), c.getMedecinId()) %>>Dr <%= esc(m.getNom()) %> <%= esc(m.getPrenom()) %><%= m.getSpecialite() == null || m.getSpecialite().isBlank() ? "" : " - " + esc(m.getSpecialite()) %></option>
            <% } %>
        </select>
    </label>
    <label>Établissement *
        <select name="etablissementId" required>
            <option value="">-- choisir --</option>
            <% for (Etablissements e : etablissements) { %>
                <option value="<%= e.getId() %>" <%= selected(e.getId(), c.getEtablissementId()) %>><%= esc(e.getNom()) %></option>
            <% } %>
        </select>
    </label>
    <label>Date et heure
        <input type="datetime-local" name="dateConsultation" value="<%= inputDateTime(c.getDateConsultation()) %>">
    </label>
    <label>Motif
        <textarea name="motif" rows="2"><%= esc(c.getMotif()) %></textarea>
    </label>
    <label>Diagnostic
        <textarea name="diagnostic" rows="2"><%= esc(c.getDiagnostic()) %></textarea>
    </label>
    <label>Observations
        <textarea name="observations" rows="3"><%= esc(c.getObservations()) %></textarea>
    </label>

    <fieldset>
        <legend>Paramètres</legend>
        <div class="row">
            <label>Température (°C)
                <input type="number" name="temperature" step="0.1" min="30" max="45" value="<%= esc(pa.getTemperature()) %>">
            </label>
            <label>Pouls (/min)
                <input type="number" name="pouls" min="1" value="<%= esc(pa.getPouls()) %>">
            </label>
        </div>
        <div class="row">
            <label>Tension systolique
                <input type="number" name="tensionSystolique" min="1" value="<%= esc(pa.getTensionSystolique()) %>">
            </label>
            <label>Tension diastolique
                <input type="number" name="tensionDiastolique" min="1" value="<%= esc(pa.getTensionDiastolique()) %>">
            </label>
        </div>
        <label>Poids (kg)
            <input type="number" name="poids" step="0.01" min="0.01" value="<%= esc(pa.getPoids()) %>">
        </label>
    </fieldset>

    <button type="submit">Enregistrer</button>
    <a href="<%= ctx %><%= edit ? "/consultations/fiche?id=" + c.getId()
            : c.getPatientId() != null ? "/patients/fiche?id=" + c.getPatientId() : "/consultations" %>">Annuler</a>
</form>
</body>
</html>
