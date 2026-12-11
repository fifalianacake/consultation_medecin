<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.consultation.medecin.model.Etablissements" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    List<Etablissements> rows = (List<Etablissements>) request.getAttribute("etablissements");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title>Établissements médicaux</title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1>Établissements médicaux</h1>
<p><a href="<%= ctx %>/etablissements/saisie">+ Ajouter un établissement</a></p>

<% if (rows == null || rows.isEmpty()) { %>
    <p>Aucun élément.</p>
<% } else { %>
<table>
    <tr><th>Id</th><th>Nom</th><th>Adresse</th><th>Téléphone</th><th>Actions</th></tr>
    <% for (Etablissements x : rows) { %>
    <tr>
        <td><%= x.getId() %></td>
        <td><%= esc(x.getNom()) %></td>
        <td><%= esc(x.getAdresse()) %></td>
        <td><%= esc(x.getTelephone()) %></td>
        <td class="actions">
            <a href="<%= ctx %>/etablissements/saisie?id=<%= x.getId() %>">Modifier</a>
            <form class="inline" method="post" action="<%= ctx %>/etablissements/supprimer"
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
