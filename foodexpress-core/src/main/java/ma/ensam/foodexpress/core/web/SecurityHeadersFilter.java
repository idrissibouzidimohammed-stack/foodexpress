package ma.ensam.foodexpress.core.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * S-12: Adds mandatory HTTP security headers on every response.
 */
@WebFilter("/*")
public class SecurityHeadersFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        if (res instanceof HttpServletResponse http) {
            http.setHeader("Content-Security-Policy",
                    "default-src 'self'; "
                            + "script-src 'self' 'unsafe-inline' 'unsafe-eval' https://cdn.jsdelivr.net https://*.clerk.accounts.dev https://*.clerk.com https://challenges.cloudflare.com; "
                            + "connect-src 'self' ws: wss: https://*.clerk.accounts.dev https://*.clerk.com https://clerk-telemetry.com https://*.protect.clerk.com:*; "
                            + "img-src 'self' data: https://img.clerk.com https://*.clerk.com; "
                            + "font-src 'self' https://fonts.gstatic.com data:; "
                            + "worker-src 'self' blob:; "
                            + "frame-src 'self' https://*.clerk.accounts.dev https://challenges.cloudflare.com; "
                            + "style-src 'self' 'unsafe-inline' https://fonts.googleapis.com;");
            http.setHeader("X-Content-Type-Options", "nosniff");
            http.setHeader("X-Frame-Options", "DENY");
            http.setHeader("Strict-Transport-Security", "max-age=31536000; includeSubDomains");
            http.setHeader("Referrer-Policy", "strict-origin-when-cross-origin");
        }
        chain.doFilter(req, res);
    }
}
