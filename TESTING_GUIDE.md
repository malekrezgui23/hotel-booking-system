# 🧪 Complete Testing Guide - Hotel Booking Application

## 📋 Pre-Testing Checklist

### ✅ Verify Services are Running

```bash
# Check Docker containers
docker-compose ps

# Expected output:
# - hotel-booking-mysql: Up (healthy)
# - hotel-booking-backend: Up
```

### ✅ Service URLs
- **Backend API:** http://localhost:8081/hotel-booking/api
- **Frontend:** http://localhost:5173 (Vite dev server)
- **MySQL:** localhost:3306
- **Payara Admin:** http://localhost:4848

---

## 🎯 Testing Roadmap

We'll test in this order:
1. **Backend Health Check** - Verify API is responding
2. **Authentication Flow** - Register → Login → JWT
3. **Room Management** - CRUD operations
4. **Booking Flow** - Search → Book → Payment
5. **Admin Features** - Analytics, Booking Management
6. **Email System** - Confirmation emails
7. **Scheduled Jobs** - Quartz scheduler
8. **Swagger Documentation** - OpenAPI spec

---

## 1️⃣ Backend Health Check

### Test Backend is Running

Open your browser or use curl:

```bash
# Test 1: Check if backend responds
curl http://localhost:8081/hotel-booking/api/rooms

# Expected: JSON array of rooms (might be empty initially)
```

**✅ Success:** You get a JSON response (even if empty array `[]`)  
**❌ Failure:** Connection refused or 404 error

### Test Database Connection

```bash
# Test 2: Check room types endpoint
curl http://localhost:8081/hotel-booking/api/rooms/types

# Expected: Array of room types
# ["Deluxe Single Room", "Standard Single Room", ...]
```

---

## 2️⃣ Authentication Flow Testing

### Step 1: Register a New User

**Using Browser (Recommended):**
1. Open http://localhost:5173
2. Click "Sign Up" in navbar
3. Fill the registration form:
   - First Name: `Test`
   - Last Name: `User`
   - Email: `test@example.com`
   - Username: `testuser`
   - Password: `Test123!`
   - Phone: `+1234567890`
4. Click "Register"

**Using curl:**
```bash
curl -X POST http://localhost:8081/hotel-booking/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Test",
    "lastName": "User",
    "email": "test@example.com",
    "username": "testuser",
    "password": "Test123!",
    "phoneNumber": "+1234567890"
  }'
```

**✅ Success:** Status 201, message "User registered successfully"  
**❌ Failure:** 409 if email/username exists

### Step 2: Login

**Using Browser:**
1. Click "Login" in navbar
2. Enter:
   - Username: `testuser`
   - Password: `Test123!`
3. Click "Login"

**Using curl:**
```bash
curl -X POST http://localhost:8081/hotel-booking/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test123!"
  }'
```

**✅ Success:** You get a JWT token in response  
**Save this token** - you'll need it for authenticated requests!

**Response example:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "userId": 1,
  "username": "testuser",
  "email": "test@example.com",
  "roles": [{"id": 2, "name": "ROLE_USER"}]
}
```

### Step 3: Verify JWT Token Works

**Using curl (replace YOUR_TOKEN):**
```bash
curl http://localhost:8081/hotel-booking/api/users/1 \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**✅ Success:** You get user details  
**❌ Failure:** 401 Unauthorized

---

## 3️⃣ Room Management Testing

### Test 1: View All Rooms

**Browser:** Navigate to http://localhost:5173/browse-all-rooms

**curl:**
```bash
curl http://localhost:8081/hotel-booking/api/rooms
```

**✅ Success:** List of rooms displayed

### Test 2: Filter Rooms by Category

**Browser:**
1. Go to "Browse Rooms"
2. Click category buttons: ALL, SINGLE, DOUBLE, EXTENDED
3. Verify filtering works

### Test 3: Add a New Room (Admin Only)

**First, create an admin user:**

```bash
# 1. Register admin user
curl -X POST http://localhost:8081/hotel-booking/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "firstName": "Admin",
    "lastName": "User",
    "email": "admin@hotel.com",
    "username": "admin",
    "password": "Admin123!",
    "phoneNumber": "+1234567890"
  }'

# 2. You need to manually add ROLE_ADMIN in database
# Connect to MySQL and run:
# INSERT INTO user_roles (user_id, role_id) VALUES (2, 1);
# (Assuming user_id=2 for admin, role_id=1 for ROLE_ADMIN)
```

