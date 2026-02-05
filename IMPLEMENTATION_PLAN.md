# Implementation Plan - Remaining Requirements

## Overview
This document provides step-by-step instructions to complete the remaining 25% of project requirements.

---

## Task 1: Complete Swagger/OpenAPI Documentation (2-3 hours)

### Step 1.1: Add Swagger Annotations to RoomResource
Add these imports and annotations to `RoomResource.java`:

```java
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

@Path("/rooms")
@Tag(name = "Rooms", description = "Room management endpoints")
public class RoomResource {
    
    @GET
    @Operation(summary = "Get all rooms", description = "Retrieve list of all available rooms")
    @ApiResponse(responseCode = "200", description = "Successfully retrieved rooms")
    public Response getAllRooms() { ... }
    
    // Add similar annotations to all other methods
}
```

### Step 1.2: Add Swagger Annotations to AuthResource
Similar pattern for authentication endpoints.

### Step 1.3: Add Swagger Annotations to UserResource
Similar pattern for user management endpoints.

### Step 1.4: Generate OpenAPI Specification
The Swagger annotations will automatically generate the OpenAPI spec at runtime.
Access it at: `http://localhost:8081/hotel-booking/openapi.json`

### Step 1.5: Set up Swagger UI (Optional but Recommended)
Add Swagger UI dependency to serve interactive API documentation.

---

## Task 2: Implement Analytics Dashboard (4-6 hours)

### Step 2.1: Create Analytics Service Bean

Create `backend-javaee/src/main/java/com/hotel/ejb/AnalyticsServiceBean.java`:

```java
package com.hotel.ejb;

import javax.ejb.Stateless;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

@Stateless
public class AnalyticsServiceBean {

    @PersistenceContext(unitName = "HotelBookingPU")
    private EntityManager em;

    public Map<String, Object> getOccupancyRate(LocalDate startDate, LocalDate endDate) {
        // Calculate occupancy rate
        String jpql = "SELECT COUNT(DISTINCT b.room.id) FROM Booking b " +
                     "WHERE b.checkInDate <= :endDate AND b.checkOutDate >= :startDate " +
                     "AND b.status IN ('CONFIRMED', 'CHECKED_IN')";
        
        TypedQuery<Long> query = em.createQuery(jpql, Long.class);
        query.setParameter("startDate", startDate);
        query.setParameter("endDate", endDate);
        Long occupiedRooms = query.getSingleResult();
        
        Long totalRooms = em.createQuery("SELECT COUNT(r) FROM Room r", Long.class)
                           .getSingleResult();
        
        double rate = totalRooms > 0 ? (occupiedRooms.doubleValue() / totalRooms) * 100 : 0;
        
        Map<String, Object> result = new HashMap<>();
        result.put("occupancyRate", rate);
        result.put("occupiedRooms", occupiedRooms);
        result.put("totalRooms", totalRooms);
        result.put("startDate", startDate);
        result.put("endDate", endDate);
        
        return result;
    }

    public Map<String, Object> getRevenueStatistics() {
        String jpql = "SELECT SUM(b.totalPrice), COUNT(b), AVG(b.totalPrice) FROM Booking b " +
                     "WHERE b.status IN ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT')";
        
        Object[] result = em.createQuery(jpql, Object[].class).getSingleResult();
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalRevenue", result[0] != null ? result[0] : BigDecimal.ZERO);
        stats.put("totalBookings", result[1] != null ? result[1] : 0L);
        stats.put("averageBookingValue", result[2] != null ? result[2] : BigDecimal.ZERO);
        
        return stats;
    }

    public List<Map<String, Object>> getMonthlyRevenue(int year) {
        String jpql = "SELECT MONTH(b.checkInDate), SUM(b.totalPrice) FROM Booking b " +
                     "WHERE YEAR(b.checkInDate) = :year " +
                     "AND b.status IN ('CONFIRMED', 'CHECKED_IN', 'CHECKED_OUT') " +
                     "GROUP BY MONTH(b.checkInDate) ORDER BY MONTH(b.checkInDate)";
        
        List<Object[]> results = em.createQuery(jpql, Object[].class)
                                  .setParameter("year", year)
                                  .getResultList();
        
        List<Map<String, Object>> monthlyData = new ArrayList<>();
        for (Object[] row : results) {
            Map<String, Object> data = new HashMap<>();
            data.put("month", row[0]);
            data.put("revenue", row[1]);
            monthlyData.add(data);
        }
        
        return monthlyData;
    }

    public Map<String, Long> getBookingStatusDistribution() {
        String jpql = "SELECT b.status, COUNT(b) FROM Booking b GROUP BY b.status";
        List<Object[]> results = em.createQuery(jpql, Object[].class).getResultList();
        
        Map<String, Long> distribution = new HashMap<>();
        for (Object[] row : results) {
            distribution.put(row[0].toString(), (Long) row[1]);
        }
        
        return distribution;
    }

    public double getCancellationRate() {
        Long totalBookings = em.createQuery("SELECT COUNT(b) FROM Booking b", Long.class)
                              .getSingleResult();
        Long cancelledBookings = em.createQuery(
            "SELECT COUNT(b) FROM Booking b WHERE b.status = 'CANCELLED'", Long.class)
            .getSingleResult();
        
        return totalBookings > 0 ? (cancelledBookings.doubleValue() / totalBookings) * 100 : 0;
    }
}
```

