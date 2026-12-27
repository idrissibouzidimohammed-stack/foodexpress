package ma.ensam.foodexpress.core.security;

import jakarta.inject.Inject;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import ma.ensam.foodexpress.core.ejb.AuditServiceBean;

import java.lang.reflect.Method;

/**
 * RM-08 / S-17: @AroundInvoke interceptor writing immutable audit records in a REQUIRES_NEW tx.
 */
@Audited
@Interceptor
public class AuditInterceptor {

    @Inject
    private AuditServiceBean auditService;

    @AroundInvoke
    public Object auditCall(InvocationContext ctx) throws Exception {
        Method method = ctx.getMethod();
        Audited ann = method.getAnnotation(Audited.class);
        if (ann == null) {
            ann = method.getDeclaringClass().getAnnotation(Audited.class);
        }
        String action = (ann != null && !ann.action().isBlank()) ? ann.action() : method.getName();
        String entity = (ann != null && !ann.entity().isBlank()) ? ann.entity() : method.getDeclaringClass().getSimpleName();
        String entityId = ctx.getParameters().length > 0 && ctx.getParameters()[0] != null
                ? String.valueOf(ctx.getParameters()[0])
                : null;

        Object result = ctx.proceed();

        RequestContextHolder.RequestContext rc = RequestContextHolder.get()
                .orElse(new RequestContextHolder.RequestContext("system", "SYSTEM", "127.0.0.1", "n/a"));
        auditService.record(rc.email(), rc.role(), action, entity, entityId, rc.ipAddress(),
                "corrId=" + rc.correlationId() + ", method=" + method.getName());
        return result;
    }
}
