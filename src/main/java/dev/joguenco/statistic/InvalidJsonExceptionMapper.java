package dev.joguenco.statistic;

import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import java.util.LinkedHashMap;
import java.util.Map;
import tools.jackson.databind.exc.MismatchedInputException;

/** Returns a readable JSON error when a request field has the wrong type. */
@Provider
public class InvalidJsonExceptionMapper implements ExceptionMapper<MismatchedInputException> {

    @Override
    public Response toResponse(MismatchedInputException exception) {
        String property = lastProperty(exception);
        boolean invalidStatusCode = "statusCode".equals(property);

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("error", invalidStatusCode ? "invalid_status_code" : "invalid_request");
        body.put(
                "message",
                invalidStatusCode ? "Status code must be a number" : "Invalid JSON request");

        return Response.status(Response.Status.BAD_REQUEST)
                .entity(body)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }

    private static String lastProperty(MismatchedInputException exception) {
        var path = exception.getPath();
        if (path == null || path.isEmpty()) {
            return null;
        }
        return path.get(path.size() - 1).getPropertyName();
    }
}
