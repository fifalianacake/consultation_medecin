<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List, com.consultation.medecin.model.Medicaments" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    List<Medicaments> rows = (List<Medicaments>) request.getAttribute("medicaments");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title>Médicaments</title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1>Médicaments</h1>
<p><a href="<%= ctx %>/medicaments/saisie">+ Ajouter un médicament</a></p>

<% if (rows == null || rows.isEmpty()) { %>
    <p>Aucun élément.</p>
<% } else { %>
<table>
    <tr><th>Id</th><th>Nom</th><th>Forme</th><th>Dosage</th><th>Actions</th></tr>
    <% for (Medicaments x : rows) { %>
    <tr>
        <td><%= x.getId() %></td>
        <td><%= esc(x.getNom()) %></td>
        <td><%= esc(x.getForme()) %></td>
        <td><%= esc(x.getDosage()) %></td>
        <td class="actions">
            <a href="<%= ctx %>/medicaments/saisie?id=<%= x.getId() %>">Modifier</a>
            <form class="inline" method="post" action="<%= ctx %>/medicaments/supprimer"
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
