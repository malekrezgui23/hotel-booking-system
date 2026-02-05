package com.hotel.rest;

import com.hotel.dto.LoginRequest;
import com.hotel.dto.LoginResponse;
import com.hotel.dto.RegisterRequest;
import com.hotel.dto.RoleDTO;
import com.hotel.ejb.UserServiceBean;
import com.hotel.ejb.RoleServiceBean;
import com.hotel.entity.Role;
import com.hotel.entity.User;
import com.hotel.security.JWTUtil;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;
import java.util.Optional;

@Path("/auth")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Authentication", description = "User authentication and registration endpoints")
public class AuthResource {

    @EJB
    private UserServiceBean userService;

    @EJB
    private RoleServiceBean roleService;

    @POST
    @Path("/register")
    @Operation(
        summary = "Register a new user",
        description = "Creates a new user account with default USER role. Validates email and username uniqueness."
    )
    @ApiResponse(
        responseCode = "201",
        description = "User registered successfully",
        content = @Content(schema = @Schema(implementation = String.class))
    )
    @ApiResponse(
        responseCode = "409",
        description = "Email or username already exists",
        content = @Content(schema = @Schema(implementation = String.class))
    )
    public Response register(
        @RequestBody(
            description = "User registration details",
            required = true,
            content = @Content(schema = @Schema(implementation = RegisterRequest.class))
        ) RegisterRequest request) {
        if (userService.existsByEmail(request.getEmail())) {
            return Response.status(Response.Status.CONFLICT)
                .entity("Email already exists").build();
        }
        
        if (userService.existsByUsername(request.getUsername())) {
            return Response.status(Response.Status.CONFLICT)
                .entity("Username already exists").build();
        }

        User user = new User();
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setEmail(request.getEmail());
        user.setUsername(request.getUsername());
        user.setPassword(request.getPassword());
        user.setPhoneNumber(request.getPhoneNumber());

        // Create user first without roles
        User created = userService.createUser(user);
        
        // Then assign default USER role using the managed entity
        Optional<Role> userRole = roleService.findByName("ROLE_USER");
        if (userRole.isPresent()) {
            userService.addRoleToUser(created.getId(), userRole.get().getId());
        }
        
        return Response.status(Response.Status.CREATED)
            .entity("User registered successfully").build();
    }

    @POST
    @Path("/login")
    @Operation(
        summary = "User login",
        description = "Authenticates user credentials and returns JWT token with user details and roles"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Login successful",
        content = @Content(schema = @Schema(implementation = LoginResponse.class))
    )
    @ApiResponse(
        responseCode = "401",
        description = "Invalid credentials",
        content = @Content(schema = @Schema(implementation = String.class))
    )
    @ApiResponse(
        responseCode = "403",
        description = "Account is deactivated",
        content = @Content(schema = @Schema(implementation = String.class))
    )
    public Response login(
        @RequestBody(
            description = "User login credentials",
            required = true,
            content = @Content(schema = @Schema(implementation = LoginRequest.class))
        ) LoginRequest request) {
        Optional<User> userOpt = userService.findByUsername(request.getUsername());
        
        if (!userOpt.isPresent()) {
            return Response.status(Response.Status.UNAUTHORIZED)
                .entity("Invalid credentials").build();
        }

        User user = userOpt.get();
        
        if (!userService.validatePassword(request.getPassword(), user.getPassword())) {
            return Response.status(Response.Status.UNAUTHORIZED)
                .entity("Invalid credentials").build();
        }

        if (!user.getIsActive()) {
            return Response.status(Response.Status.FORBIDDEN)
                .entity("Account is deactivated").build();
        }

        String token = JWTUtil.generateToken(user);
        
        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setUserId(user.getId());
        response.setUsername(user.getUsername());
        response.setEmail(user.getEmail());
        
        // Convert roles to DTOs to avoid lazy loading issues
        List<RoleDTO> roleDTOs = user.getRoles().stream()
            .map(role -> new RoleDTO(role.getId(), role.getName(), role.getDescription()))
            .collect(java.util.stream.Collectors.toList());
        response.setRoles(roleDTOs);

        return Response.ok(response).build();
    }
}
