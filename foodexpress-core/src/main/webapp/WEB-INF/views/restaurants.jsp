<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Restaurants">
    <style>
        .fe-page-head {
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: flex-end;
            gap: 16px;
            margin-bottom: 24px;
        }
        .fe-page-title {
            font-size: 32px;
            font-weight: 500;
            letter-spacing: -0.02em;
            line-height: 1.15;
            margin: 0;
        }
        .fe-filter-bar {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 12px;
            padding: 16px;
            margin-bottom: 24px;
        }
        .fe-filter-bar .fe-select { min-width: 200px; }
        .fe-resto-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 16px;
        }
        .fe-resto-card {
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            gap: 16px;
            padding: 20px;
            transition: border-color 150ms var(--ease);
        }
        .fe-resto-card:hover { border-color: var(--hairline-strong); }
        .fe-resto-top {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            gap: 12px;
        }
        .fe-resto-name {
            font-size: 16px;
            font-weight: 500;
            margin: 0 0 4px;
            line-height: 1.3;
        }
        .fe-resto-meta {
            font-size: 13px;
            color: var(--text-secondary);
            margin: 0;
        }
        .fe-resto-rating {
            font-family: var(--font-mono);
            font-variant-numeric: tabular-nums;
            font-size: 13px;
            font-weight: 500;
            color: var(--text-primary);
            background: var(--bg-raised);
            padding: 4px 8px;
            border-radius: var(--radius-sm);
            flex-shrink: 0;
        }
        .fe-resto-foot {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding-top: 12px;
            border-top: 1px solid var(--hairline);
            font-size: 12px;
            color: var(--text-muted);
        }
        @media (max-width: 1024px) { .fe-resto-grid { grid-template-columns: repeat(2, 1fr); } }
        @media (max-width: 640px) {
            .fe-resto-grid { grid-template-columns: 1fr; }
            .fe-filter-bar .fe-select { width: 100%; }
        }
    </style>

    <div class="fe-page-head">
        <div>
            <h1 class="fe-page-title"><fmt:message key="nav.restaurants"/></h1>
            <p style="margin:6px 0 0;color:var(--text-secondary);font-size:14px;">
                <span class="fe-mono"><c:out value="${result.totalElements()}"/></span> etablissements disponibles a Meknes
            </p>
        </div>
    </div>

    <form class="fe-card fe-filter-bar" method="get" action="${pageContext.request.contextPath}/restaurants">
        <select class="fe-select" name="zone" aria-label="Zone de livraison">
            <option value=""><fmt:message key="search.allZones"/></option>
            <c:forEach items="${zones}" var="z">
                <option value="<c:out value='${z.code}'/>" ${param.zone eq z.code ? 'selected' : ''}>
                    <c:out value="${z.name}"/>
                </option>
            </c:forEach>
        </select>
        <select class="fe-select" name="cuisine" aria-label="Type de cuisine">
            <option value=""><fmt:message key="search.allCuisines"/></option>
            <c:forEach items="${cuisines}" var="cui">
                <option value="<c:out value='${cui.name}'/>" ${param.cuisine eq cui.name ? 'selected' : ''}>
                    <c:out value="${cui.name}"/>
                </option>
            </c:forEach>
        </select>
        <button type="submit" class="fe-btn fe-btn-primary"><fmt:message key="search.filter"/></button>
    </form>

    <div class="fe-resto-grid">
        <c:forEach items="${result.content()}" var="r">
            <article class="fe-card fe-resto-card">
                <div>
                    <div class="fe-resto-top">
                        <div>
                            <h2 class="fe-resto-name"><c:out value="${r.name()}"/></h2>
                            <p class="fe-resto-meta">
                                <c:out value="${r.cuisine()}"/> &bull; <span class="fe-mono"><c:out value="${r.zoneCode()}"/></span>
                            </p>
                        </div>
                        <span class="fe-resto-rating"><c:out value="${r.rating()}"/> / 5</span>
                    </div>
                </div>
                <div class="fe-resto-foot">
                    <span class="fe-mono">Prep <c:out value="${r.avgPrepMinutes()}"/> min &bull; Cap <c:out value="${r.capacityPerSlot()}"/>/creneau</span>
                    <fe:statusBadge status="${r.plan()}"/>
                </div>
            </article>
        </c:forEach>
    </div>
</fe:layout>
