<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.consultation.medecin.model.Medicaments" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    Medicaments x = (Medicaments) request.getAttribute("medicament");
    if (x == null) x = new Medicaments();
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    boolean edit = x.getId() != null;
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title><%= edit ? "Modifier le médicament" : "Ajouter un médicament" %></title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1><%= edit ? "Modifier le médicament n°" + x.getId() : "Ajouter un médicament" %></h1>

<% if (error != null) { %>
    <p class="error"><%= esc(error) %></p>
<% } %>

<form class="edit" method="post" action="<%= ctx %>/medicaments/save">
    <% if (edit) { %>
        <input type="hidden" name="id" value="<%= x.getId() %>">
    <% } %>
    <label>Nom *
        <input type="text" name="nom" value="<%= esc(x.getNom()) %>" required>
    </label>
    <label>Forme (comprimé, sirop...)
        <input type="text" name="forme" value="<%= esc(x.getForme()) %>">
    </label>
    <label>Dosage (ex. 500 mg)
        <input type="text" name="dosage" value="<%= esc(x.getDosage()) %>">
    </label>
    <button type="submit">Enregistrer</button>
    <a href="<%= ctx %>/medicaments">Annuler</a>
</form>
</body>
</html>
