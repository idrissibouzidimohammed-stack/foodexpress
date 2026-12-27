<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Connexion">
    <style>
        .fe-auth-wrap {
            max-width: 520px;
            margin: 24px auto 0;
        }
        .fe-auth-head {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 16px;
        }
        .fe-session-box {
            margin-top: 16px;
            padding-top: 16px;
            border-top: 1px solid var(--hairline);
            display: none;
        }
        .fe-session-row {
            display: flex;
            justify-content: space-between;
            align-items: center;
            padding: 8px 0;
            font-size: 14px;
        }
        .fe-api-pre {
            background: #1c1a18;
            color: #efe9de;
            padding: 16px;
            border-radius: var(--radius-md);
            font-family: var(--font-mono);
            font-size: 12px;
            line-height: 1.5;
            overflow: auto;
            margin-top: 12px;
            display: none;
        }
    </style>

    <div class="fe-auth-wrap">
        <div class="fe-card">
            <div class="fe-auth-head">
                <h1 style="font-size:22px;font-weight:500;margin:0;">Connexion FoodExpress</h1>
                <div id="user-button"></div>
            </div>
            <p id="clerk-status" style="color:var(--text-secondary);font-size:14px;margin:0 0 16px;">Chargement de Clerk</p>
            <div id="sign-in-box"></div>
            <div id="account-panel" class="fe-session-box">
                <div class="fe-session-row">
                    <span style="color:var(--text-muted);">Utilisateur</span>
                    <span id="user-email" class="fe-mono" style="font-size:13px;"></span>
                </div>
                <div class="fe-session-row">
                    <span style="color:var(--text-muted);">Role</span>
                    <span id="user-role" class="fe-badge">CLIENT</span>
                </div>
                <div style="margin-top:16px;display:flex;flex-wrap:wrap;gap:8px;">
                    <button type="button" class="fe-btn fe-btn-primary" id="test-api-btn">Tester API protegee (/api/v1/restaurants)</button>
                    <button type="button" class="fe-btn fe-btn-secondary" id="switch-account-btn">Se deconnecter / Formulaire Clerk</button>
                </div>
                <pre id="api-result" class="fe-api-pre"></pre>
            </div>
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
                        statusEl.textContent = "Session active via Clerk.";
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
                        document.getElementById("switch-account-btn").addEventListener("click", async () => {
                            await clerk.signOut();
                            document.getElementById("account-panel").style.display = "none";
                            document.getElementById("user-button").innerHTML = "";
                            statusEl.textContent = "Connectez-vous ou creez un compte FoodExpress :";
                            clerk.mountSignIn(document.getElementById("sign-in-box"), {
                                fallbackRedirectUrl: window.location.pathname,
                                signUpFallbackRedirectUrl: window.location.pathname
                            });
                        });
                    } else {
                        statusEl.textContent = "Connectez-vous ou creez un compte FoodExpress :";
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
        <script>document.getElementById("clerk-status").textContent = "Variables CLERK_PUBLISHABLE_KEY / CLERK_FRONTEND_API_URL non configurees.";</script>
    </c:if>
</fe:layout>
