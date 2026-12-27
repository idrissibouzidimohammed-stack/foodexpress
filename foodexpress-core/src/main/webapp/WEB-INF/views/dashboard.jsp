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
        .fe-zone-bar {
            transform-box: fill-box;
            transform-origin: center bottom;
            transform: scaleY(0);
            transition: transform 560ms cubic-bezier(0.22, 1, 0.36, 1);
        }
        .fe-zone-bar-label {
            opacity: 0;
            transition: opacity 320ms cubic-bezier(0.22, 1, 0.36, 1);
        }
        #dash-content.is-animated .fe-zone-bar {
            transform: scaleY(1);
        }
        #dash-content.is-animated .fe-zone-bar-label {
            opacity: 1;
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
            <p id="dash-sub" style="margin:4px 0 0;color:var(--text-secondary);font-size:14px;">Verification de session Clerk...</p>
        </div>
        <div class="fe-dash-actions" id="dash-actions" style="display:none;">
            <button type="button" class="fe-btn fe-btn-secondary" onclick="downloadExport('pdf')"><fmt:message key="export.pdf"/></button>
            <button type="button" class="fe-btn fe-btn-primary" onclick="downloadExport('xlsx')"><fmt:message key="export.excel"/></button>
        </div>
    </div>

    <div id="dash-guard" class="fe-card" style="display:none;max-width:520px;">
        <h2 style="font-size:18px;font-weight:500;margin:0 0 8px;">Acces restreint</h2>
        <p id="dash-guard-msg" style="color:var(--text-secondary);font-size:14px;margin:0 0 16px;">
            Connectez-vous avec un compte autorise (ADMIN, COMPTABLE, DISPATCHER ou SUPPORT) pour consulter le tableau de bord.
        </p>
        <a class="fe-btn fe-btn-primary" href="${pageContext.request.contextPath}/login">Se connecter avec Clerk</a>
    </div>

    <div id="dash-content" style="display:none;">
        <div class="fe-kpi-row">
            <div class="fe-card fe-kpi-box">
                <p class="fe-kpi-label"><fmt:message key="kpi.totalOrders"/></p>
                <p class="fe-kpi-val" id="kpi-orders">--</p>
            </div>
            <div class="fe-card fe-kpi-box">
                <p class="fe-kpi-label"><fmt:message key="kpi.totalRestaurants"/></p>
                <p class="fe-kpi-val" id="kpi-restos">--</p>
            </div>
            <div class="fe-card fe-kpi-box">
                <p class="fe-kpi-label"><fmt:message key="kpi.totalClients"/></p>
                <p class="fe-kpi-val" id="kpi-clients">--</p>
            </div>
            <div class="fe-card fe-kpi-box">
                <p class="fe-kpi-label"><fmt:message key="kpi.avgBasketMad"/></p>
                <p class="fe-kpi-val" id="kpi-basket">--</p>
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

                    <rect class="fe-zone-bar" style="transition-delay:60ms;" x="85" y="75" width="76" height="110" rx="6" fill="#c2410c"/>
                    <text class="fe-zone-bar-label" style="transition-delay:280ms;" x="123" y="65" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="12" fill="#1f1b16">8</text>
                    <text x="123" y="206" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="11" fill="#7b7266">Z-CENTRE</text>

                    <rect class="fe-zone-bar" style="transition-delay:140ms;" x="205" y="75" width="76" height="110" rx="6" fill="#5e554a"/>
                    <text class="fe-zone-bar-label" style="transition-delay:360ms;" x="243" y="65" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="12" fill="#1f1b16">8</text>
                    <text x="243" y="206" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="11" fill="#7b7266">Z-MARJANE</text>

                    <rect class="fe-zone-bar" style="transition-delay:220ms;" x="325" y="89" width="76" height="96" rx="6" fill="#7b7266"/>
                    <text class="fe-zone-bar-label" style="transition-delay:440ms;" x="363" y="79" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="12" fill="#1f1b16">7</text>
                    <text x="363" y="206" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="11" fill="#7b7266">Z-MEDINA</text>

                    <rect class="fe-zone-bar" style="transition-delay:300ms;" x="445" y="89" width="76" height="96" rx="6" fill="#a89f91"/>
                    <text class="fe-zone-bar-label" style="transition-delay:520ms;" x="483" y="79" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="12" fill="#1f1b16">7</text>
                    <text x="483" y="206" text-anchor="middle" font-family="JetBrains Mono, monospace" font-size="11" fill="#7b7266">Z-TOULAL</text>
                </svg>
            </section>

            <section class="fe-card">
                <h2 style="font-size:16px;font-weight:500;margin:0 0 12px;">Qualite de service</h2>
                <table class="fe-ops-table">
                    <tr>
                        <td><fmt:message key="kpi.avgRating"/></td>
                        <td id="kpi-rating">--</td>
                    </tr>
                    <tr>
                        <td><fmt:message key="kpi.lateRatePercent"/></td>
                        <td id="kpi-late">--</td>
                    </tr>
                    <tr>
                        <td><fmt:message key="kpi.avgDeliveryMinutes"/></td>
                        <td id="kpi-delivery">--</td>
                    </tr>
                </table>
            </section>
        </div>
    </div>

    <c:if test="${not empty clerkPublishableKey and not empty clerkFrontendApiUrl}">
        <script defer crossorigin="anonymous" src="<c:out value='${clerkFrontendApiUrl}'/>/npm/@clerk/ui@1/dist/ui.browser.js"></script>
        <script
            defer
            crossorigin="anonymous"
            data-clerk-publishable-key="<c:out value='${clerkPublishableKey}'/>"
            src="<c:out value='${clerkFrontendApiUrl}'/>/npm/@clerk/clerk-js@6/dist/clerk.browser.js"
            type="text/javascript">
        </script>
        <script>
            let activeClerk = null;
            window.addEventListener("load", async () => {
                const sub = document.getElementById("dash-sub");
                const guard = document.getElementById("dash-guard");
                const guardMsg = document.getElementById("dash-guard-msg");
                const content = document.getElementById("dash-content");
                const actions = document.getElementById("dash-actions");
                try {
                    const clerk = window.Clerk;
                    if (!clerk) {
                        sub.textContent = "Clerk indisponible.";
                        guard.style.display = "block";
                        return;
                    }
                    await clerk.load({ ui: { ClerkUI: window.__internal_ClerkUICtor } });
                    activeClerk = clerk;
                    if (!clerk.user) {
                        sub.textContent = "Authentification requise";
                        guard.style.display = "block";
                        return;
                    }
                    const token = await clerk.session.getToken();
                    const res = await fetch("/api/v1/admin/kpis", {
                        headers: { Authorization: "Bearer " + token }
                    });
                    if (!res.ok) {
                        sub.textContent = "Acces refuse (HTTP " + res.status + ")";
                        guardMsg.textContent = "Votre role actuel (" + (clerk.user.publicMetadata?.role || "CLIENT") + ") n'autorise pas l'acces au tableau de bord.";
                        guard.style.display = "block";
                        return;
                    }
                    const kpis = await res.json();
                    document.getElementById("kpi-orders").textContent = kpis.totalOrders ?? 0;
                    document.getElementById("kpi-restos").textContent = kpis.totalRestaurants ?? 0;
                    document.getElementById("kpi-clients").textContent = kpis.totalClients ?? 0;
                    document.getElementById("kpi-basket").textContent = kpis.avgBasketMad ?? 0;
                    document.getElementById("kpi-rating").textContent = (kpis.avgRating ?? 0) + " / 5";
                    document.getElementById("kpi-late").textContent = (kpis.lateRatePercent ?? 0) + "%";
                    document.getElementById("kpi-delivery").textContent = (kpis.avgDeliveryMinutes ?? 0) + " min";
                    sub.textContent = "Synthese operationnelle de la plateforme (F-30 - F-32)";
                    content.style.display = "block";
                    actions.style.display = "flex";
                    requestAnimationFrame(() => requestAnimationFrame(() => content.classList.add("is-animated")));
                } catch (e) {
                    sub.textContent = "Erreur lors du chargement";
                    guard.style.display = "block";
                }
            });

            async function downloadExport(fmt) {
                if (!activeClerk?.session) return;
                const token = await activeClerk.session.getToken();
                const res = await fetch("${pageContext.request.contextPath}/export?format=" + fmt, {
                    headers: { Authorization: "Bearer " + token }
                });
                if (!res.ok) {
                    alert("Export refuse (HTTP " + res.status + ")");
                    return;
                }
                const blob = await res.blob();
                const url = URL.createObjectURL(blob);
                const a = document.createElement("a");
                a.href = url;
                a.download = fmt === "xlsx" ? "foodexpress-kpi.xlsx" : "foodexpress-kpi.pdf";
                a.click();
                URL.revokeObjectURL(url);
            }
        </script>
    </c:if>
</fe:layout>
