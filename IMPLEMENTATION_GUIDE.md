# Implementation Guide: Addressing Project Gaps

This guide provides step-by-step instructions to address the critical gaps identified in the audit.

---

## 1. Migration to Java EE 8 with EJB

### Step 1.1: Update Project Structure
```xml
<!-- pom.xml changes -->
<properties>
    <java.version>11</java.version>
    <maven.compiler.source>11</maven.compiler.source>
    <maven.compiler.target>11</maven.compiler.target>
    <jakartaee.version>8.0.0</jakartaee.version>
</properties>

<dependencies>
    <!-- Jakarta EE 8 API -->
    <dependency>
        <groupId>jakarta.platform</groupId>
        <artifactId>jakarta.jakartaee-api</artifactId>
        <version>8.0.0</version>
        <scope>provided</scope>
    </dependency>
    
    <!-- EJB API -->
    <dependency>
        <groupId>jakarta.ejb</groupId>
        <artifactId>jakarta.ejb-api</artifactId>
        <version>3.2.6</version>
        <scope>provided</scope>
    </dependency>
    
    <!-- JPA -->
    <dependency>
        <groupId>jakarta.persistence</groupId>
        <artifactId>jakarta.persistence-api</artifactId>
        <version>2.2.3</version>
        <scope>provided</scope>
    </dependency>
</dependencies>
```

### Step 1.2: Convert Service to EJB
```java
// Before: @Service
@Service
@RequiredArgsConstructor
public class BookingService implements IBookingService {
    // ...
}

// After: EJB Stateless Bean
@Stateless
public class BookingServiceBean implements IBookingService {
    @PersistenceContext(unitName = "hotelBookingPU")
    private EntityManager em;
    
    @EJB
    private RoomServiceBean roomService;
    
    // Inject repository or use EntityManager directly
    // ...
}
```

### Step 1.3: Application Server Setup
- Use Payara Server 5 (Java EE 8 compatible)
- Or WildFly 20+ (Jakarta EE 8 compatible)
- Configure datasource in application server

---

## 2. Implementing JAX-RS REST API

### Step 2.1: Add Dependencies
```xml
<!-- JAX-RS Implementation (Jersey) -->
<dependency>
    <groupId>org.glassfish.jersey.containers</groupId>
    <artifactId>jersey-container-servlet</artifactId>
    <version>2.35</version>
</dependency>
<dependency>
    <groupId>org.glassfish.jersey.inject</groupId>
    <artifactId>jersey-hk2</artifactId>
    <version>2.35</version>
</dependency>
<dependency>
    <groupId>org.glassfish.jersey.media</groupId>
    <artifactId>jersey-media-json-binding</artifactId>
    <version>2.35</version>
</dependency>
```

### Step 2.2: Create Application Configuration
```java
@ApplicationPath("/api")
public class HotelBookingApplication extends Application {
    @Override
    public Set<Class<?>> getClasses() {
        Set<Class<?>> classes = new HashSet<>();
        classes.add(BookingResource.class);
        classes.add(RoomResource.class);
        classes.add(AuthResource.class);
        return classes;
    }
}
```

### Step 2.3: Convert Controller to JAX-RS Resource
```java
// Before: Spring MVC
@RestController
@RequestMapping("/bookings")
public class BookingController {
    // ...
}

// After: JAX-RS
@Path("/bookings")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class BookingResource {
    
    @EJB
    private BookingServiceBean bookingService;
    
    @GET
    @Path("/all-bookings")
    @RolesAllowed("ADMIN")
    public Response getAllBookings() {
        List<BookingResponse> bookings = bookingService.getAllBookings();
        return Response.ok(bookings).build();
    }
    
    @POST
    @Path("/room/{roomId}/booking")
    public Response saveBooking(
            @PathParam("roomId") Long roomId,
            BookedRoom bookingRequest) {
        try {
            String confirmationCode = bookingService.saveBooking(roomId, bookingRequest);
            return Response.ok(confirmationCode).build();
        } catch (InvalidBookingRequestException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage()).build();
        }
    }
}
```

---

## 3. Swagger/OpenAPI Documentation

### Step 3.1: Add Swagger Dependencies
```xml
<dependency>
    <groupId>io.swagger.core.v3</groupId>
    <artifactId>swagger-jaxrs2</artifactId>
    <version>2.2.8</version>
</dependency>
<dependency>
    <groupId>io.swagger.core.v3</groupId>
    <artifactId>swagger-jaxrs2-servlet-initializer</artifactId>
    <version>2.2.8</version>
</dependency>
```