### Step 2.2: Create Analytics REST Resource

Create `backend-javaee/src/main/java/com/hotel/rest/AnalyticsResource.java`:

```java
package com.hotel.rest;

import com.hotel.ejb.AnalyticsServiceBean;
import com.hotel.security.RoleRequired;

import javax.ejb.EJB;
import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;
import java.time.LocalDate;
import java.util.Map;

@Path("/analytics")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RoleRequired({"ROLE_ADMIN"})
public class AnalyticsResource {

    @EJB
    private AnalyticsServiceBean analyticsService;

    @GET
    @Path("/occupancy")
    public Response getOccupancyRate(
            @QueryParam("startDate") String startDateStr,
            @QueryParam("endDate") String endDateStr) {
        
        LocalDate startDate = startDateStr != null ? LocalDate.parse(startDateStr) : LocalDate.now().minusDays(30);
        LocalDate endDate = endDateStr != null ? LocalDate.parse(endDateStr) : LocalDate.now();
        
        Map<String, Object> data = analyticsService.getOccupancyRate(startDate, endDate);
        return Response.ok(data).build();
    }

    @GET
    @Path("/revenue")
    public Response getRevenueStatistics() {
        Map<String, Object> stats = analyticsService.getRevenueStatistics();
        return Response.ok(stats).build();
    }

    @GET
    @Path("/revenue/monthly")
    public Response getMonthlyRevenue(@QueryParam("year") @DefaultValue("2026") int year) {
        return Response.ok(analyticsService.getMonthlyRevenue(year)).build();
    }

    @GET
    @Path("/bookings/status-distribution")
    public Response getBookingStatusDistribution() {
        return Response.ok(analyticsService.getBookingStatusDistribution()).build();
    }

    @GET
    @Path("/cancellation-rate")
    public Response getCancellationRate() {
        double rate = analyticsService.getCancellationRate();
        return Response.ok(Map.of("cancellationRate", rate)).build();
    }
}
```

### Step 2.3: Install Chart.js in Frontend

```bash
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application
npm install chart.js react-chartjs-2
```

### Step 2.4: Create Analytics API Functions

Add to `ApiFunctions.js`:

