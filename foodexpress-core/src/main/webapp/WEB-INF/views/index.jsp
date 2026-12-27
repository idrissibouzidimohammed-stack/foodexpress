<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Accueil">
    <style>
        .fe-hero {
            position: relative;
            border-radius: var(--radius-xl);
            overflow: hidden;
            border: 1px solid var(--hairline);
            background: var(--bg-card);
            min-height: 440px;
            display: grid;
            grid-template-columns: 1.1fr 0.9fr;
            align-items: center;
            gap: 32px;
            padding: 48px;
            margin-bottom: 24px;
        }
        .fe-hero-bg {
            position: absolute;
            inset: 0;
            background-image: url('${pageContext.request.contextPath}/assets/hero-foodexpress.jpg');
            background-size: cover;
            background-position: right center;
            opacity: 0.9;
            mask-image: linear-gradient(90deg, transparent 0%, rgba(0,0,0,0.25) 38%, #000 72%);
            -webkit-mask-image: linear-gradient(90deg, transparent 0%, rgba(0,0,0,0.25) 38%, #000 72%);
            pointer-events: none;
        }
        .fe-hero-copy {
            position: relative;
            z-index: 2;
            max-width: 540px;
        }
        .fe-hero-title {
            font-family: var(--font-serif);
            font-size: clamp(38px, 4.8vw, 60px);
            font-weight: 400;
            line-height: 1.04;
            letter-spacing: -0.025em;
            margin: 0 0 16px;
            color: var(--text-primary);
        }
        .fe-hero-sub {
            font-size: 17px;
            line-height: 1.55;
            color: var(--text-secondary);
            margin: 0 0 28px;
            max-width: 34rem;
        }
        .fe-hero-actions {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 12px;
        }
        .fe-preview-wrap {
            position: relative;
            z-index: 2;
            justify-self: end;
            width: 100%;
            max-width: 360px;
        }
        .fe-preview-card {
            background: rgba(253, 251, 247, 0.96);
            backdrop-filter: blur(8px);
            border: 1px solid var(--hairline-strong);
            border-radius: var(--radius-lg);
            padding: 20px;
            box-shadow: var(--shadow-md);
        }
        .fe-preview-head {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 16px;
        }
        .fe-preview-route {
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 12px;
            padding: 12px 14px;
            border-radius: var(--radius-md);
            background: var(--bg-raised);
            margin-bottom: 16px;
            font-size: 13px;
        }
        .fe-preview-meta {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 12px;
            padding-top: 12px;
            border-top: 1px solid var(--hairline);
            font-size: 13px;
        }
        .fe-stats-row {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 16px;
            margin-bottom: 24px;
        }
        .fe-stat-card {
            padding: 20px 24px;
        }
        .fe-stat-label {
            font-size: 13px;
            color: var(--text-muted);
            margin: 0 0 8px;
        }
        .fe-stat-value {
            font-family: var(--font-mono);
            font-variant-numeric: tabular-nums;
            font-size: 30px;
            font-weight: 500;
            line-height: 1.1;
            margin: 0;
            color: var(--text-primary);
        }
        .fe-zones-strip {
            display: grid;
            grid-template-columns: repeat(4, 1fr);
            gap: 12px;
        }
        .fe-zone-item {
            background: var(--bg-card);
            border: 1px solid var(--hairline);
            border-radius: var(--radius-md);
            padding: 16px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }
        @media (max-width: 960px) {
            .fe-hero { grid-template-columns: 1fr; padding: 32px 24px; }
            .fe-hero-bg { opacity: 0.28; mask-image: none; -webkit-mask-image: none; }
            .fe-preview-wrap { justify-self: start; max-width: 100%; }
            .fe-stats-row, .fe-zones-strip { grid-template-columns: repeat(2, 1fr); }
        }
        @media (max-width: 540px) {
            .fe-stats-row, .fe-zones-strip { grid-template-columns: 1fr; }
        }
    </style>

    <section class="fe-hero">
        <div class="fe-hero-bg" aria-hidden="true"></div>
        <div class="fe-hero-copy">
            <h1 class="fe-hero-title"><fmt:message key="hero.heading"/></h1>
            <p class="fe-hero-sub"><fmt:message key="hero.sub"/></p>
            <div class="fe-hero-actions">
                <a class="fe-btn fe-btn-primary" href="${pageContext.request.contextPath}/restaurants">
                    <fmt:message key="hero.cta.primary"/>
                </a>
                <a class="fe-btn fe-btn-secondary" href="${pageContext.request.contextPath}/tracking">
                    <fmt:message key="hero.cta.secondary"/>
                </a>
            </div>
        </div>
        <div class="fe-preview-wrap">
            <div class="fe-preview-card">
                <div class="fe-preview-head">
                    <span class="fe-mono" style="font-size:12px;color:var(--text-muted);">Course #FX-0B48</span>
                    <fe:statusBadge status="EN_LIVRAISON"/>
                </div>
                <div class="fe-preview-route">
                    <span>Hamria</span>
                    <span class="fe-route-sig" aria-hidden="true"><span class="dot"></span><span class="line"></span><span class="end"></span></span>
                    <span>Marjane / ENSAM</span>
                </div>
                <div class="fe-preview-meta">
                    <div>
                        <div style="color:var(--text-muted);font-size:12px;">Temps estime</div>
                        <div class="fe-mono" style="font-weight:500;">18 min</div>
                    </div>
                    <div style="text-align:right;">
                        <div style="color:var(--text-muted);font-size:12px;">Total</div>
                        <div class="fe-mono" style="font-weight:500;">60.00 MAD</div>
                    </div>
                </div>
            </div>
        </div>
    </section>

    <section class="fe-stats-row" aria-label="Indicateurs cles">
        <div class="fe-card fe-stat-card">
            <p class="fe-stat-label"><fmt:message key="kpi.restaurants"/></p>
            <p class="fe-stat-value"><c:out value="${kpis.totalRestaurants}"/></p>
        </div>
        <div class="fe-card fe-stat-card">
            <p class="fe-stat-label"><fmt:message key="kpi.clients"/></p>
            <p class="fe-stat-value"><c:out value="${kpis.totalClients}"/></p>
        </div>
        <div class="fe-card fe-stat-card">
            <p class="fe-stat-label"><fmt:message key="kpi.orders"/></p>
            <p class="fe-stat-value"><c:out value="${kpis.totalOrders}"/></p>
        </div>
        <div class="fe-card fe-stat-card">
            <p class="fe-stat-label"><fmt:message key="kpi.avgBasket"/></p>
            <p class="fe-stat-value"><c:out value="${kpis.avgBasketMad}"/></p>
        </div>
    </section>

    <section class="fe-zones-strip" aria-label="Zones de livraison">
        <div class="fe-zone-item">
            <div>
                <div style="font-weight:500;font-size:14px;">Centre-Ville / Hamria</div>
                <div class="fe-mono" style="font-size:12px;color:var(--text-muted);">Z-CENTRE</div>
            </div>
            <span class="fe-mono" style="font-size:13px;color:var(--accent);font-weight:500;">12 MAD</span>
        </div>
        <div class="fe-zone-item">
            <div>
                <div style="font-weight:500;font-size:14px;">Marjane / ENSAM</div>
                <div class="fe-mono" style="font-size:12px;color:var(--text-muted);">Z-MARJANE</div>
            </div>
            <span class="fe-mono" style="font-size:13px;color:var(--accent);font-weight:500;">15 MAD</span>
        </div>
        <div class="fe-zone-item">
            <div>
                <div style="font-weight:500;font-size:14px;">Ancienne Medina</div>
                <div class="fe-mono" style="font-size:12px;color:var(--text-muted);">Z-MEDINA</div>
            </div>
            <span class="fe-mono" style="font-size:13px;color:var(--accent);font-weight:500;">18 MAD</span>
        </div>
        <div class="fe-zone-item">
            <div>
                <div style="font-weight:500;font-size:14px;">Toulal / Oued Fes</div>
                <div class="fe-mono" style="font-size:12px;color:var(--text-muted);">Z-TOULAL</div>
            </div>
            <span class="fe-mono" style="font-size:13px;color:var(--accent);font-weight:500;">20 MAD</span>
        </div>
    </section>
</fe:layout>
