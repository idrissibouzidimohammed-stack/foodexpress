<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Restaurants">
    <div class="card">
        <form method="get" action="${pageContext.request.contextPath}/restaurants">
            <select name="zone">
                <option value="">Toutes les zones</option>
                <c:forEach items="${zones}" var="z">
                    <option value="<c:out value='${z.code}'/>"><c:out value="${z.name}"/></option>
                </c:forEach>
            </select>
            <select name="cuisine">
                <option value="">Toutes les cuisines</option>
                <c:forEach items="${cuisines}" var="cui">
                    <option value="<c:out value='${cui.name}'/>"><c:out value="${cui.name}"/></option>
                </c:forEach>
            </select>
            <button type="submit" class="btn"><fmt:message key="search.filter"/></button>
        </form>
    </div>
    <div class="grid">
        <c:forEach items="${result.content()}" var="r">
            <div class="card">
                <h3><c:out value="${r.name()}"/></h3>
                <p><c:out value="${r.cuisine()}"/> &bull; <c:out value="${r.zoneCode()}"/> &bull; &#9733; <c:out value="${r.rating()}"/></p>
                <fe:statusBadge status="${r.plan()}"/>
            </div>
        </c:forEach>
    </div>
</fe:layout>
