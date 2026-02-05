# Quick Admin Setup Guide

## ✅ Admin User Successfully Created!

**Username:** `admin`  
**Password:** `Admin@123`  
**Email:** `admin@hotel.com`

## Current Status

The admin user has been successfully created and configured with:
- ✅ ROLE_ADMIN (full administrative access)
- ✅ ROLE_USER (standard user access)
- ✅ JWT authentication working
- ✅ Password properly hashed with BCrypt

## How to Access

1. **Open the frontend:** http://localhost:3000

2. **Click "Login"** and enter:
   - Username: `admin`
   - Password: `Admin@123`

3. **After successful login**, you can access:
   - **Admin Panel:** http://localhost:3000/admin
   - Add new rooms
   - Edit existing rooms
   - Delete rooms
   - View all bookings
   - Manage bookings (check-in, check-out, cancel)

## What You Can Do as Admin

### Room Management
- **Add Rooms:** Create new hotel rooms with photos, prices, and descriptions
- **Edit Rooms:** Update room details, prices, and availability
- **Delete Rooms:** Remove rooms from the system

### Booking Management
- **View All Bookings:** See all customer bookings across the system
- **Check-in Guests:** Mark bookings as checked-in
- **Check-out Guests:** Process guest check-outs
- **Cancel Bookings:** Cancel bookings if needed

## Setup Method Used

The admin user was created using the following method:

1. **Registered via API** with proper password hashing
2. **ROLE_USER** assigned automatically during registration
3. **ROLE_ADMIN** assigned manually via database:
   ```bash
   docker exec -it hotel-booking-mysql mysql -u hotel_admin -pHotel@2024 hotel_booking -e "INSERT INTO user_roles (user_id, role_id) SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';"
   ```

## Verification

You can verify the admin setup with these commands:

```bash
# Check if admin user exists
docker exec -it hotel-booking-mysql mysql -u hotel_admin -pHotel@2024 hotel_booking -e "SELECT id, username, email, first_name, last_name FROM users WHERE username='admin';"

# Check admin roles
docker exec -it hotel-booking-mysql mysql -u hotel_admin -pHotel@2024 hotel_booking -e "SELECT u.username, r.name FROM users u JOIN user_roles ur ON u.id = ur.user_id JOIN roles r ON ur.role_id = r.id WHERE u.username='admin';"
```

## Troubleshooting

### Cannot login
- Verify backend is running: `docker ps | grep hotel-booking-backend`
- Check backend logs: `docker logs hotel-booking-backend --tail 50`
- Ensure you're using username (not email) to login

### Cannot access admin panel
- Verify you're logged in with the admin account
- Check browser console for errors (F12)
- Verify the JWT token in localStorage contains ROLE_ADMIN

### Need to reset admin password
```bash
# Delete existing admin user
docker exec -it hotel-booking-mysql mysql -u hotel_admin -pHotel@2024 hotel_booking -e "DELETE FROM user_roles WHERE user_id IN (SELECT id FROM users WHERE username = 'admin'); DELETE FROM users WHERE username = 'admin';"

# Register new admin user via API
$body = '{"username":"admin","email":"admin@hotel.com","password":"Admin@123","firstName":"Admin","lastName":"User","phoneNumber":"+1234567890"}'
Invoke-WebRequest -Method POST -Uri http://localhost:8081/hotel-booking/api/auth/register -ContentType "application/json" -Body $body -UseBasicParsing

# Assign ADMIN role
docker exec -it hotel-booking-mysql mysql -u hotel_admin -pHotel@2024 hotel_booking -e "INSERT INTO user_roles (user_id, role_id) SELECT u.id, r.id FROM users u, roles r WHERE u.username = 'admin' AND r.name = 'ROLE_ADMIN';"
```

## Next Steps

1. **Login to the admin panel** at http://localhost:3000/login
2. **Add some rooms** to test the system
3. **Create a regular user account** to test booking functionality
4. **Make a test booking** to verify the complete workflow

Enjoy your hotel booking system! 🏨
