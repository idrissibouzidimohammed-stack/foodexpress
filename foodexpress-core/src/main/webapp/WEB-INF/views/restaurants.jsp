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
            margin-bottom: 20px;
        }
        .fe-page-title {
            font-size: 32px;
            font-weight: 500;
            letter-spacing: -0.02em;
            line-height: 1.15;
            margin: 0;
        }
        .fe-tools-bar {
            display: flex;
            flex-direction: column;
            gap: 12px;
            padding: 16px;
            margin-bottom: 24px;
        }
        .fe-filter-row {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 12px;
        }
        .fe-filter-row .fe-input { flex: 1; min-width: 220px; }
        .fe-filter-row .fe-select { min-width: 180px; }
        .fe-chips-row {
            display: flex;
            flex-wrap: wrap;
            align-items: center;
            gap: 8px;
        }
        .fe-chip {
            height: 32px;
            padding: 0 12px;
            border-radius: var(--radius-sm);
            border: 1px solid var(--hairline);
            background: var(--bg-page);
            color: var(--text-secondary);
            font-family: var(--font-sans);
            font-size: 13px;
            font-weight: 500;
            cursor: pointer;
            transition: background-color 150ms var(--ease), color 150ms var(--ease), border-color 150ms var(--ease);
        }
        .fe-chip:hover { background: var(--bg-raised); color: var(--text-primary); }
        .fe-chip.active {
            background: var(--text-primary);
            color: var(--bg-card);
            border-color: var(--text-primary);
        }
        .fe-resto-grid {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 16px;
        }
        .fe-resto-card {
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            padding: 12px;
            gap: 12px;
            transition: border-color 150ms var(--ease), box-shadow 150ms var(--ease);
        }
        .fe-resto-card:hover {
            border-color: var(--hairline-strong);
            box-shadow: var(--shadow-md);
        }
        .fe-resto-thumb-wrap {
            position: relative;
            border-radius: var(--radius-md);
            overflow: hidden;
            aspect-ratio: 16 / 9;
            background: var(--bg-raised);
        }
        .fe-resto-thumb {
            width: 100%;
            height: 100%;
            object-fit: cover;
            display: block;
            transition: transform 350ms var(--ease);
        }
        .fe-resto-card:hover .fe-resto-thumb { transform: scale(1.03); }
        .fe-resto-rating-float {
            position: absolute;
            top: 8px;
            right: 8px;
            font-family: var(--font-mono);
            font-variant-numeric: tabular-nums;
            font-size: 12px;
            font-weight: 500;
            color: var(--text-primary);
            background: rgba(253, 251, 247, 0.94);
            border: 1px solid var(--hairline);
            padding: 3px 8px;
            border-radius: var(--radius-sm);
        }
        .fe-resto-body { padding: 0 4px; }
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
        .fe-resto-foot {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 10px 4px 2px;
            border-top: 1px solid var(--hairline);
            font-size: 12px;
            color: var(--text-muted);
        }
        @media (max-width: 1024px) { .fe-resto-grid { grid-template-columns: repeat(2, 1fr); } }
        @media (max-width: 640px) {
            .fe-resto-grid { grid-template-columns: 1fr; }
            .fe-filter-row .fe-select, .fe-filter-row .fe-input { width: 100%; }
        }
    </style>

    <div class="fe-page-head">
        <div>
            <h1 class="fe-page-title"><fmt:message key="nav.restaurants"/></h1>
            <p style="margin:6px 0 0;color:var(--text-secondary);font-size:14px;">
                <span id="resto-count" class="fe-mono"><c:out value="${result.totalElements()}"/></span> etablissements disponibles a Meknes
            </p>
        </div>
    </div>

    <div class="fe-card fe-tools-bar">
        <form class="fe-filter-row" method="get" action="${pageContext.request.contextPath}/restaurants">
            <input class="fe-input" type="search" id="resto-search" placeholder="Rechercher par nom, cuisine ou zone"/>
            <select class="fe-select" name="zone" aria-label="Zone de livraison">
                <option value=""><fmt:message key="search.allZones"/></option>
                <c:forEach items="${zones}" var="z">
                    <option value="<c:out value='${z.code}'/>" ${param.zone eq z.code ? 'selected' : ''}>
                        <c:out value="${z.name}"/>
                    </option>
                </c:forEach>
            </select>
            <select class="fe-select" id="resto-sort" aria-label="Trier par">
                <option value="rating">Trier : Mieux notes</option>
                <option value="prep">Trier : Preparation rapide</option>
                <option value="cap">Trier : Capacite creneau</option>
            </select>
            <button type="submit" class="fe-btn fe-btn-primary"><fmt:message key="search.filter"/></button>
        </form>
        <div class="fe-chips-row" role="group" aria-label="Filtrer par cuisine">
            <button type="button" class="fe-chip active" data-cuisine="">Toutes</button>
            <c:forEach items="${cuisines}" var="cui">
                <button type="button" class="fe-chip" data-cuisine="<c:out value='${cui.name}'/>">
                    <c:out value="${cui.name}"/>
                </button>
            </c:forEach>
        </div>
    </div>

    <div class="fe-resto-grid" id="resto-grid">
        <c:forEach items="${result.content()}" var="r">
            <c:set var="imgFile" value="cuisine-marocaine.jpg"/>
            <c:choose>
                <c:when test="${r.cuisine() eq 'Italienne'}"><c:set var="imgFile" value="cuisine-italienne.jpg"/></c:when>
                <c:when test="${r.cuisine() eq 'Japonaise'}"><c:set var="imgFile" value="cuisine-japonaise.jpg"/></c:when>
                <c:when test="${r.cuisine() eq 'Burgers'}"><c:set var="imgFile" value="cuisine-burgers.jpg"/></c:when>
                <c:when test="${r.cuisine() eq 'Libanaise'}"><c:set var="imgFile" value="cuisine-libanaise.jpg"/></c:when>
                <c:when test="${r.cuisine() eq 'Patisserie'}"><c:set var="imgFile" value="cuisine-patisserie.jpg"/></c:when>
            </c:choose>
            <article class="fe-card fe-resto-card"
                     data-name="<c:out value='${r.name()}'/>"
                     data-cuisine="<c:out value='${r.cuisine()}'/>"
                     data-zone="<c:out value='${r.zoneCode()}'/>"
                     data-rating="<c:out value='${r.rating()}'/>"
                     data-prep="<c:out value='${r.avgPrepMinutes()}'/>"
                     data-cap="<c:out value='${r.capacityPerSlot()}'/>">
                <div class="fe-resto-thumb-wrap">
                    <img class="fe-resto-thumb"
                         src="${pageContext.request.contextPath}/assets/cuisines/${imgFile}"
                         alt="<c:out value='${r.cuisine()}'/> — <c:out value='${r.name()}'/>"
                         loading="lazy"/>
                    <span class="fe-resto-rating-float"><c:out value="${r.rating()}"/> / 5</span>
                </div>
                <div class="fe-resto-body">
                    <h2 class="fe-resto-name"><c:out value="${r.name()}"/></h2>
                    <p class="fe-resto-meta">
                        <c:out value="${r.cuisine()}"/> &bull; <span class="fe-mono"><c:out value="${r.zoneCode()}"/></span>
                    </p>
                </div>
                <div class="fe-resto-foot">
                    <span class="fe-mono">Prep <c:out value="${r.avgPrepMinutes()}"/> min &bull; Cap <c:out value="${r.capacityPerSlot()}"/>/creneau</span>
                    <fe:statusBadge status="${r.plan()}"/>
                </div>
                <button type="button"
                        class="fe-btn fe-btn-primary fe-order-btn"
                        data-id="<c:out value='${r.id()}'/>"
                        data-name="<c:out value='${r.name()}'/>"
                        data-cuisine="<c:out value='${r.cuisine()}'/>"
                        style="width:100%;height:38px;font-size:13px;">
                    Commander
                </button>
            </article>
        </c:forEach>
    </div>

    <div id="fe-guest-order-backdrop" hidden style="position:fixed;inset:0;z-index:85;background:rgba(28,25,23,0.48);backdrop-filter:blur(3px);display:none;align-items:center;justify-content:center;padding:16px;">
        <div class="fe-card" role="dialog" aria-modal="true" aria-labelledby="fe-guest-order-title" style="max-width:480px;width:100%;padding:24px;position:relative;box-shadow:var(--shadow-md);">
            <button type="button" id="fe-close-guest-order" aria-label="Fermer" style="position:absolute;top:14px;right:14px;width:32px;height:32px;border-radius:var(--radius-sm);border:1px solid var(--hairline);background:var(--bg-page);cursor:pointer;font-size:16px;color:var(--text-secondary);">&times;</button>
            <span class="fe-badge" style="margin-bottom:10px;">Premiere commande</span>
            <h2 id="fe-guest-order-title" style="font-size:20px;font-weight:500;margin:0 0 6px;">Creez votre compte en 10 secondes</h2>
            <p id="fe-guest-order-sub" style="margin:0 0 16px;font-size:14px;color:var(--text-secondary);line-height:1.5;">
                Pour commander chez <strong id="fe-guest-resto-name"></strong>, scannez ce QR code avec votre telephone pour creer votre compte directement et voir le site sur mobile.
            </p>
            <div style="display:flex;flex-direction:column;align-items:center;padding:16px;background:#fff;border:1px solid var(--hairline);border-radius:var(--radius-md);margin-bottom:14px;">
                <div id="fe-guest-qr-box"></div>
                <div id="fe-guest-qr-caption" class="fe-mono" style="margin-top:10px;font-size:11px;color:var(--text-muted);text-align:center;word-break:break-all;"></div>
            </div>
            <div style="display:flex;flex-wrap:wrap;gap:8px;justify-content:space-between;align-items:center;">
                <button type="button" id="fe-guest-toggle-site-qr" class="fe-btn fe-btn-secondary" style="height:38px;font-size:13px;">Voir le site sur telephone</button>
                <a id="fe-guest-desktop-signup" class="fe-btn fe-btn-primary" href="${pageContext.request.contextPath}/login?mode=signup" style="height:38px;font-size:13px;">Creer un compte ici</a>
            </div>
        </div>
    </div>

    <div id="fe-auth-order-backdrop" hidden style="position:fixed;inset:0;z-index:85;background:rgba(28,25,23,0.48);backdrop-filter:blur(3px);display:none;align-items:center;justify-content:center;padding:16px;">
        <div class="fe-card" role="dialog" aria-modal="true" aria-labelledby="fe-auth-order-title" style="max-width:480px;width:100%;padding:24px;position:relative;box-shadow:var(--shadow-md);">
            <button type="button" id="fe-close-auth-order" aria-label="Fermer" style="position:absolute;top:14px;right:14px;width:32px;height:32px;border-radius:var(--radius-sm);border:1px solid var(--hairline);background:var(--bg-page);cursor:pointer;font-size:16px;color:var(--text-secondary);">&times;</button>
            <h2 id="fe-auth-order-title" style="font-size:20px;font-weight:500;margin:0 0 4px;">Passer une commande</h2>
            <p id="fe-auth-resto-name" style="margin:0 0 16px;font-size:14px;color:var(--text-secondary);"></p>
            <form id="fe-auth-order-form" style="display:flex;flex-direction:column;gap:12px;">
                <div>
                    <label for="fe-order-article" style="display:block;font-size:12px;color:var(--text-muted);margin-bottom:4px;">Plat</label>
                    <select id="fe-order-article" class="fe-select" style="width:100%;" required></select>
                </div>
                <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px;">
                    <div>
                        <label for="fe-order-qty" style="display:block;font-size:12px;color:var(--text-muted);margin-bottom:4px;">Quantite</label>
                        <input id="fe-order-qty" class="fe-input" type="number" min="1" max="10" value="1" required style="width:100%;"/>
                    </div>
                    <div>
                        <label for="fe-order-pay" style="display:block;font-size:12px;color:var(--text-muted);margin-bottom:4px;">Paiement</label>
                        <select id="fe-order-pay" class="fe-select" style="width:100%;">
                            <option value="CASH_ON_DELIVERY">Especes a la livraison</option>
                            <option value="CARD">Carte bancaire</option>
                        </select>
                    </div>
                </div>
                <div>
                    <label for="fe-order-street" style="display:block;font-size:12px;color:var(--text-muted);margin-bottom:4px;">Adresse de livraison</label>
                    <input id="fe-order-street" class="fe-input" type="text" placeholder="Ex: Avenue Hassan II, Meknes" required style="width:100%;"/>
                </div>
                <button type="submit" id="fe-order-submit" class="fe-btn fe-btn-primary" style="height:42px;">Confirmer la commande</button>
                <div id="fe-order-feedback" style="font-size:13px;display:none;padding:10px 12px;border-radius:var(--radius-sm);background:var(--bg-raised);"></div>
            </form>
        </div>
    </div>

    <c:if test="${not empty clerkPublishableKey and not empty clerkFrontendApiUrl}">
        <script defer crossorigin="anonymous" src="<c:out value='${clerkFrontendApiUrl}'/>/npm/@clerk/ui@1/dist/ui.browser.js"></script>
        <script defer crossorigin="anonymous" data-clerk-publishable-key="<c:out value='${clerkPublishableKey}'/>" src="<c:out value='${clerkFrontendApiUrl}'/>/npm/@clerk/clerk-js@6/dist/clerk.browser.js"></script>
    </c:if>

    <script>
        (() => {
            const grid = document.getElementById('resto-grid');
            const searchInput = document.getElementById('resto-search');
            const sortSelect = document.getElementById('resto-sort');
            const countEl = document.getElementById('resto-count');
            const chips = document.querySelectorAll('.fe-chip');
            const cards = Array.from(grid.querySelectorAll('.fe-resto-card'));
            let activeCuisine = '';

            const applyFilterAndSort = () => {
                const q = searchInput.value.trim().toLowerCase();
                let visible = 0;
                cards.forEach((card) => {
                    const name = (card.dataset.name || '').toLowerCase();
                    const cuisine = card.dataset.cuisine || '';
                    const zone = (card.dataset.zone || '').toLowerCase();
                    const matchQuery = !q || name.includes(q) || cuisine.toLowerCase().includes(q) || zone.includes(q);
                    const matchCuisine = !activeCuisine || cuisine === activeCuisine;
                    const show = matchQuery && matchCuisine;
                    card.style.display = show ? 'flex' : 'none';
                    if (show) visible++;
                });
                countEl.textContent = visible;

                const mode = sortSelect.value;
                const sorted = [...cards].sort((a, b) => {
                    if (mode === 'prep') return Number(a.dataset.prep) - Number(b.dataset.prep);
                    if (mode === 'cap') return Number(b.dataset.cap) - Number(a.dataset.cap);
                    return Number(b.dataset.rating) - Number(a.dataset.rating);
                });
                sorted.forEach((c) => grid.appendChild(c));
            };

            searchInput.addEventListener('input', applyFilterAndSort);
            sortSelect.addEventListener('change', applyFilterAndSort);
            chips.forEach((chip) => {
                chip.addEventListener('click', () => {
                    chips.forEach((c) => c.classList.remove('active'));
                    chip.classList.add('active');
                    activeCuisine = chip.dataset.cuisine || '';
                    applyFilterAndSort();
                });
            });

            // --- Order + First-time QR Flow ---
            let clerkInstance = null;
            const ensureClerk = async () => {
                if (clerkInstance) return clerkInstance;
                if (!window.Clerk) return null;
                try {
                    if (!window.Clerk.loaded) {
                        await window.Clerk.load({ ui: { ClerkUI: window.__internal_ClerkUICtor } });
                    }
                    clerkInstance = window.Clerk;
                } catch (e) {
                    return null;
                }
                return clerkInstance;
            };

            const guestBackdrop = document.getElementById('fe-guest-order-backdrop');
            const authBackdrop = document.getElementById('fe-auth-order-backdrop');
            const guestRestoName = document.getElementById('fe-guest-resto-name');
            const guestQrBox = document.getElementById('fe-guest-qr-box');
            const guestQrCaption = document.getElementById('fe-guest-qr-caption');
            const guestDesktopBtn = document.getElementById('fe-guest-desktop-signup');
            const guestToggleBtn = document.getElementById('fe-guest-toggle-site-qr');

            const authRestoName = document.getElementById('fe-auth-resto-name');
            const articleSelect = document.getElementById('fe-order-article');
            const orderForm = document.getElementById('fe-auth-order-form');
            const orderFeedback = document.getElementById('fe-order-feedback');
            let currentRestoId = null;
            let showingSiteQr = false;

            const renderGuestQr = (restoId) => {
                const base = window.FE_PUBLIC_BASE_URL || window.location.origin;
                const redirectPath = '/foodexpress-core/restaurants?order=' + encodeURIComponent(restoId);
                const signupUrl = base + '/foodexpress-core/login?mode=signup&redirect=' + encodeURIComponent(redirectPath);
                const siteUrl = base + '/foodexpress-core/restaurants';
                const targetUrl = showingSiteQr ? siteUrl : signupUrl;
                window.FE_RENDER_QR(guestQrBox, targetUrl, 190);
                guestQrCaption.textContent = targetUrl;
                guestToggleBtn.textContent = showingSiteQr ? 'QR : Creer un compte' : 'Voir le site sur telephone';
                guestDesktopBtn.href = '${pageContext.request.contextPath}/login?mode=signup&redirect=' + encodeURIComponent(redirectPath);
            };

            const openOrderModal = async (restoId, restoName, cuisine) => {
                currentRestoId = restoId;
                const clerk = await ensureClerk();
                if (!clerk || !clerk.user) {
                    const isMobileViewport = window.innerWidth <= 820 || window.matchMedia('(pointer: coarse)').matches;
                    const redirectPath = '/foodexpress-core/restaurants?order=' + encodeURIComponent(restoId);
                    if (isMobileViewport) {
                        window.location.href = '${pageContext.request.contextPath}/login?mode=signup&redirect=' + encodeURIComponent(redirectPath);
                        return;
                    }
                    showingSiteQr = false;
                    guestRestoName.textContent = restoName;
                    renderGuestQr(restoId);
                    guestBackdrop.hidden = false;
                    guestBackdrop.style.display = 'flex';
                    return;
                }

                authRestoName.textContent = restoName + ' (' + cuisine + ')';
                orderFeedback.style.display = 'none';
                articleSelect.innerHTML = '<option value="">Chargement des plats...</option>';
                authBackdrop.hidden = false;
                authBackdrop.style.display = 'flex';
                try {
                    const token = await clerk.session.getToken();
                    const res = await fetch('/api/v1/restaurants/' + encodeURIComponent(restoId) + '/articles', {
                        headers: token ? { Authorization: 'Bearer ' + token } : {}
                    });
                    const articles = res.ok ? await res.json() : [];
                    if (!articles.length) {
                        articleSelect.innerHTML = '<option value="">Aucun plat disponible</option>';
                    } else {
                        articleSelect.innerHTML = articles.map((a) =>
                            '<option value="' + a.id + '">' + a.name + ' (' + a.price + ' MAD)</option>'
                        ).join('');
                    }
                } catch (err) {
                    articleSelect.innerHTML = '<option value="">Erreur de chargement</option>';
                }
            };

            document.querySelectorAll('.fe-order-btn').forEach((btn) => {
                btn.addEventListener('click', () => {
                    openOrderModal(btn.dataset.id, btn.dataset.name, btn.dataset.cuisine);
                });
            });

            guestToggleBtn.addEventListener('click', () => {
                showingSiteQr = !showingSiteQr;
                if (currentRestoId) renderGuestQr(currentRestoId);
            });

            const closeModals = () => {
                guestBackdrop.hidden = true;
                guestBackdrop.style.display = 'none';
                authBackdrop.hidden = true;
                authBackdrop.style.display = 'none';
            };
            document.getElementById('fe-close-guest-order').addEventListener('click', closeModals);
            document.getElementById('fe-close-auth-order').addEventListener('click', closeModals);
            guestBackdrop.addEventListener('click', (e) => { if (e.target === guestBackdrop) closeModals(); });
            authBackdrop.addEventListener('click', (e) => { if (e.target === authBackdrop) closeModals(); });

            orderForm.addEventListener('submit', async (e) => {
                e.preventDefault();
                const articleId = Number(articleSelect.value);
                if (!articleId || !clerkInstance?.session) return;
                const submitBtn = document.getElementById('fe-order-submit');
                submitBtn.disabled = true;
                orderFeedback.style.display = 'block';
                orderFeedback.textContent = 'Envoi de la commande...';
                try {
                    const token = await clerkInstance.session.getToken();
                    const payload = {
                        restaurantId: Number(currentRestoId),
                        lines: [{ articleId, quantity: Number(document.getElementById('fe-order-qty').value || 1), note: '' }],
                        paymentMethod: document.getElementById('fe-order-pay').value,
                        street: document.getElementById('fe-order-street').value.trim(),
                        city: 'Meknes'
                    };
                    const res = await fetch('/api/v1/orders', {
                        method: 'POST',
                        headers: {
                            'Content-Type': 'application/json',
                            Authorization: 'Bearer ' + token
                        },
                        body: JSON.stringify(payload)
                    });
                    if (res.ok) {
                        const created = await res.json();
                        orderFeedback.innerHTML = 'Commande confirmee (<strong>#' + (created.id || '') + '</strong>). <a href="${pageContext.request.contextPath}/tracking">Suivre en direct</a>';
                    } else {
                        const txt = await res.text();
                        orderFeedback.textContent = 'Erreur (' + res.status + '): ' + txt.slice(0, 180);
                    }
                } catch (err) {
                    orderFeedback.textContent = 'Erreur reseau: ' + err.message;
                } finally {
                    submitBtn.disabled = false;
                }
            });

            window.addEventListener('load', async () => {
                await ensureClerk();
                const preOrder = new URLSearchParams(window.location.search).get('order');
                if (preOrder) {
                    const btn = document.querySelector('.fe-order-btn[data-id="' + preOrder + '"]');
                    if (btn) openOrderModal(btn.dataset.id, btn.dataset.name, btn.dataset.cuisine);
                }
            });
        })();
    </script>
</fe:layout>