```javascript
export async function getOccupancyRate(startDate, endDate) {
    try {
        const result = await api.get(`/analytics/occupancy?startDate=${startDate}&endDate=${endDate}`, {
            headers: getHeader()
        })
        return result.data
    } catch (error) {
        throw new Error(`Error fetching occupancy rate: ${error.message}`)
    }
}

export async function getRevenueStatistics() {
    try {
        const result = await api.get('/analytics/revenue', {
            headers: getHeader()
        })
        return result.data
    } catch (error) {
        throw new Error(`Error fetching revenue statistics: ${error.message}`)
    }
}

export async function getMonthlyRevenue(year) {
    try {
        const result = await api.get(`/analytics/revenue/monthly?year=${year}`, {
            headers: getHeader()
        })
        return result.data
    } catch (error) {
        throw new Error(`Error fetching monthly revenue: ${error.message}`)
    }
}

export async function getBookingStatusDistribution() {
    try {
        const result = await api.get('/analytics/bookings/status-distribution', {
            headers: getHeader()
        })
        return result.data
    } catch (error) {
        throw new Error(`Error fetching booking distribution: ${error.message}`)
    }
}
```

### Step 2.5: Create Analytics Dashboard Component

Create `Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application/src/components/admin/Analytics.jsx`:

```javascript
import React, { useState, useEffect } from "react"
import { Line, Bar, Pie } from "react-chartjs-2"
import {
    Chart as ChartJS,
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    BarElement,
    ArcElement,
    Title,
    Tooltip,
    Legend
} from 'chart.js'
import { getOccupancyRate, getRevenueStatistics, getMonthlyRevenue, getBookingStatusDistribution } from "../utils/ApiFunctions"

ChartJS.register(
    CategoryScale,
    LinearScale,
    PointElement,
    LineElement,
    BarElement,
    ArcElement,
    Title,
    Tooltip,
    Legend
)

const Analytics = () => {
    const [occupancyData, setOccupancyData] = useState(null)
    const [revenueStats, setRevenueStats] = useState(null)
    const [monthlyRevenue, setMonthlyRevenue] = useState([])
    const [statusDistribution, setStatusDistribution] = useState({})
    const [isLoading, setIsLoading] = useState(true)

    useEffect(() => {
        fetchAnalytics()
    }, [])

    const fetchAnalytics = async () => {
        try {
            const startDate = new Date()
            startDate.setDate(startDate.getDate() - 30)
            const endDate = new Date()

            const [occupancy, revenue, monthly, distribution] = await Promise.all([
                getOccupancyRate(startDate.toISOString().split('T')[0], endDate.toISOString().split('T')[0]),
                getRevenueStatistics(),
                getMonthlyRevenue(2026),
                getBookingStatusDistribution()
            ])

            setOccupancyData(occupancy)
            setRevenueStats(revenue)
            setMonthlyRevenue(monthly)
            setStatusDistribution(distribution)
            setIsLoading(false)
        } catch (error) {
            console.error("Error fetching analytics:", error)
            setIsLoading(false)
        }
    }

    // Chart configurations
    const monthlyRevenueChartData = {
        labels: monthlyRevenue.map(m => `Month ${m.month}`),
        datasets: [{
            label: 'Monthly Revenue ($)',
            data: monthlyRevenue.map(m => m.revenue),
            backgroundColor: 'rgba(102, 126, 234, 0.6)',
            borderColor: 'rgba(102, 126, 234, 1)',
            borderWidth: 2
        }]
    }

    const statusDistributionChartData = {
        labels: Object.keys(statusDistribution),
        datasets: [{
            data: Object.values(statusDistribution),
            backgroundColor: [
                '#FF9800',
                '#4CAF50',
                '#2196F3',
                '#9C27B0',
                '#F44336',
                '#607D8B'
            ]
        }]
    }

    if (isLoading) {
        return <div className="text-center py-5">Loading analytics...</div>
    }

    return (
        <div style={{ padding: "2rem", background: "#f8f9fa", minHeight: "100vh" }}>
            <h1 className="mb-4">Analytics Dashboard</h1>

            {/* KPI Cards */}
            <div className="row g-4 mb-4">
                <div className="col-md-3">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <h6 className="text-muted">Occupancy Rate</h6>
                            <h2>{occupancyData?.occupancyRate.toFixed(1)}%</h2>
                        </div>
                    </div>
                </div>
                <div className="col-md-3">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <h6 className="text-muted">Total Revenue</h6>
                            <h2>${revenueStats?.totalRevenue}</h2>
                        </div>
                    </div>
                </div>
                <div className="col-md-3">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <h6 className="text-muted">Total Bookings</h6>
                            <h2>{revenueStats?.totalBookings}</h2>
                        </div>
                    </div>
                </div>
                <div className="col-md-3">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <h6 className="text-muted">Avg Booking Value</h6>
                            <h2>${revenueStats?.averageBookingValue}</h2>
                        </div>
                    </div>
                </div>
            </div>

            {/* Charts */}
            <div className="row g-4">
                <div className="col-md-8">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <h5>Monthly Revenue</h5>
                            <Bar data={monthlyRevenueChartData} />
                        </div>
                    </div>
                </div>
                <div className="col-md-4">
                    <div className="card border-0 shadow-sm">
                        <div className="card-body">
                            <h5>Booking Status Distribution</h5>
                            <Pie data={statusDistributionChartData} />
                        </div>
                    </div>
                </div>
            </div>
        </div>
    )
}

export default Analytics
```

