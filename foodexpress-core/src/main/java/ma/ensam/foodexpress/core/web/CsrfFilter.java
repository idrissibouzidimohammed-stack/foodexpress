package ma.ensam.foodexpress.core.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Set;

/**
 * S-09: Synchronizer Token Pattern CSRF protection on state-changing MVC form requests.
 */
@WebFilter("/*")
public class CsrfFilter implements Filter {
    public static final String SESSION_TOKEN = "CSRF_TOKEN";
    private static final SecureRandom RNG = new SecureRandom();
    private static final Set<String> SAFE_METHODS = Set.of("GET", "HEAD", "OPTIONS", "TRACE");

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        if (req instanceof HttpServletRequest http && res instanceof HttpServletResponse resp) {
            // Skip stateless Bearer JWT REST API calls
            if (http.getRequestURI().contains("/api/v1/")) {
                chain.doFilter(req, res);
                return;
            }
            HttpSession session = http.getSession(true);
            String token = (String) session.getAttribute(SESSION_TOKEN);
            if (token == null) {
                byte[] bytes = new byte[32];
                RNG.nextBytes(bytes);
                token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
                session.setAttribute(SESSION_TOKEN, token);
            }
            http.setAttribute("csrfToken", token);

            if (!SAFE_METHODS.contains(http.getMethod().toUpperCase())) {
                String submitted = http.getParameter("_csrf");
                if (submitted == null) submitted = http.getHeader("X-CSRF-Token");
                if (submitted == null || !token.equals(submitted)) {
                    resp.sendError(HttpServletResponse.SC_FORBIDDEN, "S-09: Jeton CSRF invalide ou manquant");
                    return;
                }
            }
        }
        chain.doFilter(req, res);
    }
}
