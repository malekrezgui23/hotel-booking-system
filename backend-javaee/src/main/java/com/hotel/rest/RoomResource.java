package com.hotel.rest;

import com.hotel.ejb.RoomServiceBean;
import com.hotel.entity.Room;
import com.hotel.security.RoleRequired;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.glassfish.jersey.media.multipart.FormDataContentDisposition;
import org.glassfish.jersey.media.multipart.FormDataParam;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.io.InputStream;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Path("/rooms")
@Produces(MediaType.APPLICATION_JSON)
@Tag(name = "Rooms", description = "Room management and availability endpoints")
public class RoomResource {

    @EJB
    private RoomServiceBean roomService;

    @GET
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(
        summary = "Get all rooms",
        description = "Retrieve a list of all hotel rooms with their details and photos"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved rooms")
    public Response getAllRooms() {
        List<Room> rooms = roomService.findAllRooms();
        return Response.ok(rooms).build();
    }

    @GET
    @Path("/{id}")
    @Operation(
        summary = "Get room by ID",
        description = "Retrieve detailed information about a specific room"
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Room found"),
        @ApiResponse(responseCode = "404", description = "Room not found")
    })
    public Response getRoomById(
        @Parameter(description = "Room ID", required = true) @PathParam("id") Long id
    ) {
        Room room = roomService.findById(id);
        if (room != null) {
            return Response.ok(room).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                      .entity("Room not found").build();
    }

    @POST
    @RoleRequired({"ROLE_ADMIN"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(
        summary = "Create new room (JSON)",
        description = "Add a new room to the hotel inventory using JSON. Photo upload not supported in this version."
    )
    @ApiResponse(responseCode = "201", description = "Room created successfully")
    public Response createRoomJSON(Room room) {
        Room created = roomService.createRoom(room);
        return Response.status(Response.Status.CREATED).entity(created).build();
    }
    
    // Multipart form data endpoint temporarily disabled due to deployment issues
    // Use the JSON endpoint instead (POST /rooms without photo)
    /*
    @POST
    @Path("/upload")
    @RoleRequired({"ROLE_ADMIN"})
    @Consumes(MediaType.MULTIPART_FORM_DATA)
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(
        summary = "Create new room with photo",
        description = "Add a new room to the hotel inventory with photo upload. Admin access required.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponse(responseCode = "201", description = "Room created successfully")
    public Response createRoom(
            @FormDataParam("roomType") String roomType,
            @FormDataParam("roomPrice") String roomPriceStr,
            @FormDataParam("roomDescription") String roomDescription,
            @FormDataParam("photo") InputStream photoInputStream,
            @FormDataParam("photo") FormDataContentDisposition photoDetail) {
        
        try {
            if (roomType == null || roomType.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Room type is required").build();
            }
            
            if (roomPriceStr == null || roomPriceStr.trim().isEmpty()) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Room price is required").build();
            }
            
            BigDecimal roomPrice;
            try {
                roomPrice = new BigDecimal(roomPriceStr);
            } catch (NumberFormatException e) {
                return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Invalid room price format").build();
            }
            
            Room room = new Room();
            room.setRoomType(roomType);
            room.setRoomPrice(roomPrice);
            
            if (roomDescription != null && !roomDescription.trim().isEmpty()) {
                room.setRoomDescription(roomDescription);
            }
            
            if (photoInputStream != null && photoDetail != null) {
                byte[] photoBytes = photoInputStream.readAllBytes();
                room.setRoomPhoto(photoBytes);
            }
            
            Room created = roomService.createRoom(room);
            return Response.status(Response.Status.CREATED).entity(created).build();
        } catch (Exception e) {
            e.printStackTrace();
            return Response.status(Response.Status.BAD_REQUEST)
                          .entity("Error creating room: " + e.getMessage()).build();
        }
    }
    */

    @PUT
    @Path("/{id}")
    @RoleRequired({"ROLE_ADMIN"})
    @Consumes(MediaType.APPLICATION_JSON)
    @Operation(
        summary = "Update room",
        description = "Update room details. Admin access required.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "200", description = "Room updated successfully"),
        @ApiResponse(responseCode = "404", description = "Room not found"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public Response updateRoom(
        @Parameter(description = "Room ID", required = true) @PathParam("id") Long id,
        Room room
    ) {
        Room updated = roomService.updateRoom(id, room);
        if (updated != null) {
            return Response.ok(updated).build();
        }
        return Response.status(Response.Status.NOT_FOUND)
                      .entity("Room not found").build();
    }

    @DELETE
    @Path("/{id}")
    @RoleRequired({"ROLE_ADMIN"})
    @Operation(
        summary = "Delete room",
        description = "Remove a room from the hotel inventory. Admin access required.",
        security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
        @ApiResponse(responseCode = "204", description = "Room deleted successfully"),
        @ApiResponse(responseCode = "401", description = "Unauthorized"),
        @ApiResponse(responseCode = "403", description = "Forbidden")
    })
    public Response deleteRoom(
        @Parameter(description = "Room ID", required = true) @PathParam("id") Long id
    ) {
        roomService.deleteRoom(id);
        return Response.noContent().build();
    }

    @GET
    @Path("/types")
    @Operation(
        summary = "Get all room types",
        description = "Retrieve a list of all available room types"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved room types")
    public Response getAllRoomTypes() {
        List<String> types = roomService.getAllRoomTypes();
        return Response.ok(types).build();
    }

    @GET
    @Path("/available")
    @Operation(
        summary = "Get available rooms",
        description = "Retrieve all currently available rooms"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved available rooms")
    public Response getAvailableRooms() {
        List<Room> rooms = roomService.findAvailableRooms();
        return Response.ok(rooms).build();
    }

    @GET
    @Path("/search")
    @Operation(
        summary = "Search rooms",
        description = "Search rooms by type and price range"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved matching rooms")
    public Response searchRooms(
            @Parameter(description = "Room type") @QueryParam("type") String roomType,
            @Parameter(description = "Minimum price") @QueryParam("minPrice") BigDecimal minPrice,
            @Parameter(description = "Maximum price") @QueryParam("maxPrice") BigDecimal maxPrice) {
        List<Room> rooms = roomService.searchRooms(roomType, minPrice, maxPrice);
        return Response.ok(rooms).build();
    }

    @GET
    @Path("/available-by-date")
    @Operation(
        summary = "Get available rooms by date",
        description = "Find available rooms for specific check-in and check-out dates"
    )
    @ApiResponse(responseCode = "200", description = "Successfully retrieved available rooms")
    public Response getAvailableRoomsByDate(
            @Parameter(description = "Check-in date (YYYY-MM-DD)", required = true, example = "2026-03-01")
            @QueryParam("checkIn") String checkIn,
            @Parameter(description = "Check-out date (YYYY-MM-DD)", required = true, example = "2026-03-05")
            @QueryParam("checkOut") String checkOut,
            @Parameter(description = "Room type filter") @QueryParam("type") String roomType) {
        LocalDate checkInDate = LocalDate.parse(checkIn);
        LocalDate checkOutDate = LocalDate.parse(checkOut);
        List<Room> rooms = roomService.findAvailableRoomsByDateAndType(
            checkInDate, checkOutDate, roomType);
        return Response.ok(rooms).build();
    }
}