### Step 3.2: Configure Swagger
```java
@ApplicationPath("/api")
public class HotelBookingApplication extends Application {
    // ... existing code
    
    @Override
    public Map<String, Object> getProperties() {
        Map<String, Object> properties = new HashMap<>();
        properties.put("jersey.config.server.provider.classnames",
                "io.swagger.v3.jaxrs2.integration.resources.OpenApiResource");
        return properties;
    }
}
```

### Step 3.3: Annotate Resources
```java
@Path("/bookings")
@Tag(name = "Bookings", description = "Booking management API")
@Produces(MediaType.APPLICATION_JSON)
public class BookingResource {
    
    @GET
    @Path("/all-bookings")
    @Operation(
        summary = "Get all bookings",
        description = "Retrieve all bookings (Admin only)",
        responses = {
            @ApiResponse(responseCode = "200", description = "Success"),
            @ApiResponse(responseCode = "403", description = "Forbidden")
        }
    )
    @RolesAllowed("ADMIN")
    public Response getAllBookings() {
        // ...
    }
}
```

---

## 4. JavaMail Implementation

### Step 4.1: Add Dependencies
```xml
<dependency>
    <groupId>jakarta.mail</groupId>
    <artifactId>jakarta.mail-api</artifactId>
    <version>1.6.7</version>
</dependency>
<dependency>
    <groupId>com.sun.mail</groupId>
    <artifactId>jakarta.mail</artifactId>
    <version>1.6.7</version>
</dependency>
<!-- QR Code Generation -->
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>core</artifactId>
    <version>3.5.1</version>
</dependency>
<dependency>
    <groupId>com.google.zxing</groupId>
    <artifactId>javase</artifactId>
    <version>3.5.1</version>
</dependency>
```

### Step 4.2: Create Email Service EJB
```java
@Stateless
public class EmailServiceBean {
    
    @Resource(name = "mail/hotelBookingMail")
    private Session mailSession;
    
    public void sendBookingConfirmation(BookedRoom booking) {
        try {
            MimeMessage message = new MimeMessage(mailSession);
            message.setFrom(new InternetAddress("noreply@hotel.com"));
            message.setRecipients(Message.RecipientType.TO,
                    InternetAddress.parse(booking.getGuestEmail()));
            message.setSubject("Booking Confirmation - " + booking.getBookingConfirmationCode());
            
            // Generate QR Code
            String qrCodeData = generateQRCode(booking);
            
            // Create HTML email with QR code
            String htmlContent = buildConfirmationEmail(booking, qrCodeData);
            message.setContent(htmlContent, "text/html; charset=utf-8");
            
            Transport.send(message);
        } catch (MessagingException e) {
            throw new EmailException("Failed to send confirmation email", e);
        }
    }
    
    private String generateQRCode(BookedRoom booking) {
        try {
            String qrData = "BOOKING:" + booking.getBookingConfirmationCode();
            QRCodeWriter qrCodeWriter = new QRCodeWriter();
            BitMatrix bitMatrix = qrCodeWriter.encode(qrData, BarcodeFormat.QR_CODE, 200, 200);
            
            // Convert to base64 image
            ByteArrayOutputStream pngOutputStream = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(bitMatrix, "PNG", pngOutputStream);
            byte[] pngData = pngOutputStream.toByteArray();
            return Base64.getEncoder().encodeToString(pngData);
        } catch (Exception e) {
            throw new EmailException("Failed to generate QR code", e);
        }
    }
    
    private String buildConfirmationEmail(BookedRoom booking, String qrCode) {
        return "<html><body>" +
                "<h2>Booking Confirmation</h2>" +
                "<p>Dear " + booking.getGuestFullName() + ",</p>" +
                "<p>Your booking has been confirmed!</p>" +
                "<p><strong>Confirmation Code:</strong> " + booking.getBookingConfirmationCode() + "</p>" +
                "<p><strong>Check-in:</strong> " + booking.getCheckInDate() + "</p>" +
                "<p><strong>Check-out:</strong> " + booking.getCheckOutDate() + "</p>" +
                "<img src='data:image/png;base64," + qrCode + "' alt='QR Code' />" +
                "</body></html>";
    }
}
```