**Browser (as admin):**
1. Login as admin
2. Go to "Admin" → "Manage Rooms"
3. Click "Add Room"
4. Fill form:
   - Room Type: Select from dropdown (e.g., "Deluxe Single Room")
   - Room Price: `150.00`
   - Photo: Upload an image
5. Click "Save Room"

**✅ Success:** Room added, appears in room list

### Test 4: Search Available Rooms

**Browser:**
1. Go to home page
2. Use "Find Available Rooms" section
3. Select:
   - Check-in date: Tomorrow
   - Check-out date: Day after tomorrow
   - Room type: "Deluxe Single Room"
4. Click "Search"

**curl:**
```bash
curl "http://localhost:8081/hotel-booking/api/rooms/available-by-date?checkInDate=2026-02-06&checkOutDate=2026-02-08&roomType=Deluxe%20Single%20Room"
```

**✅ Success:** Available rooms displayed

---

## 4️⃣ Booking Flow Testing

### Complete Booking Process

**Browser (Full Flow):**

1. **Search for Room:**
   - Home page → "Find Available Rooms"
   - Select dates and room type
   - Click "Search"

2. **Select Room:**
   - Click "Book Now" on a room card
   - Or click "View Details" → "Book Room"

3. **Fill Booking Form:**
   - Guest Full Name: `John Doe`
   - Guest Email: `john@example.com`
   - Check-in: Select date
   - Check-out: Select date
   - Number of Adults: `2`
   - Number of Children: `1`
   - Click "Continue"

4. **Review Booking Summary:**
   - Verify details
   - See total price calculation
   - Click "Proceed to Payment"

5. **Payment:**
   - Card Number: `4532015112830366` (valid test card)
   - Expiry: `12/28`
   - CVV: `123`
   - Cardholder: `John Doe`
   - Click "Confirm Payment"

6. **Confirmation:**
   - See booking confirmation
   - Note the confirmation code
   - Check email for confirmation (if SMTP configured)

**✅ Success Indicators:**
- Booking confirmation page appears
- Confirmation code displayed
- Email sent (check logs if SMTP not configured)
- Booking appears in "My Bookings"

### Test 5: View Booking by Confirmation Code

**Browser:**
1. Go to "Find My Booking"
2. Enter confirmation code
3. Enter email used for booking
4. Click "Find Booking"

**curl:**
```bash
curl "http://localhost:8081/hotel-booking/api/bookings/confirmation/YOUR_CONFIRMATION_CODE"
```

**✅ Success:** Booking details displayed

---

## 5️⃣ Admin Features Testing

### Test 1: View All Bookings

**Browser (as admin):**
1. Login as admin
2. Go to "Admin" → "Manage Bookings"
3. View bookings table

**Features to test:**
- ✅ Search by name/email/confirmation code
- ✅ Filter by status (dropdown)
- ✅ Pagination (if >10 bookings)
- ✅ Export to CSV button

### Test 2: Manage Booking Status

**Browser:**
1. In "Manage Bookings" page
2. Find a PENDING booking
3. Click "Confirm" button
4. Verify status changes to CONFIRMED

**Test all status transitions:**
- PENDING → CONFIRMED (Confirm button)
- CONFIRMED → CHECKED_IN (Check In button)
- CHECKED_IN → CHECKED_OUT (Check Out button)
- Any status → CANCELLED (Cancel button)
- CONFIRMED → NO_SHOW (Mark No Show button)

**curl example:**
```bash
curl -X PUT "http://localhost:8081/hotel-booking/api/bookings/1/status?status=CONFIRMED" \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

### Test 3: Analytics Dashboard

**Browser (as admin):**
1. Go to "Admin" → "Analytics"
2. Verify all KPI cards display:
   - Occupancy Rate
   - Total Revenue
   - Average Booking Value
   - Cancellation Rate

3. Check Monthly Revenue table
4. Check Booking Status Distribution

**curl:**
```bash
# Test occupancy rate
curl "http://localhost:8081/hotel-booking/api/analytics/occupancy?startDate=2026-01-01&endDate=2026-02-05" \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"

# Test revenue stats
curl http://localhost:8081/hotel-booking/api/analytics/revenue \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"

# Test monthly revenue
curl "http://localhost:8081/hotel-booking/api/analytics/revenue/monthly?year=2026" \
  -H "Authorization: Bearer YOUR_ADMIN_TOKEN"
