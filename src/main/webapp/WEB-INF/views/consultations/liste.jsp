<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.consultation.medecin.model.*" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%@ page import="static com.consultation.medecin.util.Html.dateTime" %>
<%
    List<Consultations> consultations = (List<Consultations>) request.getAttribute("consultations");
    Patient patient = (Patient) request.getAttribute("patient");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title>Consultations</title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<% if (patient != null) { %>
    <h1>Consultations de <%= esc(patient.getNom()) %> <%= esc(patient.getPrenom()) %></h1>
    <p><a href="<%= ctx %>/patients/fiche?id=<%= patient.getId() %>">&larr; Fiche patient</a> ·
       <a href="<%= ctx %>/consultations">Toutes les consultations</a></p>
<% } else { %>
    <h1>Consultations</h1>
<% } %>
<p><a href="<%= ctx %>/consultations/saisie<%= patient == null ? "" : "?patientId=" + patient.getId() %>">+ Nouvelle consultation</a></p>

<% if (consultations == null || consultations.isEmpty()) { %>
    <p>Aucune consultation.</p>
<% } else { %>
<table>
    <tr>
        <th>Date</th><th>Patient</th><th>Médecin</th><th>Établissement</th><th>Motif</th><th>Diagnostic</th><th>Actions</th>
    </tr>
    <% for (Consultations c : consultations) { %>
    <tr>
        <td><%= dateTime(c.getDateConsultation()) %></td>
        <td><a href="<%= ctx %>/patients/fiche?id=<%= c.getPatientId() %>"><%= esc(c.getPatient().getNom()) %> <%= esc(c.getPatient().getPrenom()) %></a></td>
        <td>Dr <%= esc(c.getMedecin().getNom()) %> <%= esc(c.getMedecin().getPrenom()) %></td>
        <td><%= esc(c.getEtablissement().getNom()) %></td>
        <td><%= esc(c.getMotif()) %></td>
        <td><%= esc(c.getDiagnostic()) %></td>
        <td class="actions">
            <a href="<%= ctx %>/consultations/fiche?id=<%= c.getId() %>">Fiche</a>
            <a href="<%= ctx %>/consultations/saisie?id=<%= c.getId() %>">Modifier</a>
            <form class="inline" method="post" action="<%= ctx %>/consultations/supprimer"
                  onsubmit="return confirm('Supprimer cette consultation et son ordonnance ?');">
                <input type="hidden" name="id" value="<%= c.getId() %>">
                <button type="submit">Supprimer</button>
            </form>
        </td>
    </tr>
    <% } %>
</table>
<% } %>
</body>
</html>
