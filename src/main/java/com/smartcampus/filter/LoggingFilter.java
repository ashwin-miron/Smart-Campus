package com.smartcampus.filter;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * Cross-cutting logging filter applied to every request and response.
 *
 * Implementing both ContainerRequestFilter and ContainerResponseFilter in
 * one class keeps the logging concern in a single place. Using a JAX-RS
 * filter rather than inserting Logger.info() calls into every resource
 * method means new endpoints are automatically logged with zero extra code.
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        LOGGER.info(String.format("--> %s %s",
                requestContext.getMethod(),
                requestContext.getUriInfo().getAbsolutePath()));
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        LOGGER.info(String.format("<-- HTTP %d  [%s %s]",
                responseContext.getStatus(),
                requestContext.getMethod(),
                requestContext.getUriInfo().getAbsolutePath()));
    }
}
