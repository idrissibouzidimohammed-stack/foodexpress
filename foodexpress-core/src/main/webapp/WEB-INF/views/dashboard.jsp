<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Tableau de bord">
    <div class="card">
        <h2>KPIs &amp; Reporting (F-30 &ndash; F-32)</h2>
        <a class="btn" href="${pageContext.request.contextPath}/export?format=pdf"><fmt:message key="export.pdf"/></a>
        <a class="btn" href="${pageContext.request.contextPath}/export?format=xlsx"><fmt:message key="export.excel"/></a>
    </div>
    <div class="grid">
        <c:forEach items="${kpis}" var="entry">
            <div class="card">
                <h4><fmt:message key="kpi.${entry.key}"/></h4>
                <h2><c:out value="${entry.value}"/></h2>
            </div>
        </c:forEach>
    </div>
</fe:layout>