### Step 4.3: Configure Mail Session (in application server)
```xml
<!-- In Payara/WildFly configuration -->
<mail-resource 
    jndi-name="mail/hotelBookingMail"
    mail-user="your-email@gmail.com"
    mail-password="your-password"
    from="noreply@hotel.com"
    host="smtp.gmail.com"
    port="587">
    <property name="mail.smtp.auth" value="true"/>
    <property name="mail.smtp.starttls.enable" value="true"/>
</mail-resource>
```

---

## 5. Quartz Scheduler for Reminders

### Step 5.1: Add Dependencies
```xml
<dependency>
    <groupId>org.quartz-scheduler</groupId>
    <artifactId>quartz</artifactId>
    <version>2.3.2</version>
</dependency>
```

### Step 5.2: Create Reminder Job
```java
@Stateless
public class BookingReminderJob implements Job {
    
    @EJB
    private BookingServiceBean bookingService;
    
    @EJB
    private EmailServiceBean emailService;
    
    @Override
    public void execute(JobExecutionContext context) throws JobExecutionException {
        // Find bookings with check-in tomorrow
        LocalDate tomorrow = LocalDate.now().plusDays(1);
        List<BookedRoom> upcomingBookings = bookingService.findBookingsByCheckInDate(tomorrow);
        
        for (BookedRoom booking : upcomingBookings) {
            emailService.sendReminderEmail(booking);
        }
    }
}
```

### Step 5.3: Schedule the Job
```java
@Startup
@Singleton
public class ReminderScheduler {
    
    @Resource
    private TimerService timerService;
    
    @EJB
    private BookingReminderJob reminderJob;
    
    @PostConstruct
    public void init() {
        // Schedule daily at 9 AM
        ScheduleExpression schedule = new ScheduleExpression()
                .hour("9")
                .minute("0");
        timerService.createCalendarTimer(schedule, new TimerConfig());
    }
    
    @Timeout
    public void sendReminders(Timer timer) {
        reminderJob.execute(null);
    }
}
```

---

## 6. Payment Simulation

### Step 6.1: Create Payment Model
```java
@Entity
public class Payment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    private String cardNumber; // Masked
    private String cardHolderName;
    private String expiryDate;
    private BigDecimal amount;
    private String transactionId;
    private PaymentStatus status;
    private LocalDateTime timestamp;
    
    @ManyToOne
    private BookedRoom booking;
    
    // Getters and setters
}
```

### Step 6.2: Implement Payment Service
```java
@Stateless
public class PaymentServiceBean {
    
    @PersistenceContext
    private EntityManager em;
    
    public PaymentResult processPayment(PaymentRequest request, BookedRoom booking) {
        // Validate card
        if (!isValidCard(request.getCardNumber())) {
            return PaymentResult.failed("Invalid card number");
        }
        
        if (!isValidExpiry(request.getExpiryDate())) {
            return PaymentResult.failed("Card expired");
        }
        
        // Simulate payment processing
        String transactionId = generateTransactionId();
        
        // Log payment (secure - no full card number)
        Payment payment = new Payment();
        payment.setCardNumber(maskCardNumber(request.getCardNumber()));
        payment.setCardHolderName(request.getCardHolderName());
        payment.setExpiryDate(request.getExpiryDate());
        payment.setAmount(booking.getTotalAmount());
        payment.setTransactionId(transactionId);
        payment.setStatus(PaymentStatus.SUCCESS);
        payment.setTimestamp(LocalDateTime.now());
        payment.setBooking(booking);
        
        em.persist(payment);
        
        return PaymentResult.success(transactionId);
    }
    
    private boolean isValidCard(String cardNumber) {
        // Luhn algorithm validation
        return luhnCheck(cardNumber.replaceAll("\\s", ""));
    }
    
    private String maskCardNumber(String cardNumber) {
        // Mask all but last 4 digits
        if (cardNumber.length() <= 4) return cardNumber;
        return "****-****-****-" + cardNumber.substring(cardNumber.length() - 4);
    }
    
    private String generateTransactionId() {
        return "TXN" + System.currentTimeMillis();
    }
}
```

---

## 7. Manager Dashboard Analytics

### Step 7.1: Add Chart Library (Frontend)
```bash
npm install recharts
```

