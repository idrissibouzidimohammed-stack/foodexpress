<%@ tag description="Status badge custom tag" pageEncoding="UTF-8" %>
<%@ attribute name="status" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<span style="padding:3px 10px;border-radius:999px;font-size:12px;font-weight:600;background:#e0f2fe;color:#0369a1;">
    <c:out value="${status}"/>
</span>
