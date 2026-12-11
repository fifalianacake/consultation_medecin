<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="com.consultation.medecin.model.Patient" %>
<%@ page import="static com.consultation.medecin.util.Html.esc" %>
<%
    Patient p = (Patient) request.getAttribute("patient");
    if (p == null) p = new Patient();
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
    boolean edit = p.getId() != null;
    String sexe = p.getSexe() == null ? "" : p.getSexe();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title><%= edit ? "Modifier un patient" : "Nouveau patient" %></title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1><%= edit ? "Modifier le patient n°" + p.getId() : "Nouveau patient" %></h1>

<% if (error != null) { %>
    <p class="error"><%= esc(error) %></p>
<% } %>

<form class="edit" method="post" action="<%= ctx %>/patients/save">
    <% if (edit) { %>
        <input type="hidden" name="id" value="<%= p.getId() %>">
    <% } %>

    <label>Nom *
        <input type="text" name="nom" maxlength="100" value="<%= esc(p.getNom()) %>" required>
    </label>
    <label>Prénom *
        <input type="text" name="prenom" maxlength="100" value="<%= esc(p.getPrenom()) %>" required>
    </label>
    <label>Date de naissance
        <input type="date" name="dateNaissance" value="<%= esc(p.getDateNaissance()) %>">
    </label>
    <label>Sexe
        <select name="sexe">
            <option value="" <%= sexe.isEmpty() ? "selected" : "" %>>--</option>
            <option value="M" <%= "M".equals(sexe) ? "selected" : "" %>>M</option>
            <option value="F" <%= "F".equals(sexe) ? "selected" : "" %>>F</option>
        </select>
    </label>
    <label>Téléphone
        <input type="tel" name="telephone" maxlength="20" value="<%= esc(p.getTelephone()) %>">
    </label>
    <label>Adresse
        <textarea name="adresse" rows="2"><%= esc(p.getAdresse()) %></textarea>
    </label>

    <button type="submit">Enregistrer</button>
    <a href="<%= ctx %><%= edit ? "/patients/fiche?id=" + p.getId() : "/patients" %>">Annuler</a>
</form>
</body>
</html>
