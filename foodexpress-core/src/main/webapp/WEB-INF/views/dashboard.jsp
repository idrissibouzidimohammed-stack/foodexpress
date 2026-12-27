<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Tableau de bord">
    <style>
        .fe-dash-head {
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            align-items: center;
            gap: 16px;
            margin-bottom: 24px;
        }
        .fe-dash-title { font-size: 30px; font-weight: 500; letter-spacing: -0.02em; margin: 0; }
        .fe-dash-actions { display: flex; gap: 8px; }
        .fe-kpi-row {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 16px;
            margin-bottom: 24px;
        }
        .fe-kpi-box { padding: 20px 24px; }
        .fe-kpi-label { font-size: 13px; color: var(--text-muted); margin: 0 0 8px; }
        .fe-kpi-val {
            font-family: var(--font-mono);
            font-variant-numeric: tabular-nums;
            font-size: 30px;
            font-weight: 500;
            margin: 0;
            line-height: 1.1;
        }
        .fe-dash-split {
            display: grid;
            grid-template-columns: 2fr 1fr;
            gap: 16px;
            align-items: stretch;
        }
        .fe-chart-head {
            display: flex;
            justify-content: space-between;
            align-items: baseline;
            margin-bottom: 16px;
        }
        .fe-ops-table {
            width: 100%;
            border-collapse: collapse;
        }
        .fe-ops-table tr {
            border-bottom: 1px solid var(--hairline);
        }
        .fe-ops-table tr:last-child { border-bottom: none; }
        .fe-ops-table td {
            padding: 14px 0;
            font-size: 14px;
        }
        .fe-ops-table td:last-child {
            text-align: right;
            font-family: var(--font-mono);
            font-variant-numeric: tabular-nums;
            font-weight: 500;
        }
        @media (max-width: 960px) {
            .fe-kpi-row { grid-template-columns: repeat(2, 1fr); }
            .fe-dash-split { grid-template-columns: 1fr; }
        }
        @media (max-width: 540px) {
            .fe-kpi-row { grid-template-columns: 1fr; }
        }
    </style>

    <div class="fe-dash-head">
        <div>
            <h1 class="fe-dash-title"><fmt:message key="nav.dashboard"/></h1>
            <p style="margin:4px 0 0;color:var(--text-secondary);font-size:14px;">Synthese operationnelle de la plateforme (F-30 &ndash; F-32)</p>
        </div>
        <div class="fe-dash-actions">
            <a class="fe-btn fe-btn-secondary" href="${pageContext.request.contextPath}/export?format=pdf"><fmt:message key="export.pdf"/></a>
            <a class="fe-btn fe-btn-primary" href="${pageContext.request.contextPath}/export?format=xlsx"><fmt:message key="export.excel"/></a>
        </div>
    </div>

    <div class="fe-kpi-row">
        <div class="fe-card fe-kpi-box">
            <p class="fe-kpi-label"><fmt:message key="kpi.totalOrders"/></p>
            <p class="fe-kpi-val"><c:out value="${kpis.totalOrders}"/></p>
        </div>
        <div class="fe-card fe-kpi-box">
            <p class="fe-kpi-label"><fmt:message key="kpi.totalRestaurants"/></p>
            <p class="fe-kpi-val"><c:out value="${kpis.totalRestaurants}"/></p>
        </div>
        <div class="fe-card fe-kpi-box">
            <p class="fe-kpi-label"><fmt:message key="kpi.totalClients"/></p>
            <p class="fe-kpi-val"><c:out value="${kpis.totalClients}"/></p>
        </div>
        <div class="fe-card fe-kpi-box">
            <p class="fe-kpi-label"><fmt:message key="kpi.avgBasketMad"/></p>
            <p class="fe-kpi-val"><c:out value="${kpis.avgBasketMad}"/></p>
        </div>
    </div>

    <div class="fe-dash-split">
        <section class="fe-card">
            <div class="fe-chart-head">
                <h2 style="font-size:16px;font-weight:500;margin:0;">Repartition par zone de livraison</h2>
                <span class="fe-mono" style="font-size:12px;color:var(--text-muted);">30 restaurants</span>
            </div>
            <svg viewBox="0 0 600 220" width="100%" height="220" role="img" aria-label="Repartition des restaurants par zone">
                <line x1="40" y1="30" x2="580" y2="30" stroke="rgba(31,27,22,0.08)" stroke-dasharray="3 3"/>
                <line x1="40" y1="85" x2="580" y2="85" stroke="rgba(31,27,22,0.08)" stroke-dasharray="3 3"/>
                <line x1="40" y1="140" x2="580" y2="140" stroke="rgba(31,27,22,0.08)" stroke-dasharray="3 3"/>
                <line x1="40" y1="185" x2="580" y2="185" stroke="rgba(31,27,22,0.14)"/>

                <rect x="85" y="75" width="76" height="110" rx="6" fill="#c2410c"/>
                <text x="123" y="65" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="12" fill="#1f1b16">8</text>
                <text x="123" y="206" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="11" fill="#7b7266">Z-CENTRE</text>

                <rect x="205" y="75" width="76" height="110" rx="6" fill="#5e554a"/>
                <text x="243" y="65" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="12" fill="#1f1b16">8</text>
                <text x="243" y="206" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="11" fill="#7b7266">Z-MARJANE</text>

                <rect x="325" y="89" width="76" height="96" rx="6" fill="#7b7266"/>
                <text x="363" y="79" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="12" fill="#1f1b16">7</text>
                <text x="363" y="206" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="11" fill="#7b7266">Z-MEDINA</text>

                <rect x="445" y="89" width="76" height="96" rx="6" fill="#a89f91"/>
                <text x="483" y="79" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="12" fill="#1f1b16">7</text>
                <text x="483" y="206" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="11" fill="#7b7266">Z-TOULAL</text>
            </svg>
        </section>

        <section class="fe-card">
            <h2 style="font-size:16px;font-weight:500;margin:0 0 12px;">Qualite de service</h2>
            <table class="fe-ops-table">
                <tr>
                    <td><fmt:message key="kpi.avgRating"/></td>
                    <td><c:out value="${kpis.avgRating}"/> / 5</td>
                </tr>
                <tr>
                    <td><fmt:message key="kpi.lateRatePercent"/></td>
                    <td><c:out value="${kpis.lateRatePercent}"/>%</td>
                </tr>
                <tr>
                    <td><fmt:message key="kpi.avgDeliveryMinutes"/></td>
                    <td><c:out value="${kpis.avgDeliveryMinutes}"/> min</td>
                </tr>
            </table>
        </section>
    </div>
</fe:layout>
