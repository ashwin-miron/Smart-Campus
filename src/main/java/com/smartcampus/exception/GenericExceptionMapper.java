package com.smartcampus.exception;

import com.smartcampus.model.ApiError;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.ExceptionMapper;
import javax.ws.rs.ext.Provider;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Global safety-net mapper — catches any Throwable not handled by a more
 * specific mapper and returns HTTP 500 with a generic message.
 *
 * This prevents raw Java stack traces from leaking to API consumers, which
 * would expose internal class names, library versions, and code paths that
 * an attacker could use to craft targeted exploits.
 */
@Provider
public class GenericExceptionMapper implements ExceptionMapper<Throwable> {

    private static final Logger LOGGER = Logger.getLogger(GenericExceptionMapper.class.getName());

    @Override
    public Response toResponse(Throwable ex) {
        LOGGER.log(Level.SEVERE, "Unhandled exception caught by global mapper: " + ex.getMessage(), ex);

        ApiError error = new ApiError(
                "An unexpected internal error occurred. Our team has been notified.",
                Response.Status.INTERNAL_SERVER_ERROR.getStatusCode(),
                "https://smartcampus.api/docs/errors#internal-server-error"
        );
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity(error)
                .type(MediaType.APPLICATION_JSON)
                .build();
    }
}
