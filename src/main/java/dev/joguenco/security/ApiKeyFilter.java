package dev.joguenco.security;

import io.quarkus.logging.Log;
import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@Provider
@Priority(Priorities.AUTHENTICATION)
public class ApiKeyFilter implements ContainerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-KEY";

    @ConfigProperty(name = "app.api-key")
    String apiKey;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        String path = requestContext.getUriInfo().getPath();
        if (isPingPath(path)) {
            return;
        }

        String providedKey = requestContext.getHeaderString(API_KEY_HEADER);
        if (apiKey == null
                || apiKey.isBlank()
                || providedKey == null
                || !apiKey.equals(providedKey)) {
            Log.warn("Unauthorized access attempt to path: " + path);
            requestContext.abortWith(
                    Response.status(Response.Status.UNAUTHORIZED)
                            .entity("{\"message\":\"Missing or invalid token\"}")
                            .type("application/json")
                            .build());
        }
    }

    private static boolean isPingPath(String path) {
        return "ping".equals(path)
                || path.startsWith("ping/")
                || "/ping".equals(path)
                || path.startsWith("/ping/");
    }
}
