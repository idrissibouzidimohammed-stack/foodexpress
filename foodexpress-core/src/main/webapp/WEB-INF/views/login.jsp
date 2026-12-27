<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fe" tagdir="/WEB-INF/tags" %>
<fe:layout title="Connexion">
    <style>
        .fe-auth-wrap {
            max-width: 920px;
            margin: 24px auto 0;
        }
        .fe-auth-grid {
            display: grid;
            grid-template-columns: 1.25fr 0.85fr;
            gap: 20px;
            align-items: start;
        }
        .fe-qr-side {
            text-align: center;
        }
        .fe-qr-frame {
            display: inline-flex;
            justify-content: center;
            align-items: center;
            padding: 16px;
            background: #fff;
            border: 1px solid var(--hairline);
            border-radius: var(--radius-md);
            margin: 12px 0;
        }
        @media (max-width: 820px) {
            .fe-auth-grid {
                grid-template-columns: 1fr;
            }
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
        <div class="fe-auth-grid">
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

            <aside class="fe-card fe-qr-side" aria-label="QR Code mobile">
                <span class="fe-badge" style="margin-bottom:10px;">Acces telephone</span>
                <h2 style="font-size:18px;font-weight:500;margin:0 0 6px;">Scanner avec votre telephone</h2>
                <p id="fe-login-qr-desc" style="color:var(--text-secondary);font-size:13px;line-height:1.5;margin:0;">
                    Scannez ce QR code pour creer votre compte directement sur votre telephone ou consulter le site sur mobile.
                </p>
                <div class="fe-qr-frame">
                    <div id="fe-login-qr-box"></div>
                </div>
                <div id="fe-login-qr-url" class="fe-mono" style="font-size:11px;color:var(--text-muted);word-break:break-all;margin-bottom:12px;"></div>
                <div style="display:flex;flex-direction:column;gap:8px;">
                    <button type="button" id="fe-login-qr-toggle" class="fe-btn fe-btn-secondary" style="height:36px;font-size:12px;">Voir le site sur telephone</button>
                </div>
            </aside>
        </div>
    </div>

    <script>
        window.addEventListener("DOMContentLoaded", () => {
            const qrBox = document.getElementById("fe-login-qr-box");
            const qrUrlEl = document.getElementById("fe-login-qr-url");
            const qrToggleBtn = document.getElementById("fe-login-qr-toggle");
            const qrDesc = document.getElementById("fe-login-qr-desc");
            if (!qrBox || !window.FE_RENDER_QR) return;

            const params = new URLSearchParams(window.location.search);
            const rawRedirect = params.get("redirect") || "";
            let showSite = false;

            const renderLoginQr = () => {
                const base = window.FE_PUBLIC_BASE_URL || window.location.origin;
                const signupUrl = base + "/foodexpress-core/login?mode=signup"
                    + (rawRedirect ? "&redirect=" + encodeURIComponent(rawRedirect) : "");
                const siteUrl = base + "/foodexpress-core/index";
                const targetUrl = showSite ? siteUrl : signupUrl;
                window.FE_RENDER_QR(qrBox, targetUrl, 196);
                qrUrlEl.textContent = targetUrl;
                qrToggleBtn.textContent = showSite ? "QR : Creer un compte" : "Voir le site sur telephone";
                qrDesc.textContent = showSite
                    ? "Scannez ce QR code pour naviguer sur FoodExpress depuis votre telephone."
                    : "Scannez ce QR code pour creer votre compte directement sur votre telephone ou consulter le site sur mobile.";
            };

            qrToggleBtn.addEventListener("click", () => {
                showSite = !showSite;
                renderLoginQr();
            });
            renderLoginQr();
        });
    </script>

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
                const params = new URLSearchParams(window.location.search);
                const mode = params.get("mode");
                const rawRedirect = params.get("redirect") || "";
                const safeRedirect = rawRedirect.startsWith("/foodexpress-core/")
                    ? rawRedirect
                    : window.location.pathname;
                const clerkHostedSignUp = "<c:out value='${clerkFrontendApiUrl}'/>/sign-up";

                const mountAuthForm = (clerk) => {
                    const box = document.getElementById("sign-in-box");
                    box.innerHTML = "";
                    if (mode === "signup") {
                        statusEl.textContent = "Creez votre compte FoodExpress pour passer commande :";
                        clerk.mountSignUp(box, {
                            fallbackRedirectUrl: safeRedirect,
                            signInFallbackRedirectUrl: safeRedirect
                        });
                    } else {
                        statusEl.textContent = "Connectez-vous ou creez un compte FoodExpress :";
                        clerk.mountSignIn(box, {
                            fallbackRedirectUrl: safeRedirect,
                            signUpFallbackRedirectUrl: safeRedirect
                        });
                    }
                };

                try {
                    const clerk = window.Clerk;
                    if (!clerk) {
                        statusEl.innerHTML = "Impossible de charger Clerk JS sur cet appareil. <a class='fe-btn fe-btn-primary' style='margin-top:10px;' href='" + clerkHostedSignUp + "'>Creer un compte via Clerk</a>";
                        return;
                    }
                    await clerk.load({ ui: { ClerkUI: window.__internal_ClerkUICtor } });
                    if (clerk.user) {
                        if (rawRedirect && safeRedirect !== window.location.pathname) {
                            window.location.replace(safeRedirect);
                            return;
                        }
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
                            mountAuthForm(clerk);
                        });
                    } else {
                        mountAuthForm(clerk);
                    }
                } catch (err) {
                    statusEl.innerHTML = "Erreur Clerk (" + err.message + "). <a class='fe-btn fe-btn-primary' style='margin-top:10px;' href='" + clerkHostedSignUp + "'>Ouvrir le formulaire Clerk</a>";
                }
            });
        </script>
    </c:if>
    <c:if test="${empty clerkPublishableKey or empty clerkFrontendApiUrl}">
        <script>document.getElementById("clerk-status").textContent = "Variables CLERK_PUBLISHABLE_KEY / CLERK_FRONTEND_API_URL non configurees.";</script>
    </c:if>
</fe:layout>