```

**✅ Success:** All analytics data displayed correctly

---

## 6️⃣ Email System Testing

### Check Email Logs

**Connect to MySQL:**
```bash
docker exec -it hotel-booking-mysql mysql -uhotel_user -photel_password hotel_booking
```

**Query email logs:**
```sql
-- View all sent emails
SELECT * FROM email_logs ORDER BY sent_at DESC LIMIT 10;

-- Count emails by type
SELECT email_type, COUNT(*) as count 
FROM email_logs 
GROUP BY email_type;

-- Check recent booking confirmations
SELECT * FROM email_logs 
WHERE email_type = 'BOOKING_CONFIRMATION' 
ORDER BY sent_at DESC;
```

**✅ Success:** Email logs exist for:
- BOOKING_CONFIRMATION
- PAYMENT_CONFIRMATION
- WELCOME (on registration)

### Test Email Sending (if SMTP configured)

**Check application.properties:**
```bash
cat backend-javaee/src/main/resources/application.properties | grep mail
```

If SMTP is configured, check your email inbox for:
- Welcome email (after registration)
- Booking confirmation (after booking)
- Payment confirmation (after payment)

---

## 7️⃣ Scheduled Jobs Testing

### Check Quartz Scheduler Logs

**View backend logs:**
```bash
docker logs hotel-booking-backend | grep -i quartz
```

**Look for:**
- `Quartz Scheduler initialized successfully`
- `BookingReminderJob scheduled`
- `CleanupExpiredBookingsJob scheduled`

### Test Booking Reminder Job

**This job runs daily at 9:00 AM**

**Manual test:**
1. Create a booking for tomorrow
2. Wait until 9:00 AM next day
3. Check email logs for BOOKING_REMINDER

**Or check database:**
```sql
SELECT * FROM email_logs 
WHERE email_type = 'BOOKING_REMINDER' 
ORDER BY sent_at DESC;
```

### Test Cleanup Job

**This job runs daily at midnight**

**Manual test:**
1. Create a booking with check-out date in the past
2. Set status to PENDING
3. Wait until midnight
4. Check if booking status changed to CANCELLED

---

## 8️⃣ Swagger Documentation Testing

### Access OpenAPI Specification

**Browser:**
```
http://localhost:8081/hotel-booking/openapi.json
```

**✅ Success:** JSON file downloads with OpenAPI spec

### Test with Swagger UI

**Option 1: Online Swagger Editor**
1. Go to https://editor.swagger.io/
2. File → Import URL
3. Enter: `http://localhost:8081/hotel-booking/openapi.json`
4. Explore all endpoints

**Option 2: Postman**
1. Open Postman
2. Import → Link
3. Enter: `http://localhost:8081/hotel-booking/openapi.json`
4. Postman creates collection with all endpoints
5. Test each endpoint

**Verify documentation includes:**
- ✅ All REST resources (Auth, Users, Rooms, Bookings, Analytics)
- ✅ Request/response schemas
- ✅ Security requirements (JWT)
- ✅ Parameter descriptions

---

## 9️⃣ Payment System Testing

### Test Card Validation

**Valid test cards:**
- Visa: `4532015112830366`
- Mastercard: `5425233430109903`
- Amex: `374245455400126`

**Invalid cards:**
- Invalid Luhn: `1234567890123456`
- Too short: `123456`

**Browser test:**
1. Start booking process
2. Reach payment page
3. Try valid card → Should succeed
4. Try invalid card → Should show error

**curl test:**
```bash
# Valid card
curl -X POST http://localhost:8081/hotel-booking/api/payments/validate-card \
  -H "Content-Type: application/json" \
  -d '{"cardNumber": "4532015112830366"}'

# Invalid card
curl -X POST http://localhost:8081/hotel-booking/api/payments/validate-card \
  -H "Content-Type: application/json" \
  -d '{"cardNumber": "1234567890123456"}'
```

### Check Payment Logs

**MySQL:**
```sql
-- View all payments
SELECT * FROM payments ORDER BY payment_date DESC;

-- Check payment statuses
SELECT payment_status, COUNT(*) 
FROM payments 
GROUP BY payment_status;
```

---

## 🔟 Security Testing

### Test JWT Authentication

**Test 1: Access protected endpoint without token**
```bash
curl http://localhost:8081/hotel-booking/api/users/1

# Expected: 401 Unauthorized
```

**Test 2: Access with invalid token**
```bash
curl http://localhost:8081/hotel-booking/api/users/1 \
  -H "Authorization: Bearer invalid_token"

# Expected: 401 Unauthorized
```

