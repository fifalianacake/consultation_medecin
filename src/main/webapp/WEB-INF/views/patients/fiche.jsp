<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.consultation.medecin.model.*" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%@ page import="static com.consultation.medecin.util.Html.dateTime" %>
<%
    Patient p = (Patient) request.getAttribute("patient");
    String qrCodeUrl = (String) request.getAttribute("qrCodeUrl");
    List<Consultations> consultations = (List<Consultations>) request.getAttribute("consultations");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title>Fiche patient - <%= esc(p.getNom()) %> <%= esc(p.getPrenom()) %></title>
    <style>
        .fiche { display: flex; gap: 2rem; align-items: flex-start; flex-wrap: wrap; }
        .qr { text-align: center; }
        .qr img { width: 200px; height: 200px; border: 1px solid #ccc; }
        .qr .muted { max-width: 200px; }
    </style>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1>Fiche patient n°<%= p.getId() %> : <%= esc(p.getNom()) %> <%= esc(p.getPrenom()) %></h1>

<div class="fiche">
    <table class="kv">
        <tr><th>Nom</th><td><%= esc(p.getNom()) %></td></tr>
        <tr><th>Prénom</th><td><%= esc(p.getPrenom()) %></td></tr>
        <tr><th>Date de naissance</th><td><%= esc(p.getDateNaissance()) %></td></tr>
        <tr><th>Sexe</th><td><%= esc(p.getSexe()) %></td></tr>
        <tr><th>Téléphone</th><td><%= esc(p.getTelephone()) %></td></tr>
        <tr><th>Adresse</th><td><%= esc(p.getAdresse()) %></td></tr>
        <tr><th>Créé le</th><td><%= dateTime(p.getDateCreation()) %></td></tr>
    </table>

    <div class="qr">
        <%-- served by the cdn.localhost virtual host; the message shows if the image is missing --%>
        <div id="qr-ok">
            <img src="<%= esc(qrCodeUrl) %>" alt="QR code du patient <%= p.getId() %>"
                 onerror="document.getElementById('qr-ok').hidden = true; document.getElementById('qr-missing').hidden = false;">
            <div><a href="<%= esc(qrCodeUrl) %>" target="_blank">Ouvrir l'image</a></div>
        </div>
        <p id="qr-missing" class="muted" hidden>QR code pas encore généré.<br>Lancez <code>./qr-worker.sh</code> ou <code>./generate-qr.sh</code> puis rechargez la page.</p>
    </div>
</div>

<div class="actions">
    <a href="<%= ctx %>/patients/saisie?id=<%= p.getId() %>">Modifier</a>
    <form class="inline" method="post" action="<%= ctx %>/patients/supprimer"
          onsubmit="return confirm('Supprimer ce patient ?');">
        <input type="hidden" name="id" value="<%= p.getId() %>">
        <button type="submit">Supprimer</button>
    </form>
</div>

<h2>Historique des consultations (<%= consultations == null ? 0 : consultations.size() %>)</h2>
<p><a href="<%= ctx %>/consultations/saisie?patientId=<%= p.getId() %>">+ Nouvelle consultation</a></p>

<% if (consultations == null || consultations.isEmpty()) { %>
    <p class="muted">Aucune consultation.</p>
<% } else { for (Consultations c : consultations) {
       Parametres pa = c.getParametres();
       Ordonnances o = c.getOrdonnance(); %>
    <div class="card">
        <h3>
            <a href="<%= ctx %>/consultations/fiche?id=<%= c.getId() %>"><%= dateTime(c.getDateConsultation()) %></a>
            · Dr <%= esc(c.getMedecin().getNom()) %> <%= esc(c.getMedecin().getPrenom()) %>
            · <%= esc(c.getEtablissement().getNom()) %>
        </h3>
        <div><strong>Motif :</strong> <%= esc(c.getMotif()) %></div>
        <div><strong>Diagnostic :</strong> <%= esc(c.getDiagnostic()) %></div>
        <% if (pa != null) { %>
            <div class="muted">
                Temp. <%= esc(pa.getTemperature()) %> °C · Tension <%= esc(pa.getTension()) %>
                · Poids <%= esc(pa.getPoids()) %> kg · Pouls <%= esc(pa.getPouls()) %>/min
            </div>
        <% } %>
        <% if (o != null && !o.getLignes().isEmpty()) { %>
            <div style="margin-top:.4rem"><strong>Ordonnance du <%= dateTime(o.getDateEmission()) %> :</strong></div>
            <ul>
            <% for (OrdonnanceDetails l : o.getLignes()) { %>
                <li><%= esc(l.getMedicament().getNom()) %> <%= esc(l.getMedicament().getDosage()) %>
                    : <%= esc(l.getPosologie()) %>
                    <%= l.getDureeJours() == null ? "" : " pendant " + l.getDureeJours() + " jour(s)" %>
                    <%= l.getQuantite() == null ? "" : " (qté " + l.getQuantite() + ")" %></li>
            <% } %>
            </ul>
        <% } else { %>
            <div class="muted">Pas d'ordonnance.</div>
        <% } %>
    </div>
<% } } %>
</body>
</html>
