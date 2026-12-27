package ma.ensam.foodexpress.core.rest;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import ma.ensam.foodexpress.contracts.dto.ApiErrorDto;
import ma.ensam.foodexpress.core.security.RequestContextHolder;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;

/**
 * Centralized JAX-RS ExceptionMapper (never leaks stack traces or entities).
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {
    private static final Logger LOG = LoggerFactory.getLogger(GlobalExceptionMapper.class);

    @Context
    private UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable ex) {
        int status = 500;
        String error = "INTERNAL_SERVER_ERROR";
        String message = "Une erreur interne est survenue.";

        if (ex instanceof WebApplicationException wae) {
            status = wae.getResponse().getStatus();
            error = Response.Status.fromStatusCode(status) != null
                    ? Response.Status.fromStatusCode(status).name()
                    : "HTTP_" + status;
            message = wae.getMessage();
        } else if (ex instanceof IllegalArgumentException) {
            status = 400; error = "BAD_REQUEST"; message = ex.getMessage();
        } else if (ex instanceof SecurityException) {
            status = 403; error = "FORBIDDEN"; message = ex.getMessage();
        } else if (ex instanceof IllegalStateException) {
            status = 409; error = "CONFLICT"; message = ex.getMessage();
        } else {
            LOG.error("Unhandled JAX-RS error", ex);
        }

        String corrId = RequestContextHolder.get().map(RequestContextHolder.RequestContext::correlationId).orElse("n/a");
        String path = uriInfo != null ? uriInfo.getPath() : "";
        return Response.status(status)
                .entity(new ApiErrorDto(status, error, message, path, corrId, Instant.now()))
                .build();
    }
}
