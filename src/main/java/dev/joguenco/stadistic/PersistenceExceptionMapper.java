package dev.joguenco.stadistic;

import io.quarkus.logging.Log;
import jakarta.persistence.PersistenceException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.Map;

@Provider
public class PersistenceExceptionMapper implements ExceptionMapper<PersistenceException> {

    @Override
    public Response toResponse(PersistenceException exception) {
        Log.error(exception.getMessage(), exception);
        return Response.serverError()
                .entity(Map.of("error", "Error to save stadistic"))
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
