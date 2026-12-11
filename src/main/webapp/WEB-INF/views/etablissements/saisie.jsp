<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.consultation.medecin.model.Etablissements" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    Etablissements x = (Etablissements) request.getAttribute("etablissement");
    if (x == null) x = new Etablissements();
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    boolean edit = x.getId() != null;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title><%= edit ? "Modifier l'établissement" : "Ajouter un établissement" %></title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1><%= edit ? "Modifier l'établissement n°" + x.getId() : "Ajouter un établissement" %></h1>

<% if (error != null) { %>
    <p class="error"><%= esc(error) %></p>
<% } %>

<form class="edit" method="post" action="<%= ctx %>/etablissements/save">
    <% if (edit) { %>
        <input type="hidden" name="id" value="<%= x.getId() %>">
    <% } %>
    <label>Nom *
        <input type="text" name="nom" value="<%= esc(x.getNom()) %>" required>
    </label>
    <label>Adresse
        <textarea name="adresse" rows="2"><%= esc(x.getAdresse()) %></textarea>
    </label>
    <label>Téléphone
        <input type="tel" name="telephone" value="<%= esc(x.getTelephone()) %>">
    </label>
    <button type="submit">Enregistrer</button>
    <a href="<%= ctx %>/etablissements">Annuler</a>
</form>
</body>
</html>