### Step 7.2: Create Analytics Endpoint
```java
@Path("/analytics")
@Stateless
public class AnalyticsResource {
    
    @EJB
    private BookingServiceBean bookingService;
    
    @GET
    @Path("/occupancy-rate")
    public Response getOccupancyRate(
            @QueryParam("startDate") String startDate,
            @QueryParam("endDate") String endDate) {
        
        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);
        
        OccupancyData data = bookingService.calculateOccupancyRate(start, end);
        return Response.ok(data).build();
    }
    
    @GET
    @Path("/revenue")
    public Response getRevenue(
            @QueryParam("period") String period) {
        RevenueData data = bookingService.calculateRevenue(period);
        return Response.ok(data).build();
    }
}
```

### Step 7.3: Frontend Dashboard Component
```jsx
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend } from 'recharts';

const AnalyticsDashboard = () => {
    const [occupancyData, setOccupancyData] = useState([]);
    
    useEffect(() => {
        fetchOccupancyData();
    }, []);
    
    return (
        <div>
            <h2>Occupancy Rate</h2>
            <LineChart width={800} height={400} data={occupancyData}>
                <CartesianGrid strokeDasharray="3 3" />
                <XAxis dataKey="date" />
                <YAxis />
                <Tooltip />
                <Legend />
                <Line type="monotone" dataKey="occupancy" stroke="#8884d8" />
            </LineChart>
        </div>
    );
};
```

---

## 8. Unit Testing

### Step 8.1: Backend Tests
```java
public class BookingServiceBeanTest {
    
    @EJB
    private BookingServiceBean bookingService;
    
    @Test
    public void testSaveBooking() {
        BookedRoom booking = new BookedRoom();
        booking.setCheckInDate(LocalDate.now().plusDays(1));
        booking.setCheckOutDate(LocalDate.now().plusDays(3));
        booking.setGuestEmail("test@example.com");
        
        String confirmationCode = bookingService.saveBooking(1L, booking);
        
        assertNotNull(confirmationCode);
        assertTrue(confirmationCode.length() > 0);
    }
    
    @Test
    public void testRoomAvailability() {
        // Test availability logic
    }
}
```

### Step 8.2: Frontend Tests
```javascript
// BookingForm.test.jsx
import { render, screen, fireEvent } from '@testing-library/react';
import BookingForm from './BookingForm';

describe('BookingForm', () => {
    test('validates check-in date', () => {
        render(<BookingForm roomId={1} />);
        const checkInInput = screen.getByLabelText('Check-in Date');
        fireEvent.change(checkInInput, { target: { value: '2023-01-01' } });
        // Assert validation
    });
});
```

---

## 9. UML Diagrams (PlantUML)

### Use Case Diagram
```plantuml
@startuml
left to right direction
actor User
actor Admin
rectangle HotelBookingSystem {
    User --> (Book Room)
    User --> (View Bookings)
    User --> (Cancel Booking)
    Admin --> (Manage Rooms)
    Admin --> (View All Bookings)
    Admin --> (View Analytics)
    Admin --> (Export Reports)
}
@enduml
```

### Class Diagram
```plantuml
@startuml
class Room {
    -Long id
    -String roomType
    -BigDecimal roomPrice
    -byte[] photo
    +addBooking()
    +removeBooking()
}

class BookedRoom {
    -Long bookingId
    -LocalDate checkInDate
    -LocalDate checkOutDate
    -String guestEmail
    -String bookingConfirmationCode
}

class BookingServiceBean {
    +saveBooking()
    +cancelBooking()
    +getAllBookings()
}

Room "1" --> "*" BookedRoom
BookingServiceBean --> Room
BookingServiceBean --> BookedRoom
@enduml
```

---

## 10. Docker Configuration Updates

### Updated docker-compose.yml
```yaml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: root
      MYSQL_DATABASE: hotel_booking
    ports:
      - "3306:3306"
  
  payara:
    image: payara/server-full:5.2022.1-jdk11
    ports:
      - "8080:8080"
      - "4848:4848"
    depends_on:
      - mysql
    volumes:
      - ./deployments:/opt/payara/deployments
  
  frontend:
    build: ./frontend
    ports:
      - "3000:80"
    depends_on:
      - payara
```

---

## Priority Implementation Order

1. **Week 1-2:** Java EE 8 + EJB migration
2. **Week 2-3:** JAX-RS implementation + Swagger
3. **Week 3-4:** JavaMail + QR Codes + Quartz
4. **Week 4-5:** Payment simulation
5. **Week 5-6:** Analytics dashboard
6. **Week 6-7:** Unit tests
7. **Week 7:** UML diagrams
8. **Week 8:** Final polish and documentation

---

This guide provides a roadmap for addressing all critical gaps. Start with Phase 1 (technology migration) as it's foundational for everything else.
