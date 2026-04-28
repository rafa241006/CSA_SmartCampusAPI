package com.smartcampus.exception;

import com.smartcampus.model.ErrorMessage;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Logger;

/**
 * Global safety-net ExceptionMapper.
 *
 * Catches any Throwable not handled by a more specific mapper (e.g. an
 * unexpected NullPointerException or IndexOutOfBoundsException) and returns
 * a generic HTTP 500 Internal Server Error with a safe JSON body.
 *
 * Exposing raw Java stack traces to API consumers is a significant security risk:
 * - Stack traces reveal internal class names, package structure, and framework versions,
 *   giving an attacker a roadmap for targeted exploits.
 * - They can expose file paths, server configuration, and third-party library versions
 *   with known CVEs, enabling dependency-based attacks.
 * - They may leak business logic or data structures that assist in crafting
 *   injection or traversal payloads.
 * This mapper ensures the API never leaks such internal information.
 */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GlobalExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        // Log the full details server-side for diagnostics — never send to client
        LOGGER.severe("Unexpected server error: " + ex.getMessage());

        ErrorMessage error = new ErrorMessage(
            "An unexpected internal server error occurred. Please contact the administrator.",
            500,
            "https://smartcampus.edu/api/docs/errors#500"
        );
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