### Step 2.6: Add Analytics Route to Admin Dashboard

Update `Admin.jsx` to include Analytics component.

---

## Task 3: Write Unit Tests (6-8 hours)

### Step 3.1: Backend JUnit Tests

Create `backend-javaee/src/test/java/com/hotel/ejb/BookingServiceBeanTest.java`:

```java
package com.hotel.ejb;

import com.hotel.entity.Booking;
import com.hotel.entity.Room;
import com.hotel.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import javax.persistence.EntityManager;
import javax.persistence.TypedQuery;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BookingServiceBeanTest {

    @Mock
    private EntityManager em;

    @Mock
    private RoomServiceBean roomService;

    @Mock
    private EmailServiceBean emailService;

    @Mock
    private QRCodeServiceBean qrCodeService;

    @InjectMocks
    private BookingServiceBean bookingService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testFindAllBookings() {
        // Arrange
        TypedQuery<Booking> query = mock(TypedQuery.class);
        List<Booking> expectedBookings = Arrays.asList(new Booking(), new Booking());
        
        when(em.createNamedQuery("Booking.findAll", Booking.class)).thenReturn(query);
        when(query.getResultList()).thenReturn(expectedBookings);

        // Act
        List<Booking> result = bookingService.findAllBookings();

        // Assert
        assertEquals(2, result.size());
        verify(em).createNamedQuery("Booking.findAll", Booking.class);
    }

    @Test
    void testCalculateTotalPrice() {
        // Test price calculation logic
        Room room = new Room();
        room.setRoomPrice(new BigDecimal("100.00"));
        
        LocalDate checkIn = LocalDate.of(2026, 2, 1);
        LocalDate checkOut = LocalDate.of(2026, 2, 5);
        
        // 4 nights * $100 = $400
        BigDecimal expected = new BigDecimal("400.00");
        
        // Add test logic here
    }

    // Add more tests for other methods
}
```

### Step 3.2: Frontend Jest Tests

Create `Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application/src/components/booking/__tests__/BookingForm.test.jsx`:

```javascript
import { render, screen, fireEvent } from '@testing-library/react'
import BookingForm from '../BookingForm'

describe('BookingForm', () => {
    test('renders booking form', () => {
        render(<BookingForm />)
        expect(screen.getByText(/guest information/i)).toBeInTheDocument()
    })

    test('validates required fields', () => {
        render(<BookingForm />)
        const submitButton = screen.getByRole('button', { name: /book now/i })
        fireEvent.click(submitButton)
        // Add validation assertions
    })

    // Add more tests
})
```

