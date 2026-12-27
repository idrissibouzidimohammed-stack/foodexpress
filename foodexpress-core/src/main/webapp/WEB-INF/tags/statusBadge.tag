<%@ tag description="Quiet semantic status badge (unslop)" pageEncoding="UTF-8" %>
<%@ attribute name="status" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="dotColor" value="#7b7266"/>
<c:if test="${status eq 'PREMIUM' or status eq 'LIVREE' or status eq 'VALIDEE'}">
    <c:set var="dotColor" value="#16a34a"/>
</c:if>
<c:if test="${status eq 'PRO' or status eq 'EN_PREPARATION' or status eq 'EN_LIVRAISON'}">
    <c:set var="dotColor" value="#c2410c"/>
</c:if>
<c:if test="${status eq 'ANNULEE' or status eq 'BLOQUEE_ALLERGENE' or status eq 'SUSPENDED'}">
    <c:set var="dotColor" value="#dc2626"/>
</c:if>
<span class="fe-badge">
    <span class="fe-badge-dot" style="background:${dotColor};"></span>
    <span><c:out value="${status}"/></span>
</span>
