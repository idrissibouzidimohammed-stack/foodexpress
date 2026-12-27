package ma.ensam.foodexpress.core.web;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import ma.ensam.foodexpress.contracts.constants.MessagingConstants;
import ma.ensam.foodexpress.core.security.RequestContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;

import java.io.IOException;
import java.util.UUID;

/**
 * Filter 3/3 (D-14 & RM-08): Propagates correlation ID, captures actor/IP for audit,
 * and emits structured JSON logs.
 */
@WebFilter("/*")
public class CorrelationLoggingFilter implements Filter {
    private static final Logger LOG = LoggerFactory.getLogger(CorrelationLoggingFilter.class);

    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain)
            throws IOException, ServletException {
        if (req instanceof HttpServletRequest http && res instanceof HttpServletResponse resp) {
            String corrId = http.getHeader(MessagingConstants.HEADER_CORRELATION_ID);
            if (corrId == null || corrId.isBlank()) corrId = UUID.randomUUID().toString();
            String email = http.getHeader("X-User-Email") != null ? http.getHeader("X-User-Email") : "anonymous";
            String role = http.getHeader(MessagingConstants.HEADER_USER_ROLE);
            if (role == null || role.isBlank()) role = "ANONYMOUS";
            String ip = http.getHeader("X-Forwarded-For");
            if (ip == null || ip.isBlank()) ip = http.getRemoteAddr();

            MDC.put("correlationId", corrId);
            resp.setHeader(MessagingConstants.HEADER_CORRELATION_ID, corrId);
            RequestContextHolder.set(new RequestContextHolder.RequestContext(email, role, ip, corrId));
            long start = System.currentTimeMillis();
            try {
                chain.doFilter(req, res);
            } finally {
                long ms = System.currentTimeMillis() - start;
                LOG.info("{\"service\":\"foodexpress-core\",\"correlationId\":\"{}\",\"method\":\"{}\",\"uri\":\"{}\",\"status\":{},\"durationMs\":{}}",
                        corrId, http.getMethod(), http.getRequestURI(), resp.getStatus(), ms);
                RequestContextHolder.clear();
                MDC.remove("correlationId");
            }
        } else {
            chain.doFilter(req, res);
        }
    }
}
