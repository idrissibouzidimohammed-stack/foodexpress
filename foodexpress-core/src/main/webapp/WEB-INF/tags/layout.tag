<%@ tag description="FoodExpress Warm Editorial Layout (unslop)" pageEncoding="UTF-8" %>
<%@ attribute name="title" required="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="${not empty sessionScope.userLocale ? sessionScope.userLocale : 'fr'}" scope="request"/>
<fmt:setBundle basename="messages" scope="request"/>
<c:set var="curPath" value="${pageContext.request.servletPath}"/>
<!DOCTYPE html>
<html lang="${not empty sessionScope.userLocale ? sessionScope.userLocale : 'fr'}">
<head>
    <meta charset="UTF-8"/>
    <meta name="viewport" content="width=device-width, initial-scale=1.0"/>
    <meta name="csrf-token" content="<c:out value='${csrfToken}'/>"/>
    <title><c:out value="${title}"/> — FoodExpress</title>
    <link rel="preconnect" href="https://fonts.googleapis.com"/>
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin/>
    <link href="https://fonts.googleapis.com/css2?family=Instrument+Sans:wght@400;500;600&family=Instrument+Serif:ital@0;1&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet"/>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/scroll-motion.css"/>
    <script defer src="${pageContext.request.contextPath}/assets/scroll-motion.js"></script>
    <style>
        :root {
            --bg-page: #f7f4ee;
            --bg-card: #fdfbf7;
            --bg-raised: #efe9df;
            --hairline: rgba(31, 27, 22, 0.08);
            --hairline-strong: rgba(31, 27, 22, 0.14);
            --text-primary: #1f1b16;
            --text-secondary: #5e554a;
            --text-muted: #7b7266;
            --accent: #c2410c;
            --accent-hover: #9a3412;
            --accent-soft: rgba(194, 65, 12, 0.08);
            --positive: #16a34a;
            --negative: #dc2626;
            --font-sans: 'Instrument Sans', system-ui, -apple-system, sans-serif;
            --font-serif: 'Instrument Serif', Georgia, serif;
            --font-mono: 'JetBrains Mono', ui-monospace, monospace;
            --radius-sm: 6px;
            --radius-md: 8px;
            --radius-lg: 12px;
            --radius-xl: 16px;
            --shadow-sm: 0 1px 2px rgba(31, 27, 22, 0.05);
            --shadow-md: 0 8px 24px rgba(31, 27, 22, 0.06);
            --ease: cubic-bezier(0.22, 1, 0.36, 1);
        }
        *, *::before, *::after { box-sizing: border-box; }
        body {
            font-family: var(--font-sans);
            margin: 0;
            background: var(--bg-page);
            color: var(--text-primary);
            font-size: 15px;
            line-height: 1.55;
            -webkit-font-smoothing: antialiased;
        }
        .fe-nav-wrap {
            position: sticky;
            top: 0;
            z-index: 30;
            background: rgba(247, 244, 238, 0.92);
            backdrop-filter: blur(8px);
            border-bottom: 1px solid var(--hairline);
        }
        .fe-nav {
            max-width: 1320px;
            margin: 0 auto;
            height: 60px;
            padding: 0 24px;
            display: flex;
            align-items: center;
            justify-content: space-between;
            gap: 24px;
        }
        .fe-brand {
            display: inline-flex;
            align-items: center;
            gap: 10px;
            color: var(--text-primary);
            text-decoration: none;
            font-weight: 600;
            font-size: 17px;
            letter-spacing: -0.01em;
        }
        .fe-links {
            display: flex;
            align-items: center;
            gap: 4px;
        }
        .fe-links a {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            height: 36px;
            padding: 0 12px;
            border-radius: var(--radius-md);
            color: var(--text-secondary);
            text-decoration: none;
            font-size: 14px;
            font-weight: 500;
            transition: background-color 150ms var(--ease), color 150ms var(--ease);
        }
        .fe-links a:hover { background: var(--bg-raised); color: var(--text-primary); }
        .fe-links a.active { background: var(--bg-raised); color: var(--text-primary); }
        .fe-nav-actions {
            display: flex;
            align-items: center;
            gap: 12px;
        }
        .fe-lang {
            display: inline-flex;
            background: var(--bg-raised);
            border-radius: var(--radius-md);
            padding: 2px;
            border: 1px solid var(--hairline);
        }
        .fe-lang a {
            padding: 4px 8px;
            font-family: var(--font-mono);
            font-size: 12px;
            color: var(--text-muted);
            text-decoration: none;
            border-radius: var(--radius-sm);
            transition: background-color 150ms var(--ease), color 150ms var(--ease);
        }
        .fe-lang a.active {
            background: var(--bg-card);
            color: var(--text-primary);
            box-shadow: var(--shadow-sm);
        }
        .fe-login-link {
            font-size: 14px;
            font-weight: 500;
            color: var(--text-secondary);
            text-decoration: none;
            padding: 6px 12px;
            border-radius: var(--radius-md);
            transition: color 150ms var(--ease), background-color 150ms var(--ease);
        }
        .fe-login-link:hover { color: var(--text-primary); background: var(--bg-raised); }
        main.fe-main {
            max-width: 1320px;
            margin: 0 auto;
            padding: 32px 24px 64px;
            animation: feEnter 360ms var(--ease) both;
        }
        @keyframes feEnter {
            from { opacity: 0; transform: translateY(8px); }
            to { opacity: 1; transform: translateY(0); }
        }
        .fe-card {
            background: var(--bg-card);
            border: 1px solid var(--hairline);
            border-radius: var(--radius-lg);
            padding: 24px;
            box-shadow: var(--shadow-sm);
        }
        .fe-btn {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            gap: 8px;
            height: 40px;
            padding: 0 18px;
            border-radius: var(--radius-md);
            font-family: var(--font-sans);
            font-size: 14px;
            font-weight: 500;
            text-decoration: none;
            border: 1px solid transparent;
            cursor: pointer;
            transition: background-color 150ms var(--ease), border-color 150ms var(--ease), transform 120ms var(--ease);
        }
        .fe-btn:active { transform: scale(0.98); }
        .fe-btn-primary { background: var(--accent); color: #fdfbf7; }
        .fe-btn-primary:hover { background: var(--accent-hover); }
        .fe-btn-secondary { background: var(--bg-raised); color: var(--text-primary); border-color: var(--hairline); }
        .fe-btn-secondary:hover { border-color: var(--hairline-strong); }
        .fe-btn:focus-visible, input:focus-visible, select:focus-visible, a:focus-visible {
            outline: 2px solid var(--accent);
            outline-offset: 2px;
        }
        .fe-input, .fe-select {
            height: 40px;
            padding: 0 12px;
            border-radius: var(--radius-md);
            border: 1px solid var(--hairline-strong);
            background: var(--bg-card);
            color: var(--text-primary);
            font-family: var(--font-sans);
            font-size: 14px;
        }
        .fe-mono { font-family: var(--font-mono); font-variant-numeric: tabular-nums; }
        .fe-badge {
            display: inline-flex;
            align-items: center;
            gap: 6px;
            padding: 3px 10px;
            border-radius: var(--radius-sm);
            border: 1px solid var(--hairline);
            background: var(--bg-raised);
            font-family: var(--font-mono);
            font-size: 11px;
            font-weight: 500;
            color: var(--text-secondary);
        }
        .fe-badge-dot { width: 6px; height: 6px; border-radius: 999px; flex-shrink: 0; }
        .fe-route-sig {
            display: inline-flex;
            align-items: center;
            gap: 6px;
        }
        .fe-route-sig .dot { width: 6px; height: 6px; border-radius: 999px; background: var(--accent); }
        .fe-route-sig .line { width: 22px; height: 1px; border-top: 1.5px dashed var(--text-muted); }
        .fe-route-sig .end { width: 6px; height: 6px; border-radius: 999px; border: 1.5px solid var(--text-primary); }
        footer.fe-footer {
            max-width: 1320px;
            margin: 0 auto;
            padding: 24px;
            border-top: 1px solid var(--hairline);
            display: flex;
            flex-wrap: wrap;
            justify-content: space-between;
            gap: 12px;
            color: var(--text-muted);
            font-size: 13px;
        }
        @media (max-width: 820px) {
            .fe-nav { height: auto; padding: 12px 16px; flex-wrap: wrap; }
            .fe-links { order: 3; width: 100%; overflow-x: auto; padding-top: 4px; }
            main.fe-main { padding: 20px 16px 48px; }
        }
    </style>
</head>
<body>
<div class="fe-nav-wrap">
    <nav class="fe-nav" aria-label="Navigation principale">
        <a class="fe-brand" href="${pageContext.request.contextPath}/index">
            <span class="fe-route-sig" aria-hidden="true"><span class="dot"></span><span class="line"></span><span class="end"></span></span>
            <span>FoodExpress</span>
        </a>
        <div class="fe-links">
            <a href="${pageContext.request.contextPath}/index" class="${curPath eq '/WEB-INF/views/index.jsp' or curPath eq '/index' ? 'active' : ''}">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 10.5 12 3l9 7.5V20a1 1 0 0 1-1 1h-5v-6H9v6H4a1 1 0 0 1-1-1z"/></svg>
                <span><fmt:message key="nav.home"/></span>
            </a>
            <a href="${pageContext.request.contextPath}/restaurants" class="${curPath eq '/WEB-INF/views/restaurants.jsp' or curPath eq '/restaurants' ? 'active' : ''}">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 2v7c0 1.1.9 2 2 2h4a2 2 0 0 0 2-2V2"/><path d="M7 2v20"/><path d="M21 15V2v0a5 5 0 0 0-5 5v6c0 1.1.9 2 2 2h3Zm0 0v7"/></svg>
                <span><fmt:message key="nav.restaurants"/></span>
            </a>
            <a href="${pageContext.request.contextPath}/tracking" class="${curPath eq '/WEB-INF/views/tracking.jsp' or curPath eq '/tracking' ? 'active' : ''}">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><circle cx="6" cy="19" r="3"/><path d="M9 19h8.5a3.5 3.5 0 0 0 0-7h-11a3.5 3.5 0 0 1 0-7H15"/><circle cx="18" cy="5" r="3"/></svg>
                <span><fmt:message key="nav.tracking"/></span>
            </a>
            <a href="${pageContext.request.contextPath}/dashboard" class="${curPath eq '/WEB-INF/views/dashboard.jsp' or curPath eq '/dashboard' ? 'active' : ''}">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"><path d="M3 3v18h18"/><path d="m19 9-5 5-4-4-3 3"/></svg>
                <span><fmt:message key="nav.dashboard"/></span>
            </a>
        </div>
        <div class="fe-nav-actions">
            <button type="button" class="fe-login-link" id="fe-open-mobile-qr" style="display:inline-flex;align-items:center;gap:6px;background:var(--bg-card);cursor:pointer;font-family:var(--font-sans);">
                <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.6" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><rect x="3" y="3" width="7" height="7" rx="1"/><rect x="14" y="3" width="7" height="7" rx="1"/><rect x="3" y="14" width="7" height="7" rx="1"/><path d="M14 14h3v3h-3z"/><path d="M20 14v7h-7"/><path d="M14 20h3"/></svg>
                <span>Mobile</span>
            </button>
            <a class="fe-login-link" href="${pageContext.request.contextPath}/login"><fmt:message key="nav.login"/></a>
            <div class="fe-lang" aria-label="Langue">
                <a href="?lang=fr" class="${empty sessionScope.userLocale or sessionScope.userLocale eq 'fr' ? 'active' : ''}">FR</a>
                <a href="?lang=en" class="${sessionScope.userLocale eq 'en' ? 'active' : ''}">EN</a>
            </div>
        </div>
    </nav>
</div>
<main class="fe-main">
    <jsp:doBody/>
</main>
<footer class="fe-footer">
    <span>FoodExpress &copy; 2026 &mdash; ENSAM Mekn&egrave;s / UPF</span>
    <span class="fe-mono">Mekn&egrave;s &bull; Neon Postgres &bull; Clerk</span>
</footer>

<div id="fe-mobile-qr-backdrop" hidden style="position:fixed;inset:0;z-index:80;background:rgba(28,25,23,0.48);backdrop-filter:blur(3px);display:none;align-items:center;justify-content:center;padding:16px;">
    <div class="fe-card" role="dialog" aria-modal="true" aria-labelledby="fe-mobile-qr-title" style="max-width:420px;width:100%;padding:24px;position:relative;box-shadow:var(--shadow-md);">
        <button type="button" id="fe-close-mobile-qr" aria-label="Fermer" style="position:absolute;top:14px;right:14px;width:32px;height:32px;border-radius:var(--radius-sm);border:1px solid var(--hairline);background:var(--bg-page);cursor:pointer;font-size:16px;color:var(--text-secondary);">&times;</button>
        <h2 id="fe-mobile-qr-title" style="font-size:20px;font-weight:500;margin:0 0 6px;">Voir FoodExpress sur t&eacute;l&eacute;phone</h2>
        <p style="margin:0 0 16px;font-size:13px;color:var(--text-secondary);line-height:1.5;">Scannez ce QR code avec votre t&eacute;l&eacute;phone (m&ecirc;me Wi-Fi) pour naviguer sur le site et cr&eacute;er votre compte directement.</p>
        <div style="display:flex;justify-content:center;padding:16px;background:#fff;border:1px solid var(--hairline);border-radius:var(--radius-md);margin-bottom:14px;">
            <div id="fe-global-qr-box"></div>
        </div>
        <div style="display:flex;flex-direction:column;gap:8px;">
            <label for="fe-lan-base-input" style="font-size:12px;color:var(--text-muted);">Adresse r&eacute;seau du serveur (modifiable si votre IP Wi-Fi change)</label>
            <div style="display:flex;gap:8px;">
                <input id="fe-lan-base-input" class="fe-input" type="url" style="flex:1;height:36px;font-family:var(--font-mono);font-size:12px;"/>
                <button type="button" id="fe-lan-base-save" class="fe-btn fe-btn-secondary" style="height:36px;padding:0 12px;font-size:12px;">OK</button>
            </div>
            <div id="fe-global-qr-url" class="fe-mono" style="font-size:11px;color:var(--text-muted);word-break:break-all;"></div>
        </div>
    </div>
</div>
<script src="${pageContext.request.contextPath}/assets/js/qrcode.min.js"></script>
<script>
    window.FE_PUBLIC_BASE_URL = (() => {
        const saved = localStorage.getItem('fe_public_base_url');
        if (saved) return saved.replace(/\/+$/, '');
        const serverDefault = '<c:out value="${publicBaseUrl}"/>'.trim();
        if (serverDefault) return serverDefault.replace(/\/+$/, '');
        return window.location.origin;
    })();
    window.FE_RENDER_QR = (container, url, size = 180) => {
        if (!container) return;
        container.innerHTML = '';
        if (typeof window.QRCode === 'function') {
            new window.QRCode(container, {
                text: url,
                width: size,
                height: size,
                colorDark: '#1c1917',
                colorLight: '#ffffff',
                correctLevel: window.QRCode.CorrectLevel.M
            });
        } else {
            container.textContent = url;
        }
    };
    (() => {
        const openBtn = document.getElementById('fe-open-mobile-qr');
        const closeBtn = document.getElementById('fe-close-mobile-qr');
        const backdrop = document.getElementById('fe-mobile-qr-backdrop');
        const qrBox = document.getElementById('fe-global-qr-box');
        const urlEl = document.getElementById('fe-global-qr-url');
        const baseInput = document.getElementById('fe-lan-base-input');
        const saveBtn = document.getElementById('fe-lan-base-save');
        if (!openBtn || !backdrop) return;

        const refreshQr = () => {
            const base = window.FE_PUBLIC_BASE_URL;
            const path = window.location.pathname.startsWith('/foodexpress-core')
                ? window.location.pathname + window.location.search
                : '/foodexpress-core/index';
            const fullUrl = base + path;
            baseInput.value = base;
            urlEl.textContent = fullUrl;
            window.FE_RENDER_QR(qrBox, fullUrl, 184);
        };
        openBtn.addEventListener('click', () => {
            refreshQr();
            backdrop.hidden = false;
            backdrop.style.display = 'flex';
        });
        const close = () => {
            backdrop.hidden = true;
            backdrop.style.display = 'none';
        };
        closeBtn.addEventListener('click', close);
        backdrop.addEventListener('click', (e) => { if (e.target === backdrop) close(); });
        saveBtn.addEventListener('click', () => {
            const val = (baseInput.value || '').trim().replace(/\/+$/, '');
            if (!val) return;
            localStorage.setItem('fe_public_base_url', val);
            window.FE_PUBLIC_BASE_URL = val;
            refreshQr();
        });
    })();
</script>
</body>
</html>
