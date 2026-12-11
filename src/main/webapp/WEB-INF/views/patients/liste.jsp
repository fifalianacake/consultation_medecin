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
    <%@ include file="../_head.jspf" %>
    <title>Liste des patients</title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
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
            <form class="inline" method="post" action="<%= ctx %>/patients/supprimer"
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
