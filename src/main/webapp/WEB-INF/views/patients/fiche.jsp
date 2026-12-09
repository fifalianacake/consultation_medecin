<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.consultation.medecin.model.Patient" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    Patient p = (Patient) request.getAttribute("patient");
    String qrCodeUrl = (String) request.getAttribute("qrCodeUrl");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Fiche patient - <%= esc(p.getNom()) %> <%= esc(p.getPrenom()) %></title>
    <style>
        body { font-family: sans-serif; margin: 2rem; }
        .fiche { display: flex; gap: 2rem; align-items: flex-start; flex-wrap: wrap; }
        table { border-collapse: collapse; }
        th, td { border: 1px solid #ccc; padding: .4rem .8rem; text-align: left; }
        th { background: #f0f0f0; }
        .qr { text-align: center; }
        .qr img { width: 220px; height: 220px; border: 1px solid #ccc; }
        .muted { color: #666; max-width: 220px; }
        form { display: inline; }
        .actions { margin-top: 1.5rem; }
        .actions a, .actions button { margin-right: .6rem; }
    </style>
</head>
<body>
<p><a href="<%= ctx %>/patients">&larr; Liste des patients</a></p>
<h1>Fiche patient n°<%= p.getId() %></h1>

<div class="fiche">
    <table>
        <tr><th>Nom</th><td><%= esc(p.getNom()) %></td></tr>
        <tr><th>Prénom</th><td><%= esc(p.getPrenom()) %></td></tr>
        <tr><th>Date de naissance</th><td><%= esc(p.getDateNaissance()) %></td></tr>
        <tr><th>Sexe</th><td><%= esc(p.getSexe()) %></td></tr>
        <tr><th>Téléphone</th><td><%= esc(p.getTelephone()) %></td></tr>
        <tr><th>Adresse</th><td><%= esc(p.getAdresse()) %></td></tr>
        <tr><th>Créé le</th><td><%= p.getDateCreation() == null ? "" : esc(p.getDateCreation().toString().replace('T', ' ')) %></td></tr>
    </table>

    <div class="qr">
        <%-- served by the cdn.localhost virtual host; the message shows if the image is missing --%>
        <div id="qr-ok">
            <img src="<%= esc(qrCodeUrl) %>" alt="QR code du patient <%= p.getId() %>"
                 onerror="document.getElementById('qr-ok').hidden = true; document.getElementById('qr-missing').hidden = false;">
            <div><a href="<%= esc(qrCodeUrl) %>" target="_blank">Ouvrir l'image</a></div>
        </div>
        <p id="qr-missing" class="muted" hidden>QR code pas encore généré.<br>Lancez <code>./generate-qr.sh</code> puis rechargez la page.</p>
    </div>
</div>

<div class="actions">
    <a href="<%= ctx %>/patients/saisie?id=<%= p.getId() %>">Modifier</a>
    <form method="post" action="<%= ctx %>/patients/supprimer"
          onsubmit="return confirm('Supprimer ce patient ?');">
        <input type="hidden" name="id" value="<%= p.getId() %>">
        <button type="submit">Supprimer</button>
    </form>
</div>
</body>
</html>
