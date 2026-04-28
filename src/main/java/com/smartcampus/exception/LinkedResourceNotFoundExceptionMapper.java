package com.smartcampus.exception;

import com.smartcampus.model.ErrorMessage;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;

/**
 * Maps LinkedResourceNotFoundException -> 422 Unprocessable Entity.
 *
 * Used when a client POSTs a sensor with a roomId that does not exist.
 * 422 is more semantically accurate than 404 here because the request URI
 * (/api/v1/sensors) is perfectly valid — the problem is inside the JSON body:
 * a reference field points to a non-existent resource. 404 implies the
 * endpoint itself was not found, which is misleading.
 */
@Provider
public class LinkedResourceNotFoundExceptionMapper implements ExceptionMapper<LinkedResourceNotFoundException> {

    @Override
    public Response toResponse(LinkedResourceNotFoundException ex) {
        ErrorMessage error = new ErrorMessage(
            ex.getMessage(),
            422,
            "https://smartcampus.edu/api/docs/errors#422"
        );
        return Response.status(422)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
