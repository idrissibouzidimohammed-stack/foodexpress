package ma.ensam.foodexpress.core.security;

import jakarta.annotation.Priority;
import jakarta.annotation.security.DenyAll;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import ma.ensam.foodexpress.contracts.dto.ApiErrorDto;

import java.lang.reflect.Method;
import java.time.Instant;
import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Enforces @RolesAllowed / @DenyAll / @PermitAll on JAX-RS endpoints using the
 * identity propagated by the API Gateway in RequestContextHolder.
 */
@Provider
@Priority(Priorities.AUTHORIZATION)
public class RoleEnforcementFilter implements ContainerRequestFilter {

    @Context
    private ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        Method method = resourceInfo.getResourceMethod();
        Class<?> resourceClass = resourceInfo.getResourceClass();
        if (method == null || resourceClass == null) {
            return;
        }

        if (method.isAnnotationPresent(PermitAll.class)) {
            return;
        }

        if (method.isAnnotationPresent(DenyAll.class)
                || (!method.isAnnotationPresent(RolesAllowed.class) && resourceClass.isAnnotationPresent(DenyAll.class))) {
            abort(requestContext, 403, "FORBIDDEN", "Acces refuse.");
            return;
        }

        RolesAllowed rolesAllowed = method.getAnnotation(RolesAllowed.class);
        if (rolesAllowed == null && !resourceClass.isAnnotationPresent(PermitAll.class)) {
            rolesAllowed = resourceClass.getAnnotation(RolesAllowed.class);
        }
        if (rolesAllowed == null) {
            return;
        }

        var ctxOpt = RequestContextHolder.get();
        if (ctxOpt.isEmpty() || "ANONYMOUS".equalsIgnoreCase(ctxOpt.get().role())
                || "anonymous".equalsIgnoreCase(ctxOpt.get().email())) {
            abort(requestContext, 401, "UNAUTHORIZED", "Authentification requise.");
            return;
        }

        String actorRole = ctxOpt.get().role();
        Set<String> allowed = Arrays.stream(rolesAllowed.value())
                .map(String::toUpperCase)
                .collect(Collectors.toSet());
        if (actorRole == null || !allowed.contains(actorRole.toUpperCase())) {
            abort(requestContext, 403, "FORBIDDEN",
                    "Role '" + actorRole + "' non autorise pour cette ressource.");
        }
    }

    private void abort(ContainerRequestContext requestContext, int status, String error, String message) {
        String corrId = RequestContextHolder.get()
                .map(RequestContextHolder.RequestContext::correlationId)
                .orElse("n/a");
        String path = requestContext.getUriInfo() != null ? requestContext.getUriInfo().getPath() : "";
        requestContext.abortWith(Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ApiErrorDto(status, error, message, path, corrId, Instant.now()))
                .build());
    }
}
