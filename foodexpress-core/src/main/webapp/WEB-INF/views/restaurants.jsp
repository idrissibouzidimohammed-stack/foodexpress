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
            </article>
        </c:forEach>
    </div>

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
        })();
    </script>
</fe:layout>
