<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.consultation.medecin.model.Medecins" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    Medecins x = (Medecins) request.getAttribute("medecin");
    if (x == null) x = new Medecins();
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    boolean edit = x.getId() != null;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title><%= edit ? "Modifier le médecin" : "Ajouter un médecin" %></title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1><%= edit ? "Modifier le médecin n°" + x.getId() : "Ajouter un médecin" %></h1>

<% if (error != null) { %>
    <p class="error"><%= esc(error) %></p>
<% } %>

<form class="edit" method="post" action="<%= ctx %>/medecins/save">
    <% if (edit) { %>
        <input type="hidden" name="id" value="<%= x.getId() %>">
    <% } %>
    <label>Nom *
        <input type="text" name="nom" value="<%= esc(x.getNom()) %>" required>
    </label>
    <label>Prénom
        <input type="text" name="prenom" value="<%= esc(x.getPrenom()) %>">
    </label>
    <label>Spécialité
        <input type="text" name="specialite" value="<%= esc(x.getSpecialite()) %>">
    </label>
    <label>Téléphone
        <input type="tel" name="telephone" value="<%= esc(x.getTelephone()) %>">
    </label>
    <button type="submit">Enregistrer</button>
    <a href="<%= ctx %>/medecins">Annuler</a>
</form>
</body>
</html>
