package com.hotel.rest;

import com.hotel.dto.BookingRequest;
import com.hotel.dto.BookingResponse;
import com.hotel.ejb.BookingServiceBean;
import com.hotel.entity.Booking;
import com.hotel.entity.BookingStatus;
import com.hotel.security.RoleRequired;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.util.List;

@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@Tag(name = "Bookings", description = "Booking management endpoints for creating, updating, and managing hotel reservations")
public class BookingResource {

    @EJB
    private BookingServiceBean bookingService;

    @GET
    @RoleRequired({"ROLE_ADMIN"})
    @Operation(
        summary = "Get all bookings",
        description = "Retrieve a list of all bookings in the system. Admin access required.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Successfully retrieved bookings",
            content = @Content(schema = @Schema(implementation = BookingResponse.class))),
        @ApiResponse(responseCode = "401", description = "Unauthorized - Invalid or missing JWT token"),
        @ApiResponse(responseCode = "403", description = "Forbidden - Admin role required")
    })
    public Response getAllBookings() {
        List<BookingResponse> bookings = bookingService.findAllBookingsAsResponse();
        return Response.ok(bookings).build();
    }

    @GET
    @Path("/{id}")
    @Operation(
        summary = "Get booking by ID",
        description = "Retrieve a specific booking by its ID"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Booking found"),
        @ApiResponse(responseCode = "404", description = "Booking not found")
    })
    public Response getBookingById(
        @Parameter(description = "Booking ID", required = true) @PathParam("id") Long id
    ) {
        Booking booking = bookingService.findById(id);
        if (booking != null) {
            return Response.ok(booking).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @GET
    @Path("/confirmation/{code}")
    @Operation(
        summary = "Get booking by confirmation code",
        description = "Retrieve a booking using its unique confirmation code"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Booking found"),
        @ApiResponse(responseCode = "404", description = "Booking not found with provided confirmation code")
    })
    public Response getBookingByConfirmationCode(
        @Parameter(description = "Booking confirmation code", required = true, example = "BK-ABC12345")
        @PathParam("code") String code
    ) {
        return bookingService.findByConfirmationCode(code)
            .map(response -> Response.ok(response).build())
            .orElse(Response.status(Response.Status.NOT_FOUND).build());
    }

    @GET
    @Path("/user/{userId}")
    public Response getBookingsByUser(@PathParam("userId") Long userId) {
        List<BookingResponse> bookings = bookingService.findBookingsByUser(userId);
        return Response.ok(bookings).build();
    }

    @POST
    public Response createBooking(BookingRequest request) {
        try {
            // Log the request for debugging
            System.out.println("Received booking request: " + request);
            System.out.println("Room ID: " + request.getRoomId());
            System.out.println("User ID: " + request.getUserId());
            
            if (request.getRoomId() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Room ID is required").build();
            }
            
            if (request.getUserId() == null) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity("User ID is required").build();
            }
            
            Booking created = bookingService.createBookingFromRequest(request);
            return Response.status(Response.Status.CREATED)
                .entity(created.getBookingConfirmationCode()).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                .entity(e.getMessage()).build();
        } catch (Exception e) {
            e.printStackTrace(); // Log to console
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .entity("Error creating booking: " + e.getMessage()).build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response updateBooking(@PathParam("id") Long id, Booking booking) {
        Booking updated = bookingService.updateBooking(id, booking);
        if (updated != null) {
            return Response.ok(updated).build();
        }
        return Response.status(Response.Status.NOT_FOUND).build();
    }

    @DELETE
    @Path("/{id}")
    @RoleRequired({"ROLE_ADMIN"})
    public Response deleteBooking(@PathParam("id") Long id) {
        bookingService.deleteBooking(id);
        return Response.noContent().build();
    }

    @PUT
    @Path("/{id}/cancel")
    @RoleRequired({"ROLE_ADMIN", "ROLE_USER"})
    public Response cancelBooking(@PathParam("id") Long id) {
        bookingService.cancelBooking(id);
        return Response.ok().build();
    }

    @PUT
    @Path("/{id}/confirm")
    @RoleRequired({"ROLE_ADMIN"})
    public Response confirmBooking(@PathParam("id") Long id) {
        bookingService.confirmBooking(id);
        return Response.ok().build();
    }

    @PUT
    @Path("/{id}/check-in")
    @RoleRequired({"ROLE_ADMIN"})
    public Response checkIn(@PathParam("id") Long id) {
        bookingService.checkInBooking(id);
        return Response.ok().build();
    }

    @PUT
    @Path("/{id}/check-out")
    @RoleRequired({"ROLE_ADMIN"})
    public Response checkOut(@PathParam("id") Long id) {
        bookingService.checkOutBooking(id);
        return Response.ok().build();
    }

    @PUT
    @Path("/{id}/no-show")
    @RoleRequired({"ROLE_ADMIN"})
    public Response markNoShow(@PathParam("id") Long id) {
        bookingService.markAsNoShow(id);
        return Response.ok().build();
    }

    @GET
    @Path("/upcoming")
    @RoleRequired({"ROLE_ADMIN"})
    public Response getUpcomingBookings() {
        List<Booking> bookings = bookingService.findUpcomingBookings();
        return Response.ok(bookings).build();
    }

    @GET
    @Path("/stats/revenue")
    @RoleRequired({"ROLE_ADMIN"})
    public Response getTotalRevenue() {
        return Response.ok(bookingService.getTotalRevenue()).build();
    }
}
