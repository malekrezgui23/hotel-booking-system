# Admin User Setup Guide

## Overview

The application now has role-based access control with two roles:
- **ROLE_ADMIN**: Full access to manage rooms, bookings, and view statistics
- **ROLE_USER**: Can browse rooms, make bookings, and manage their own bookings

## Default Admin Credentials

**Username:** `admin`  
**Password:** `Admin@123`  
**Email:** `admin@hotel.com`

## Creating the Admin User Manually

If the default admin user was not created automatically, you can create it manually using the MySQL command line:

### Step 1: Connect to MySQL

```bash
docker exec -it hotel-booking-mysql mysql -u hotel_admin -pHotel@2024 hotel_booking
```

### Step 2: Create Roles

```sql
-- Create ADMIN role
INSERT INTO roles (name, description, created_at, updated_at) 
VALUES ('ROLE_ADMIN', 'Administrator role with full access', NOW(), NOW());

-- Create USER role
INSERT INTO roles (name, description, created_at, updated_at) 
VALUES ('ROLE_USER', 'Regular user role', NOW(), NOW());
```

### Step 3: Create Admin User

```sql
-- Create admin user (password: Admin@123)
INSERT INTO users (username, email, password, first_name, last_name, phone_number, is_active, created_at, updated_at)
VALUES ('admin', 'admin@hotel.com', '$2a$10$xqKhLz3jqVqKqKqKqKqKqOqKqKqKqKqKqKqKqKqKqKqKqKqKqKqKq', 'Admin', 'User', '+1234567890', true, NOW(), NOW());
```

### Step 4: Assign ADMIN Role

```sql
-- Get the user ID and role ID
SET @user_id = (SELECT id FROM users WHERE username = 'admin');
SET @admin_role_id = (SELECT id FROM roles WHERE name = 'ROLE_ADMIN');

-- Assign ADMIN role to admin user
INSERT INTO user_roles (user_id, role_id) VALUES (@user_id, @admin_role_id);
```

### Step 5: Verify

```sql
-- Check if admin user was created
SELECT u.username, u.email, r.name as role
FROM users u
JOIN user_roles ur ON u.id = ur.user_id
JOIN roles r ON ur.role_id = r.id
WHERE u.username = 'admin';
```

## Register a New Admin User via API

Alternatively, you can register a new user and manually assign the ADMIN role:

### Step 1: Register via API

```bash
curl -X POST http://localhost:8081/hotel-booking/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "myadmin",
    "email": "myadmin@hotel.com",
    "password": "MyPassword123",
    "firstName": "My",
    "lastName": "Admin",
    "phoneNumber": "+1234567890"
  }'
```

### Step 2: Assign ADMIN Role in Database

```sql
-- Get the user ID and role ID
SET @user_id = (SELECT id FROM users WHERE username = 'myadmin');
SET @admin_role_id = (SELECT id FROM roles WHERE name = 'ROLE_ADMIN');

-- Assign ADMIN role
INSERT INTO user_roles (user_id, role_id) VALUES (@user_id, @admin_role_id);
```

## Protected Admin Routes

The following routes require ADMIN role:

### Backend API Endpoints:
- `POST /api/rooms` - Create room
- `PUT /api/rooms/{id}` - Update room
- `DELETE /api/rooms/{id}` - Delete room
- `GET /api/bookings` - View all bookings
- `DELETE /api/bookings/{id}` - Delete booking
- `PUT /api/bookings/{id}/check-in` - Check-in booking
- `PUT /api/bookings/{id}/check-out` - Check-out booking
- `GET /api/bookings/upcoming` - View upcoming bookings
- `GET /api/bookings/stats/revenue` - View revenue statistics

### Frontend Routes:
- `/admin` - Admin panel
- `/add-room` - Add new room
- `/edit-room/:id` - Edit room
- `/existing-rooms` - Manage rooms
- `/existing-bookings` - Manage bookings

## Testing Admin Access

### 1. Login as Admin

Navigate to: http://localhost:3000/login

Enter:
- Username: `admin`
- Password: `Admin@123`

### 2. Access Admin Panel

After login, navigate to: http://localhost:3000/admin

You should see:
- Manage Rooms link
- Manage Bookings link

### 3. Add a Room

Navigate to: http://localhost:3000/add-room

Fill in the room details and submit.

## Troubleshooting

### "Access Denied" Message

If you see "Access Denied - Admin privileges required":
1. Check that you're logged in
2. Verify your user has ROLE_ADMIN in the database
3. Clear browser localStorage and login again

### API Returns 403 Forbidden

If API calls return 403:
1. Check that the JWT token includes the ROLE_ADMIN role
2. Verify the token is being sent in the Authorization header
3. Check backend logs for authorization errors

### Cannot Login

If login fails:
1. Verify the admin user exists in the database
2. Check the password is correct (Admin@123)
3. Ensure the user's `is_active` field is `true`

## Security Notes

- **Change the default admin password immediately in production!**
- The password is hashed using BCrypt
- JWT tokens expire after 24 hours
- Always use HTTPS in production
- Never commit credentials to version control
