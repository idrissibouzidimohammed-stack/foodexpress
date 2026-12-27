<%@ tag description="Common FoodExpress layout (no scriptlets, i18n, CSRF)" pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale scope="request" value="${not empty sessionScope.userLocale ? sessionScope.userLocale : 'fr'}"/>
<fmt:setBundle basename="messages" scope="request"/>
<!DOCTYPE html>
<html lang="${not empty sessionScope.userLocale ? sessionScope.userLocale : 'fr'}">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="csrf-token" content="<c:out value='${csrfToken}'/>"/>
    <title><c:out value="${title}"/> — FoodExpress</title>
    <style>
        body { font-family: system-ui, -apple-system, sans-serif; margin: 0; background: #f6f7fb; color: #1e293b; }
        header { background: #0f172a; color: #fff; padding: 14px 24px; display: flex; justify-content: space-between; align-items: center; }
        header a { color: #e2e8f0; text-decoration: none; margin-right: 16px; font-weight: 500; }
        header a:hover { color: #38bdf8; }
        main { max-width: 1180px; margin: 24px auto; padding: 0 20px; }
        .card { background: #fff; border-radius: 10px; padding: 20px; box-shadow: 0 2px 8px rgba(15,23,42,.06); margin-bottom: 16px; }
        .grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(220px, 1fr)); gap: 16px; }
        .btn { display: inline-block; background: #2563eb; color: #fff; padding: 8px 16px; border-radius: 6px; text-decoration: none; border: none; cursor: pointer; }
        footer { text-align: center; padding: 20px; color: #64748b; font-size: 13px; }
    </style>
</head>
<body>
<header>
    <div><strong>FoodExpress</strong> &nbsp;|&nbsp;
        <a href="${pageContext.request.contextPath}/index"><fmt:message key="nav.home"/></a>
        <a href="${pageContext.request.contextPath}/restaurants"><fmt:message key="nav.restaurants"/></a>
        <a href="${pageContext.request.contextPath}/tracking"><fmt:message key="nav.tracking"/></a>
        <a href="${pageContext.request.contextPath}/dashboard"><fmt:message key="nav.dashboard"/></a>
    </div>
    <div>
        <a href="${pageContext.request.contextPath}/login">Connexion (Clerk)</a>
        <a href="?lang=fr">FR</a>
        <a href="?lang=en">EN</a>
    </div>
</header>
<main>
    <jsp:doBody/>
</main>
<footer>FoodExpress &copy; 2026 — ENSAM Mekn&egrave;s / UPF — Jakarta EE 10 &amp; Spring Boot 3</footer>
</body>
</html>
