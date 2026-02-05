# UML Diagrams - Hotel Booking System

This directory contains PlantUML diagrams documenting the system architecture and workflows.

## Diagrams

### 1. Use Case Diagram (`use-case-diagram.puml`)
Shows the interactions between actors (Guest, Registered User, Administrator) and the system use cases.

**Key Features:**
- Guest browsing and searching
- User registration and booking
- Admin room and booking management
- Analytics and reporting
- Email notifications

### 2. Class Diagram (`class-diagram.puml`)
Comprehensive class diagram showing:
- **Entity Classes**: User, Role, Room, Booking, Payment, EmailLog
- **Enums**: BookingStatus, PaymentMethod, PaymentStatus, EmailType, EmailStatus
- **Service Beans (EJB)**: UserServiceBean, RoomServiceBean, BookingServiceBean, PaymentServiceBean, EmailServiceBean, QRCodeServiceBean, AnalyticsServiceBean
- **REST Resources**: AuthResource, UserResource, RoomResource, BookingResource, AnalyticsResource
- **Security Components**: JWTUtil, JWTFilter, RoleFilter
- **Relationships**: Associations, dependencies, and inheritance

### 3. Activity Diagrams

#### Booking Flow (`activity-booking-flow.puml`)
Complete booking process from room selection to confirmation:
1. User browses and selects room
2. Authentication check
3. Booking form submission
4. Availability validation
5. Payment processing
6. QR code generation
7. Email confirmation

#### Admin Management (`activity-admin-management.puml`)
Administrator workflows:
- **Room Management**: Add, edit, delete rooms
- **Booking Management**: Confirm, check-in, check-out, cancel, mark no-show
- **Analytics**: Occupancy rate, revenue statistics, booking distribution
- **Reports**: Export to CSV

### 4. Sequence Diagram (`sequence-booking-process.puml`)
Detailed interaction flow for the booking process showing:
- Frontend-Backend communication
- Service layer interactions
- Database operations
- Payment processing
- Email and QR code generation

## Viewing the Diagrams

### Online Viewers
1. **PlantUML Online Server**: http://www.plantuml.com/plantuml/uml/
2. **PlantText**: https://www.planttext.com/

### VS Code Extension
Install the "PlantUML" extension by jebbs:
```bash
code --install-extension jebbs.plantuml
```

### Command Line
Install PlantUML and generate PNG/SVG:
```bash
# Install PlantUML (requires Java)
# On Windows with Chocolatey:
choco install plantuml

# Generate diagrams
plantuml use-case-diagram.puml
plantuml class-diagram.puml
plantuml activity-booking-flow.puml
plantuml activity-admin-management.puml
plantuml sequence-booking-process.puml
```

### Docker
```bash
docker run -v $(pwd):/data plantuml/plantuml *.puml
```

## Diagram Standards

All diagrams follow PlantUML syntax and conventions:
- Clear naming conventions
- Proper stereotypes for components
- Comprehensive notes for complex logic
- Consistent styling and layout

## Integration with Documentation

These diagrams are referenced in:
- Project requirements documentation
- API documentation (Swagger)
- Developer onboarding guides
- System architecture documentation
