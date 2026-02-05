package com.hotel.rest;

import com.hotel.dto.UserResponse;
import com.hotel.ejb.UserServiceBean;
import com.hotel.entity.User;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/users")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "User Management", description = "User CRUD operations and account management")
@SecurityRequirement(name = "bearerAuth")
public class UserResource {

    @EJB
    private UserServiceBean userService;

    @GET
    @Operation(
        summary = "Get all users",
        description = "Retrieves a list of all registered users in the system"
    )
    @ApiResponse(
        responseCode = "200",
        description = "List of users retrieved successfully",
        content = @Content(schema = @Schema(implementation = User.class))
    )
    public Response getAllUsers() {
        List<User> users = userService.findAllUsers();
        return Response.ok(users).build();
    }

    @GET
    @Path("/{id}")
    @Operation(
        summary = "Get user by ID",
        description = "Retrieves detailed information about a specific user"
    )
    @ApiResponse(
        responseCode = "200",
        description = "User found",
        content = @Content(schema = @Schema(implementation = UserResponse.class))
    )
    @ApiResponse(
        responseCode = "404",
        description = "User not found"
    )
    public Response getUserById(
        @Parameter(description = "User ID", required = true)
        @PathParam("id") Long id) {
        UserResponse user = userService.findUserResponseById(id);
        if (user != null) {
            return Response.ok(user).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @POST
    @Operation(
        summary = "Create a new user",
        description = "Creates a new user account. Validates email and username uniqueness."
    )
    @ApiResponse(
        responseCode = "201",
        description = "User created successfully",
        content = @Content(schema = @Schema(implementation = User.class))
    )
    @ApiResponse(
        responseCode = "409",
        description = "Email or username already exists",
        content = @Content(schema = @Schema(implementation = String.class))
    )
    public Response createUser(
        @RequestBody(
            description = "User details",
            required = true,
            content = @Content(schema = @Schema(implementation = User.class))
        ) User user) {
        if (userService.existsByEmail(user.getEmail())) {
            return Response.status(Response.Status.CONFLICT)
                .entity("Email already exists").build();
        }
        if (userService.existsByUsername(user.getUsername())) {
            return Response.status(Response.Status.CONFLICT)
                .entity("Username already exists").build();
        }
        User created = userService.createUser(user);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }

    @PUT
    @Path("/{id}")
    @Operation(
        summary = "Update user",
        description = "Updates an existing user's information"
    )
    @ApiResponse(
        responseCode = "200",
        description = "User updated successfully",
        content = @Content(schema = @Schema(implementation = User.class))
    )
    @ApiResponse(
        responseCode = "404",
        description = "User not found"
    )
    public Response updateUser(
        @Parameter(description = "User ID", required = true)
        @PathParam("id") Long id,
        @RequestBody(
            description = "Updated user details",
            required = true,
            content = @Content(schema = @Schema(implementation = User.class))
        ) User user) {
        User updated = userService.updateUser(id, user);
        if (updated != null) {
            return Response.ok(updated).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    @Operation(
        summary = "Delete user",
        description = "Permanently deletes a user account from the system"
    )
    @ApiResponse(
        responseCode = "204",
        description = "User deleted successfully"
    )
    public Response deleteUser(
        @Parameter(description = "User ID", required = true)
        @PathParam("id") Long id) {
        userService.deleteUser(id);
        return Response.noContent().build();
    }

    @PUT
    @Path("/{id}/deactivate")
    @Operation(
        summary = "Deactivate user account",
        description = "Deactivates a user account, preventing login while preserving data"
    )
    @ApiResponse(
        responseCode = "200",
        description = "User deactivated successfully"
    )
    public Response deactivateUser(
        @Parameter(description = "User ID", required = true)
        @PathParam("id") Long id) {
        userService.deactivateUser(id);
        return Response.ok().build();
    }

    @PUT
    @Path("/{id}/activate")
    @Operation(
        summary = "Activate user account",
        description = "Reactivates a previously deactivated user account"
    )
    @ApiResponse(
        responseCode = "200",
        description = "User activated successfully"
    )
    public Response activateUser(
        @Parameter(description = "User ID", required = true)
        @PathParam("id") Long id) {
        userService.activateUser(id);
        return Response.ok().build();
    }
}
