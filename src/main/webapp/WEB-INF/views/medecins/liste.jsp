<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.consultation.medecin.model.Medecins" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    List<Medecins> rows = (List<Medecins>) request.getAttribute("medecins");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title>Médecins</title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1>Médecins</h1>
<p><a href="<%= ctx %>/medecins/saisie">+ Ajouter un médecin</a></p>

<% if (rows == null || rows.isEmpty()) { %>
    <p>Aucun élément.</p>
<% } else { %>
<table>
    <tr><th>Id</th><th>Nom</th><th>Prénom</th><th>Spécialité</th><th>Téléphone</th><th>Actions</th></tr>
    <% for (Medecins x : rows) { %>
    <tr>
        <td><%= x.getId() %></td>
        <td><%= esc(x.getNom()) %></td>
        <td><%= esc(x.getPrenom()) %></td>
        <td><%= esc(x.getSpecialite()) %></td>
        <td><%= esc(x.getTelephone()) %></td>
        <td class="actions">
            <a href="<%= ctx %>/medecins/saisie?id=<%= x.getId() %>">Modifier</a>
            <form class="inline" method="post" action="<%= ctx %>/medecins/supprimer"
                  onsubmit="return confirm('Supprimer cet élément ?');">
                <input type="hidden" name="id" value="<%= x.getId() %>">
                <button type="submit">Supprimer</button>
            </form>
        </td>
    </tr>
    <% } %>
</table>
<% } %>
</body>
</html>