**Test 3: Access with valid token**
```bash
curl http://localhost:8081/hotel-booking/api/users/1 \
  -H "Authorization: Bearer YOUR_VALID_TOKEN"

# Expected: 200 OK with user data
```

### Test Role-Based Access

**Test 1: User tries to access admin endpoint**
```bash
# Login as regular user, get token
# Try to access analytics (admin only)
curl http://localhost:8081/hotel-booking/api/analytics/revenue \
  -H "Authorization: Bearer USER_TOKEN"

# Expected: 403 Forbidden
```

**Test 2: Admin accesses admin endpoint**
```bash
curl http://localhost:8081/hotel-booking/api/analytics/revenue \
  -H "Authorization: Bearer ADMIN_TOKEN"

# Expected: 200 OK with analytics data
```

---

## 📊 Testing Checklist

### Backend API
- [ ] Health check responds
- [ ] Database connection works
- [ ] User registration works
- [ ] User login returns JWT
- [ ] JWT authentication works
- [ ] Role-based access control works
- [ ] Room CRUD operations work
- [ ] Booking creation works
- [ ] Payment validation works
- [ ] Analytics endpoints work
- [ ] Email logs are created
- [ ] Quartz jobs are scheduled

### Frontend
- [ ] Home page loads
- [ ] Registration form works
- [ ] Login form works
- [ ] Room browsing works
- [ ] Room filtering works
- [ ] Room search works
- [ ] Booking form works
- [ ] Payment form works
- [ ] Booking confirmation displays
- [ ] My Bookings page works
- [ ] Admin dashboard loads (admin only)
- [ ] Manage Bookings works (admin only)
- [ ] Analytics dashboard works (admin only)
- [ ] Responsive design works (mobile/tablet)

### Integration
- [ ] Frontend → Backend communication works
- [ ] JWT token stored in localStorage
- [ ] Protected routes redirect to login
- [ ] Admin routes restricted to admins
- [ ] CORS configured correctly
- [ ] Error messages display properly

---

## 🐛 Common Issues & Solutions

### Issue 1: Backend not responding
**Solution:**
```bash
# Check if backend is running
docker-compose ps

# Restart backend
docker-compose restart backend

# Check logs
docker logs hotel-booking-backend
```

### Issue 2: Database connection error
**Solution:**
```bash
# Check MySQL is healthy
docker-compose ps

# Restart MySQL
docker-compose restart mysql

# Wait 30 seconds for health check
```

### Issue 3: Frontend can't connect to backend
**Solution:**
- Check `ApiFunctions.js` has correct API URL
- Verify CORS is configured in backend
- Check browser console for errors

### Issue 4: JWT token expired
**Solution:**
- Logout and login again
- Token expires after 24 hours

### Issue 5: Email not sending
**Solution:**
- Check SMTP configuration in `application.properties`
- For testing, check email_logs table instead
- Emails are logged even if SMTP fails

---

## 📝 Test Results Template

Use this template to document your testing:

```
## Test Session: [Date]

### Backend Health
- [ ] API responding: ✅/❌
- [ ] Database connected: ✅/❌

### Authentication
- [ ] Registration: ✅/❌
- [ ] Login: ✅/❌
- [ ] JWT works: ✅/❌

### Room Management
- [ ] View rooms: ✅/❌
- [ ] Filter rooms: ✅/❌
- [ ] Add room (admin): ✅/❌
- [ ] Search available: ✅/❌

### Booking Flow
- [ ] Create booking: ✅/❌
- [ ] Payment: ✅/❌
- [ ] Confirmation: ✅/❌
- [ ] Find booking: ✅/❌

### Admin Features
- [ ] View all bookings: ✅/❌
- [ ] Update status: ✅/❌
- [ ] Analytics: ✅/❌

### Email System
- [ ] Email logs created: ✅/❌
- [ ] Emails sent (if SMTP): ✅/❌

### Scheduled Jobs
- [ ] Jobs scheduled: ✅/❌

### Swagger
- [ ] OpenAPI spec accessible: ✅/❌

### Issues Found:
1. [Describe issue]
2. [Describe issue]

### Notes:
[Any additional observations]
```

---

## 🚀 Next Steps After Testing

Once testing is complete:
1. Document any bugs found
2. Fix critical issues
3. Proceed with:
   - Unit tests (JUnit + Jest)
   - UML diagrams (PlantUML)
   - Missing features (Redux, Charts, Export)

---

**Ready to start testing?** Begin with Section 1 (Backend Health Check) and work your way through!
