<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ page import="java.util.List" %>
<%@ page import="com.consultation.medecin.model.*" %>
<%@ page import="static com.consultation.medecin.util.Html.*" %>
<%
    Integer consultationId = (Integer) request.getAttribute("consultationId");
    OrdonnanceDetails l = (OrdonnanceDetails) request.getAttribute("ligne");
    List<Medicaments> medicaments = (List<Medicaments>) request.getAttribute("medicaments");
    String error = (String) request.getAttribute("error");
    String ctx = request.getContextPath();
%>
<!DOCTYPE html>
<html lang="fr">
<head>
    <%@ include file="../_head.jspf" %>
    <title>Modifier une ligne d'ordonnance</title>
</head>
<body>
<%@ include file="../_nav.jspf" %>
<h1>Modifier une ligne d'ordonnance</h1>

<% if (error != null) { %>
    <p class="error"><%= esc(error) %></p>
<% } %>

<form class="edit" method="post" action="<%= ctx %>/consultations/ordonnance/ligne/save">
    <input type="hidden" name="id" value="<%= l.getId() %>">
    <input type="hidden" name="consultationId" value="<%= consultationId %>">
    <label>Médicament *
        <select name="medicamentId" required>
            <% for (Medicaments m : medicaments) { %>
                <option value="<%= m.getId() %>" <%= selected(m.getId(), l.getMedicamentId()) %>><%= esc(m.getNom()) %> <%= esc(m.getForme()) %> <%= esc(m.getDosage()) %></option>
            <% } %>
        </select>
    </label>
    <label>Posologie *
        <input type="text" name="posologie" value="<%= esc(l.getPosologie()) %>" required>
    </label>
    <div class="row">
        <label>Durée (jours)
            <input type="number" name="dureeJours" min="1" value="<%= esc(l.getDureeJours()) %>">
        </label>
        <label>Quantité
            <input type="number" name="quantite" min="1" value="<%= esc(l.getQuantite()) %>">
        </label>
    </div>
    <button type="submit">Enregistrer</button>
    <a href="<%= ctx %>/consultations/fiche?id=<%= consultationId %>">Annuler</a>
</form>
</body>
</html>
