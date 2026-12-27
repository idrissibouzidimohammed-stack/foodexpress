<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Connexion (Clerk)">
    <div class="card">
        <h2>Authentification Clerk</h2>
        <p id="clerk-status">Chargement de Clerk...</p>
        <div id="user-button" style="margin:12px 0;"></div>
        <div id="sign-in-box"></div>
        <div id="account-panel" style="display:none;margin-top:16px;">
            <p><strong>Utilisateur :</strong> <span id="user-email"></span></p>
            <p><strong>R&ocirc;le :</strong> <span id="user-role">CLIENT</span></p>
            <button type="button" class="btn" id="test-api-btn">Tester API prot&eacute;g&eacute;e (/api/v1/restaurants)</button>
            <pre id="api-result" style="background:#0f172a;color:#e2e8f0;padding:12px;border-radius:8px;overflow:auto;margin-top:12px;display:none;"></pre>
        </div>
    </div>
    <c:if test="${not empty clerkPublishableKey and not empty clerkFrontendApiUrl}">
        <script defer crossorigin="anonymous" src="<c:out value='${clerkFrontendApiUrl}'/>/npm/@clerk/ui@1/dist/ui.browser.js"></script>
        <script
            defer
            crossorigin="anonymous"
            data-clerk-publishable-key="<c:out value='${clerkPublishableKey}'/>"
            src="<c:out value='${clerkFrontendApiUrl}'/>/npm/@clerk/clerk-js@6/dist/clerk.browser.js"
            type="text/javascript"
            id="clerk-js-script">
        </script>
        <script>
            window.addEventListener("load", async () => {
                const statusEl = document.getElementById("clerk-status");
                try {
                    const clerk = window.Clerk;
                    if (!clerk) {
                        statusEl.textContent = "Impossible de charger Clerk JS.";
                        return;
                    }
                    await clerk.load({ ui: { ClerkUI: window.__internal_ClerkUICtor } });
                    if (clerk.user) {
                        statusEl.textContent = "Connect\u00e9 via Clerk.";
                        clerk.mountUserButton(document.getElementById("user-button"), {
                            afterSignOutUrl: window.location.pathname
                        });
                        document.getElementById("account-panel").style.display = "block";
                        document.getElementById("user-email").textContent = clerk.user.primaryEmailAddress?.emailAddress || clerk.user.id;
                        document.getElementById("user-role").textContent = clerk.user.publicMetadata?.role || "CLIENT";
                        document.getElementById("test-api-btn").addEventListener("click", async () => {
                            const out = document.getElementById("api-result");
                            out.style.display = "block";
                            out.textContent = "Appel en cours...";
                            try {
                                const token = await clerk.session.getToken();
                                const res = await fetch("/api/v1/restaurants?size=3", {
                                    headers: { Authorization: "Bearer " + token }
                                });
                                const body = await res.text();
                                out.textContent = "HTTP " + res.status + "\n" + body.slice(0, 1200);
                            } catch (e) {
                                out.textContent = "Erreur: " + e.message;
                            }
                        });
                    } else {
                        statusEl.textContent = "Connecte-toi ou cr\u00e9e un compte FoodExpress avec Clerk :";
                        clerk.mountSignIn(document.getElementById("sign-in-box"), {
                            fallbackRedirectUrl: window.location.pathname,
                            signUpFallbackRedirectUrl: window.location.pathname
                        });
                    }
                } catch (err) {
                    statusEl.textContent = "Erreur Clerk: " + err.message;
                }
            });
        </script>
    </c:if>
    <c:if test="${empty clerkPublishableKey or empty clerkFrontendApiUrl}">
        <script>document.getElementById("clerk-status").textContent = "Variables CLERK_PUBLISHABLE_KEY / CLERK_FRONTEND_API_URL non configur\u00e9es.";</script>
    </c:if>
</fe:layout>
