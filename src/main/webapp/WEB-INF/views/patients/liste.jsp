<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.consultation.medecin.model.Patient" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    List<Patient> patients = (List<Patient>) request.getAttribute("patients");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <title>Liste des patients</title>
    <style>
        body { font-family: sans-serif; margin: 2rem; }
        table { border-collapse: collapse; width: 100%; }
        th, td { border: 1px solid #ccc; padding: .4rem .6rem; text-align: left; }
        th { background: #f0f0f0; }
        form { display: inline; }
        .actions a, .actions button { margin-right: .4rem; }
    </style>
</head>
<body>
<h1>Liste des patients</h1>
<p><a href="<%= ctx %>/patients/saisie">+ Nouveau patient</a></p>

<% if (patients == null || patients.isEmpty()) { %>
    <p>Aucun patient.</p>
<% } else { %>
<table>
    <tr>
        <th>Id</th><th>Nom</th><th>Prénom</th><th>Date de naissance</th>
        <th>Sexe</th><th>Téléphone</th><th>Actions</th>
    </tr>
    <% for (Patient p : patients) { %>
    <tr>
        <td><%= p.getId() %></td>
        <td><%= esc(p.getNom()) %></td>
        <td><%= esc(p.getPrenom()) %></td>
        <td><%= esc(p.getDateNaissance()) %></td>
        <td><%= esc(p.getSexe()) %></td>
        <td><%= esc(p.getTelephone()) %></td>
        <td class="actions">
            <a href="<%= ctx %>/patients/fiche?id=<%= p.getId() %>">Fiche</a>
            <a href="<%= ctx %>/patients/saisie?id=<%= p.getId() %>">Modifier</a>
            <form method="post" action="<%= ctx %>/patients/supprimer"
                  onsubmit="return confirm('Supprimer ce patient ?');">
                <input type="hidden" name="id" value="<%= p.getId() %>">
                <button type="submit">Supprimer</button>
            </form>
        </td>
    </tr>
    <% } %>
</table>
<% } %>
</body>
</html>
