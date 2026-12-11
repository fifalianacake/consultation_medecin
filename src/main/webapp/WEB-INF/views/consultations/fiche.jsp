<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.consultation.medecin.model.*" %>
<%@ page import="static com.consultation.medecin.util.Html.*" %>
<%
    Consultations c = (Consultations) request.getAttribute("consultation");
    List<Medicaments> medicaments = (List<Medicaments>) request.getAttribute("medicaments");
    Parametres pa = c.getParametres();
    Ordonnances o = c.getOrdonnance();
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title>Consultation n°<%= c.getId() %></title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<p><a href="<%= ctx %>/patients/fiche?id=<%= c.getPatientId() %>">&larr; Fiche de <%= esc(c.getPatient().getNom()) %> <%= esc(c.getPatient().getPrenom()) %></a></p>
<h1>Consultation n°<%= c.getId() %> du <%= dateTime(c.getDateConsultation()) %></h1>

<table class="kv">
    <tr><th>Patient</th><td><a href="<%= ctx %>/patients/fiche?id=<%= c.getPatientId() %>"><%= esc(c.getPatient().getNom()) %> <%= esc(c.getPatient().getPrenom()) %></a></td></tr>
    <tr><th>Médecin</th><td>Dr <%= esc(c.getMedecin().getNom()) %> <%= esc(c.getMedecin().getPrenom()) %> <span class="muted"><%= esc(c.getMedecin().getSpecialite()) %></span></td></tr>
    <tr><th>Établissement</th><td><%= esc(c.getEtablissement().getNom()) %></td></tr>
    <tr><th>Motif</th><td><%= esc(c.getMotif()) %></td></tr>
    <tr><th>Diagnostic</th><td><%= esc(c.getDiagnostic()) %></td></tr>
    <tr><th>Observations</th><td><%= esc(c.getObservations()) %></td></tr>
</table>

<h2>Paramètres</h2>
<% if (pa == null) { %>
    <p class="muted">Aucun paramètre saisi (<a href="<%= ctx %>/consultations/saisie?id=<%= c.getId() %>">ajouter</a>).</p>
<% } else { %>
<table class="kv">
    <tr><th>Température</th><td><%= pa.getTemperature() == null ? "" : esc(pa.getTemperature()) + " °C" %></td></tr>
    <tr><th>Tension artérielle</th><td><%= esc(pa.getTension()) %></td></tr>
    <tr><th>Poids</th><td><%= pa.getPoids() == null ? "" : esc(pa.getPoids()) + " kg" %></td></tr>
    <tr><th>Pouls</th><td><%= pa.getPouls() == null ? "" : pa.getPouls() + " /min" %></td></tr>
</table>
<% } %>

<div class="actions" style="margin-top:1rem">
    <a href="<%= ctx %>/consultations/saisie?id=<%= c.getId() %>">Modifier la consultation</a>
    <form class="inline" method="post" action="<%= ctx %>/consultations/supprimer"
          onsubmit="return confirm('Supprimer cette consultation et son ordonnance ?');">
        <input type="hidden" name="id" value="<%= c.getId() %>">
        <input type="hidden" name="patientId" value="<%= c.getPatientId() %>">
        <button type="submit">Supprimer la consultation</button>
    </form>
</div>

<h2>Ordonnance<%= o == null ? "" : " du " + dateTime(o.getDateEmission()) %></h2>
<% if (o == null || o.getLignes().isEmpty()) { %>
    <p class="muted">Pas encore de médicament prescrit.</p>
<% } else { %>
<table>
    <tr><th>Médicament</th><th>Forme</th><th>Dosage</th><th>Posologie</th><th>Durée (jours)</th><th>Quantité</th><th>Actions</th></tr>
    <% for (OrdonnanceDetails l : o.getLignes()) { %>
    <tr>
        <td><%= esc(l.getMedicament().getNom()) %></td>
        <td><%= esc(l.getMedicament().getForme()) %></td>
        <td><%= esc(l.getMedicament().getDosage()) %></td>
        <td><%= esc(l.getPosologie()) %></td>
        <td><%= esc(l.getDureeJours()) %></td>
        <td><%= esc(l.getQuantite()) %></td>
        <td class="actions">
            <a href="<%= ctx %>/consultations/ordonnance/ligne?id=<%= l.getId() %>">Modifier</a>
            <form class="inline" method="post" action="<%= ctx %>/consultations/ordonnance/ligne/supprimer"
                  onsubmit="return confirm('Retirer ce médicament ?');">
                <input type="hidden" name="id" value="<%= l.getId() %>">
                <input type="hidden" name="consultationId" value="<%= c.getId() %>">
                <button type="submit">Retirer</button>
            </form>
        </td>
    </tr>
    <% } %>
</table>
<% } %>

<h3 style="margin-top:1.2rem">Ajouter un médicament</h3>
<% if (medicaments.isEmpty()) { %>
    <p class="muted">Aucun médicament enregistré : <a href="<%= ctx %>/medicaments/saisie">ajouter un médicament</a>.</p>
<% } else { %>
<form class="edit" method="post" action="<%= ctx %>/consultations/ordonnance/ligne/save">
    <input type="hidden" name="consultationId" value="<%= c.getId() %>">
    <label>Médicament *
        <select name="medicamentId" required>
            <option value="">-- choisir --</option>
            <% for (Medicaments m : medicaments) { %>
                <option value="<%= m.getId() %>"><%= esc(m.getNom()) %> <%= esc(m.getForme()) %> <%= esc(m.getDosage()) %></option>
            <% } %>
        </select>
    </label>
    <label>Posologie *
        <input type="text" name="posologie" placeholder="ex. 1 comprimé matin et soir" required>
    </label>
    <div class="row">
        <label>Durée (jours)
            <input type="number" name="dureeJours" min="1">
        </label>
        <label>Quantité
            <input type="number" name="quantite" min="1">
        </label>
    </div>
    <button type="submit">Ajouter à l'ordonnance</button>
</form>
<% } %>

<% if (o != null) { %>
    <form method="post" action="<%= ctx %>/consultations/ordonnance/supprimer" style="margin-top:1rem"
          onsubmit="return confirm('Supprimer toute l\'ordonnance ?');">
        <input type="hidden" name="consultationId" value="<%= c.getId() %>">
        <button type="submit">Supprimer toute l'ordonnance</button>
    </form>
<% } %>
</body>
</html>
