package ma.ensam.foodexpress.core.rest;

import jakarta.ws.rs.ApplicationPath;
import jakarta.ws.rs.core.Application;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.info.Info;

@ApplicationPath("/api/v1")
@OpenAPIDefinition(
        info = @Info(
                title = "FoodExpress Core API",
                version = "1.0.0",
                description = "REST API (JAX-RS) du coeur Jakarta EE - DTOs stricts, RBAC Keycloak, versionnement /api/v1"
        )
)
public class RestApplication extends Application {
}
