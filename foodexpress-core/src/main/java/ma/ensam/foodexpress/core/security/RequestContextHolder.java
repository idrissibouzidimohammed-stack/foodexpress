package ma.ensam.foodexpress.core.security;

import java.util.Optional;

/**
 * Thread-local request context propagated by filters for audit logging (RM-08) and correlation ID (D-14).
 */
public final class RequestContextHolder {
    private static final ThreadLocal<RequestContext> HOLDER = new ThreadLocal<>();

    public record RequestContext(String email, String role, String ipAddress, String correlationId) {}

    public static void set(RequestContext ctx) { HOLDER.set(ctx); }
    public static Optional<RequestContext> get() { return Optional.ofNullable(HOLDER.get()); }
    public static void clear() { HOLDER.remove(); }

    private RequestContextHolder() {}
}