---

## Task 4: Create UML Diagrams (3-4 hours)

### Step 4.1: Install PlantUML

```bash
# Install PlantUML CLI or use online editor
# https://www.plantuml.com/plantuml/uml/
```

### Step 4.2: Create Use Case Diagram

Create `docs/uml/use-case-diagram.puml`:

```plantuml
@startuml
left to right direction
actor Guest as g
actor Admin as a
actor System as s

rectangle "Hotel Booking System" {
    usecase "Register Account" as UC1
    usecase "Login" as UC2
    usecase "Search Rooms" as UC3
    usecase "Book Room" as UC4
    usecase "Make Payment" as UC5
    usecase "Receive Confirmation" as UC6
    usecase "Cancel Booking" as UC7
    usecase "Manage Bookings" as UC8
    usecase "View Analytics" as UC9
    usecase "Manage Rooms" as UC10
    usecase "Send Reminders" as UC11
}

g --> UC1
g --> UC2
g --> UC3
g --> UC4
g --> UC5
g --> UC6
g --> UC7

a --> UC2
a --> UC8
a --> UC9
a --> UC10

s --> UC11

UC4 ..> UC5 : <<include>>
UC5 ..> UC6 : <<include>>
@enduml
```

### Step 4.3: Create Class Diagram

Create `docs/uml/class-diagram.puml`:

```plantuml
@startuml
class User {
    -Long id
    -String username
    -String email
    -String password
    -String firstName
    -String lastName
    +login()
    +register()
}

class Role {
    -Long id
    -String name
}

class Room {
    -Long id
    -String roomType
    -BigDecimal roomPrice
    -String description
    -byte[] photo
    +isAvailable()
}

class Booking {
    -Long id
    -LocalDate checkInDate
    -LocalDate checkOutDate
    -String guestFullName
    -String guestEmail
    -Integer numOfAdults
    -Integer numOfChildren
    -String bookingConfirmationCode
    -BookingStatus status
    -BigDecimal totalPrice
}

class Payment {
    -Long id
    -BigDecimal amount
    -PaymentMethod method
    -PaymentStatus status
    -String transactionId
}

enum BookingStatus {
    PENDING
    CONFIRMED
    CHECKED_IN
    CHECKED_OUT
    CANCELLED
    NO_SHOW
}

User "1" -- "*" Role
User "1" -- "*" Booking
Room "1" -- "*" Booking
Booking "1" -- "1" Payment
Booking -- BookingStatus
@enduml
```

### Step 4.4: Create Activity Diagram

Create `docs/uml/booking-activity-diagram.puml`:

```plantuml
@startuml
start
:User searches for rooms;
:System displays available rooms;
:User selects room and dates;
if (Room available?) then (yes)
    :User fills booking form;
    :User enters payment details;
    if (Payment successful?) then (yes)
        :System creates booking;
        :System generates confirmation code;
        :System sends confirmation email;
        :System generates QR code;
        :Display success message;
    else (no)
        :Display payment error;
    endif
else (no)
    :Display "Room not available";
endif
stop
@enduml
```

### Step 4.5: Generate Diagrams

```bash
# Generate PNG from PlantUML files
plantuml docs/uml/*.puml
```

---

## Deployment Checklist

- [ ] Rebuild backend with new analytics endpoints
- [ ] Install Chart.js in frontend
- [ ] Test all analytics endpoints
- [ ] Run unit tests
- [ ] Generate UML diagrams
- [ ] Update API documentation
- [ ] Test Swagger UI
- [ ] Final deployment test

---

## Estimated Timeline

- **Swagger Completion**: 2 hours
- **Analytics Dashboard**: 4-6 hours
- **Unit Tests**: 6-8 hours
- **UML Diagrams**: 3-4 hours

**Total**: 15-20 hours of development work

---

**Next Steps**: Start with completing Swagger annotations, then implement analytics dashboard, followed by tests and diagrams.
