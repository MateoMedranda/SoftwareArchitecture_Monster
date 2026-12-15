package ec.edu.monster.ticketprem.config;

import jakarta.annotation.Priority;
import jakarta.ws.rs.Priorities;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;

@Provider
@Priority(Priorities.HEADER_DECORATOR)
public class CorsFilter implements ContainerRequestFilter, ContainerResponseFilter {

    @Context jakarta.servlet.http.HttpServletRequest request;

    @Override
    public void filter(ContainerRequestContext requestContext) {
        if (request != null) request.setAttribute("ticketprem.corsOrigin", request.getHeader("Origin"));
        if ("OPTIONS".equalsIgnoreCase(requestContext.getMethod())) {
            requestContext.abortWith(Response.ok().build());
        }
    }

    @Override
    public void filter(ContainerRequestContext requestContext, ContainerResponseContext responseContext) {
        String origin = request == null ? null : (String) request.getAttribute("ticketprem.corsOrigin");
        if (origin != null && !origin.isBlank()) {
            responseContext.getHeaders().putSingle("Access-Control-Allow-Origin", origin);
            responseContext.getHeaders().putSingle("Vary", "Origin");
            responseContext.getHeaders().putSingle("Access-Control-Allow-Credentials", "true");
        }
        responseContext.getHeaders().add("Access-Control-Allow-Methods", "GET,POST,PUT,PATCH,DELETE,OPTIONS");
        responseContext.getHeaders().add("Access-Control-Allow-Headers", "Content-Type,Accept,Authorization");
        responseContext.getHeaders().add("Access-Control-Max-Age", "3600");
    }
}
