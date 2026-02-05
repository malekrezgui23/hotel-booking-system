package com.hotel.security;

import io.jsonwebtoken.Claims;

import javax.annotation.Priority;
import javax.ws.rs.Priorities;
import javax.ws.rs.container.ContainerRequestContext;
import javax.ws.rs.container.ContainerRequestFilter;
import javax.ws.rs.container.ResourceInfo;
import javax.ws.rs.core.Context;
import javax.ws.rs.core.Response;
import javax.ws.rs.ext.Provider;
import java.io.IOException;
import java.lang.reflect.Method;
import java.util.List;

@Provider
@RoleRequired
@Priority(Priorities.AUTHORIZATION)
public class RoleFilter implements ContainerRequestFilter {

    @Context
    private ResourceInfo resourceInfo;

    @Override
    public void filter(ContainerRequestContext requestContext) throws IOException {
        Method method = resourceInfo.getResourceMethod();
        
        // Get the @RoleRequired annotation
        RoleRequired roleRequired = method.getAnnotation(RoleRequired.class);
        if (roleRequired == null) {
            roleRequired = resourceInfo.getResourceClass().getAnnotation(RoleRequired.class);
        }
        
        if (roleRequired == null) {
            return; // No role requirement
        }

        String[] requiredRoles = roleRequired.value();
        if (requiredRoles.length == 0) {
            return; // No specific roles required
        }

        // Extract token from Authorization header
        String authHeader = requestContext.getHeaderString("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Missing or invalid Authorization header")
                    .header("Access-Control-Allow-Origin", "*")
                    .header("Access-Control-Allow-Headers", "origin, content-type, accept, authorization")
                    .header("Access-Control-Allow-Credentials", "true")
                    .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD")
                    .build()
            );
            return;
        }

        String token = authHeader.substring(7);
        
        try {
            Claims claims = JWTUtil.extractClaims(token);
            List<String> userRoles = claims.get("roles", List.class);
            
            if (userRoles == null || userRoles.isEmpty()) {
                requestContext.abortWith(
                    Response.status(Response.Status.FORBIDDEN)
                        .entity("User has no roles assigned")
                        .header("Access-Control-Allow-Origin", "*")
                        .header("Access-Control-Allow-Headers", "origin, content-type, accept, authorization")
                        .header("Access-Control-Allow-Credentials", "true")
                        .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD")
                        .build()
                );
                return;
            }

            // Check if user has any of the required roles
            boolean hasRequiredRole = false;
            for (String requiredRole : requiredRoles) {
                if (userRoles.contains(requiredRole)) {
                    hasRequiredRole = true;
                    break;
                }
            }

            if (!hasRequiredRole) {
                requestContext.abortWith(
                    Response.status(Response.Status.FORBIDDEN)
                        .entity("Insufficient permissions. Required roles: " + String.join(", ", requiredRoles))
                        .header("Access-Control-Allow-Origin", "*")
                        .header("Access-Control-Allow-Headers", "origin, content-type, accept, authorization")
                        .header("Access-Control-Allow-Credentials", "true")
                        .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD")
                        .build()
                );
            }
        } catch (Exception e) {
            requestContext.abortWith(
                Response.status(Response.Status.UNAUTHORIZED)
                    .entity("Invalid token")
                    .header("Access-Control-Allow-Origin", "*")
                    .header("Access-Control-Allow-Headers", "origin, content-type, accept, authorization")
                    .header("Access-Control-Allow-Credentials", "true")
                    .header("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS, HEAD")
                    .build()
            );
        }
    }
}
