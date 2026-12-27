<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Suivi en direct">
    <style>
        .fe-track-grid {
            display: grid;
            grid-template-columns: 1fr 1.2fr;
            gap: 16px;
            align-items: start;
        }
        .fe-ws-pill {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 4px 10px;
            border-radius: var(--radius-sm);
            background: var(--bg-raised);
            border: 1px solid var(--hairline);
            font-family: var(--font-mono);
            font-size: 12px;
            color: var(--text-secondary);
        }
        .fe-ws-dot { width: 7px; height: 7px; border-radius: 999px; background: var(--text-muted); }
        .fe-timeline {
            list-style: none;
            padding: 0;
            margin: 20px 0 0;
            display: flex;
            flex-direction: column;
            gap: 12px;
        }
        .fe-timeline li {
            display: flex;
            align-items: center;
            gap: 12px;
            font-size: 14px;
            color: var(--text-secondary);
        }
        .fe-timeline li.done { color: var(--text-primary); font-weight: 500; }
        .fe-step-dot {
            width: 10px;
            height: 10px;
            border-radius: 999px;
            border: 1.5px solid var(--text-muted);
            flex-shrink: 0;
        }
        .fe-timeline li.done .fe-step-dot {
            background: var(--accent);
            border-color: var(--accent);
        }
        .fe-chat-feed {
            height: 280px;
            overflow-y: auto;
            background: var(--bg-page);
            border: 1px solid var(--hairline);
            border-radius: var(--radius-md);
            padding: 16px;
            margin-bottom: 12px;
            display: flex;
            flex-direction: column;
            gap: 8px;
        }
        .fe-chat-msg {
            background: var(--bg-card);
            border: 1px solid var(--hairline);
            border-radius: var(--radius-md);
            padding: 8px 12px;
            font-size: 14px;
            margin: 0;
        }
        .fe-chat-form {
            display: flex;
            gap: 8px;
        }
        .fe-chat-form .fe-input { flex: 1; }
        @media (max-width: 820px) { .fe-track-grid { grid-template-columns: 1fr; } }
    </style>

    <div class="fe-track-grid">
        <section class="fe-card">
            <div style="display:flex;justify-content:space-between;align-items:center;gap:12px;margin-bottom:16px;">
                <h1 style="font-size:22px;font-weight:500;margin:0;"><fmt:message key="nav.tracking"/></h1>
                <span class="fe-ws-pill">
                    <span class="fe-ws-dot" id="wsDot"></span>
                    <span id="wsStatus">Connexion</span>
                </span>
            </div>
            <div style="display:flex;align-items:center;justify-content:space-between;padding:12px 14px;border-radius:8px;background:var(--bg-raised);font-size:13px;">
                <span>Restaurant</span>
                <span class="fe-route-sig" aria-hidden="true"><span class="dot"></span><span class="line"></span><span class="end"></span></span>
                <span>Client (Meknes)</span>
            </div>
            <ul class="fe-timeline">
                <li class="done"><span class="fe-step-dot"></span><span>Commande recue</span></li>
                <li class="done"><span class="fe-step-dot"></span><span>En preparation en cuisine</span></li>
                <li><span class="fe-step-dot"></span><span>En cours de livraison</span></li>
                <li><span class="fe-step-dot"></span><span>Livree</span></li>
            </ul>
        </section>

        <section class="fe-card">
            <h2 style="font-size:16px;font-weight:500;margin:0 0 12px;">Chat client-livreur (F-28 / F-29)</h2>
            <div id="feed" class="fe-chat-feed"></div>
            <div class="fe-chat-form">
                <input class="fe-input" type="text" id="chatInput" placeholder="Message au livreur"/>
                <button class="fe-btn fe-btn-primary" type="button" onclick="sendMsg()">Envoyer</button>
            </div>
        </section>
    </div>

    <script>
        const proto = location.protocol === 'https:' ? 'wss://' : 'ws://';
        const ws = new WebSocket(proto + location.host + '${pageContext.request.contextPath}/ws/tracking/1');
        ws.onopen = () => {
            document.getElementById('wsStatus').textContent = 'Connecte';
            document.getElementById('wsDot').style.background = '#16a34a';
        };
        ws.onclose = () => {
            document.getElementById('wsStatus').textContent = 'Hors ligne';
            document.getElementById('wsDot').style.background = '#dc2626';
        };
        ws.onmessage = (e) => {
            const p = document.createElement('p');
            p.className = 'fe-chat-msg';
            p.textContent = e.data;
            const feed = document.getElementById('feed');
            feed.appendChild(p);
            feed.scrollTop = feed.scrollHeight;
        };
        function sendMsg() {
            const input = document.getElementById('chatInput');
            if (input.value.trim()) { ws.send(input.value); input.value = ''; }
        }
        document.getElementById('chatInput').addEventListener('keydown', (e) => {
            if (e.key === 'Enter') sendMsg();
        });
    </script>
</fe:layout>
