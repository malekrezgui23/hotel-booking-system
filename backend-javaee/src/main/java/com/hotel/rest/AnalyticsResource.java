package com.hotel.rest;

import com.hotel.ejb.AnalyticsServiceBean;
import com.hotel.security.RoleRequired;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

@Path("/analytics")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RoleRequired({"ROLE_ADMIN"})
@Tag(name = "Analytics", description = "Business analytics and reporting endpoints for administrators")
@SecurityRequirement(name = "bearerAuth")
public class AnalyticsResource {

    @EJB
    private AnalyticsServiceBean analyticsService;

    @GET
    @Path("/occupancy")
    @Operation(
        summary = "Get occupancy rate",
        description = "Calculates hotel occupancy rate for a specified date range. Defaults to last 30 days if dates not provided."
    )
    @ApiResponse(
        responseCode = "200",
        description = "Occupancy rate calculated successfully",
        content = @Content(schema = @Schema(implementation = Map.class))
    )
    public Response getOccupancyRate(
            @Parameter(description = "Start date (ISO format: YYYY-MM-DD)", example = "2026-01-01")
            @QueryParam("startDate") String startDateStr,
            @Parameter(description = "End date (ISO format: YYYY-MM-DD)", example = "2026-01-31")
            @QueryParam("endDate") String endDateStr) {
        
        LocalDate startDate = startDateStr != null ? LocalDate.parse(startDateStr) : LocalDate.now().minusDays(30);
        LocalDate endDate = endDateStr != null ? LocalDate.parse(endDateStr) : LocalDate.now();
        
        Map<String, Object> data = analyticsService.getOccupancyRate(startDate, endDate);
        return Response.ok(data).build();
    }

    @GET
    @Path("/revenue")
    @Operation(
        summary = "Get revenue statistics",
        description = "Retrieves comprehensive revenue statistics including total revenue, average booking value, and revenue trends"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Revenue statistics retrieved successfully",
        content = @Content(schema = @Schema(implementation = Map.class))
    )
    public Response getRevenueStatistics() {
        Map<String, Object> stats = analyticsService.getRevenueStatistics();
        return Response.ok(stats).build();
    }

    @GET
    @Path("/revenue/monthly")
    @Operation(
        summary = "Get monthly revenue breakdown",
        description = "Retrieves revenue breakdown by month for a specified year"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Monthly revenue data retrieved successfully",
        content = @Content(schema = @Schema(implementation = Map.class))
    )
    public Response getMonthlyRevenue(
        @Parameter(description = "Year for revenue breakdown", example = "2026")
        @QueryParam("year") @DefaultValue("2026") int year) {
        return Response.ok(analyticsService.getMonthlyRevenue(year)).build();
    }

    @GET
    @Path("/bookings/status-distribution")
    @Operation(
        summary = "Get booking status distribution",
        description = "Retrieves the distribution of bookings across different statuses (PENDING, CONFIRMED, CHECKED_IN, etc.)"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Booking status distribution retrieved successfully",
        content = @Content(schema = @Schema(implementation = Map.class))
    )
    public Response getBookingStatusDistribution() {
        return Response.ok(analyticsService.getBookingStatusDistribution()).build();
    }

    @GET
    @Path("/cancellation-rate")
    @Operation(
        summary = "Get cancellation rate",
        description = "Calculates the percentage of bookings that have been cancelled"
    )
    @ApiResponse(
        responseCode = "200",
        description = "Cancellation rate calculated successfully",
        content = @Content(schema = @Schema(implementation = Map.class))
    )
    public Response getCancellationRate() {
        double rate = analyticsService.getCancellationRate();
        Map<String, Double> result = new HashMap<>();
        result.put("cancellationRate", rate);
        return Response.ok(result).build();
    }
}
