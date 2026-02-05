package com.hotel.rest;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.servers.Server;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;

import javax.ws.rs.ApplicationPath;
import javax.ws.rs.core.Application;

@ApplicationPath("/api")
@OpenAPIDefinition(
    info = @Info(
        title = "Hotel Booking API",
        version = "1.0.0",
        description = "RESTful API for Hotel Booking System with real-time availability management, " +
                     "secure payment simulation, email notifications, and administrative dashboard.",
        contact = @Contact(
            name = "Hotel Booking Team",
            email = "support@hotelbooking.com"
        ),
        license = @License(
            name = "MIT License",
            url = "https://opensource.org/licenses/MIT"
        )
    ),
    servers = {
        @Server(
            description = "Development Server",
            url = "http://localhost:8081/hotel-booking"
        ),
        @Server(
            description = "Production Server",
            url = "https://api.hotelbooking.com"
        )
    }
)
@SecurityScheme(
    name = "bearerAuth",
    type = SecuritySchemeType.HTTP,
    scheme = "bearer",
    bearerFormat = "JWT",
    in = SecuritySchemeIn.HEADER,
    description = "JWT authentication token. Obtain from /api/auth/login endpoint."
)
public class SwaggerConfig extends Application {
    // This class serves as the Swagger/OpenAPI configuration
    // The annotations above define the API documentation metadata
}
