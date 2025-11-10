package ma.benchmark.jersey.exception;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Mapper d'exceptions global pour retourner un JSON homogène.
 */
@Provider
public class RestExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = LoggerFactory.getLogger(RestExceptionMapper.class);

    @Override
    public Response toResponse(Throwable exception) {
        if (exception instanceof WebApplicationException webException) {
            return buildResponse(
                webException.getResponse().getStatus(),
                webException.getMessage(),
                null
            );
        }

        if (exception instanceof ConstraintViolationException violationException) {
            List<Map<String, Object>> violations = violationException
                .getConstraintViolations()
                .stream()
                .map(this::toViolation)
                .collect(Collectors.toList());

            return buildResponse(
                Response.Status.BAD_REQUEST.getStatusCode(),
                "Validation error",
                Map.of("violations", violations)
            );
        }

        LOGGER.error("Erreur inattendue", exception);
        return buildResponse(
            Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
            "Internal server error",
            null
        );
    }

    private Map<String, Object> toViolation(ConstraintViolation<?> violation) {
        return Map.of(
            "property", violation.getPropertyPath().toString(),
            "message", violation.getMessage(),
            "invalidValue", violation.getInvalidValue()
        );
    }

    private Response buildResponse(int status, String message, Map<String, Object> extra) {
        Map<String, Object> payload = new java.util.LinkedHashMap<>();
        payload.put("timestamp", Instant.now().toString());
        payload.put("status", status);
        payload.put("message", message);

        if (extra != null) {
            payload.putAll(extra);
        }

        return Response.status(status)
            .type(MediaType.APPLICATION_JSON_TYPE)
            .entity(payload)
            .build();
    }
}

