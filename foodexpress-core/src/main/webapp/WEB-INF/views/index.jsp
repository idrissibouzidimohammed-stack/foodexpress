<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Accueil">
    <div class="card">
        <h1><fmt:message key="hero.heading"/></h1>
        <p><fmt:message key="hero.sub"/></p>
    </div>
    <div class="grid">
        <div class="card"><h3><fmt:message key="kpi.restaurants"/></h3><h2><c:out value="${kpis.totalRestaurants}"/></h2></div>
        <div class="card"><h3><fmt:message key="kpi.clients"/></h3><h2><c:out value="${kpis.totalClients}"/></h2></div>
        <div class="card"><h3><fmt:message key="kpi.orders"/></h3><h2><c:out value="${kpis.totalOrders}"/></h2></div>
        <div class="card"><h3><fmt:message key="kpi.avgBasket"/></h3><h2><c:out value="${kpis.avgBasketMad}"/></h2></div>
    </div>
</fe:layout>
