package dev.joguenco;

import io.quarkus.smallrye.openapi.OpenApiFilter;
import java.util.Collections;
import org.eclipse.microprofile.openapi.OASFilter;
import org.eclipse.microprofile.openapi.models.OpenAPI;
import org.eclipse.microprofile.openapi.models.Operation;
import org.eclipse.microprofile.openapi.models.PathItem;

/** Clears the global X-API-KEY requirement for the public ping endpoint. */
@OpenApiFilter(stages = OpenApiFilter.RunStage.BUILD)
public class PublicPingOpenApiFilter implements OASFilter {

    @Override
    public void filterOpenAPI(OpenAPI openAPI) {
        if (openAPI.getPaths() == null) {
            return;
        }
        PathItem ping = openAPI.getPaths().getPathItem("/ping");
        if (ping == null) {
            return;
        }
        Operation get = ping.getGET();
        if (get != null) {
            get.setSecurity(Collections.emptyList());
        }
    }
}
