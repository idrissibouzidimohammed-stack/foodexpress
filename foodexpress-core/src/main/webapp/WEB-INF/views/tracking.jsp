<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Suivi en direct">
    <div class="card">
        <h2>Suivi en direct &amp; Chat client-livreur (F-28 / F-29)</h2>
        <p>Statut WebSocket : <strong id="wsStatus">Connexion...</strong></p>
        <div id="feed" style="height:200px;overflow:auto;border:1px solid #cbd5e1;padding:10px;border-radius:6px;margin-bottom:10px;"></div>
        <input type="text" id="chatInput" placeholder="Message au livreur..." style="width:75%;padding:8px;"/>
        <button class="btn" type="button" onclick="sendMsg()">Envoyer</button>
    </div>
    <script>
        const proto = location.protocol === 'https:' ? 'wss://' : 'ws://';
        const ws = new WebSocket(proto + location.host + '${pageContext.request.contextPath}/ws/tracking/1');
        ws.onopen = () => document.getElementById('wsStatus').textContent = 'Connecte';
        ws.onmessage = (e) => {
            const p = document.createElement('p');
            p.textContent = e.data;
            document.getElementById('feed').appendChild(p);
        };
        function sendMsg() {
            const input = document.getElementById('chatInput');
            if (input.value.trim()) { ws.send(input.value); input.value = ''; }
        }
    </script>
</fe:layout>
