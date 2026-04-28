package com.smartcampus.filter;

import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ContainerResponseContext;
import javax.ws.rs.container.ContainerResponseFilter;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.util.logging.Logger;

/**
 * API observability filter that logs every incoming request and outgoing response.
 *
 * Implementing both ContainerRequestFilter and ContainerResponseFilter in a single
 * class follows the same pattern taught in Tutorial Week 09.
 *
 * Why use filters for cross-cutting concerns instead of Logger.info() in every method?
 * Logging is a cross-cutting concern — it applies to all endpoints equally and has
 * nothing to do with business logic. Embedding logger calls in every resource method
 * violates the Single Responsibility Principle and means any change to the log format
 * requires editing every method. A filter applies the behaviour once, centrally,
 * without touching business code. This is exactly the same reason we use filters
 * for authentication, CORS headers, or request timing in production APIs.
 */
@Provider
public class LoggingFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private static final Logger LOGGER = Logger.getLogger(LoggingFilter.class.getName());

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        LOGGER.info("=== Incoming Request ===");
        LOGGER.info("Method : " + requestContext.getMethod());
        LOGGER.info("URI    : " + requestContext.getUriInfo().getAbsolutePath());
    }

    @Override
    public void filter(ContainerRequestContext requestContext,
                       ContainerResponseContext responseContext) throws IOException {
        LOGGER.info("=== Outgoing Response ===");
        LOGGER.info("Status : " + responseContext.getStatus());
    }
}
