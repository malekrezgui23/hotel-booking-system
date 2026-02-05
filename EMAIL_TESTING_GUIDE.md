# Email Testing Guide - Hotel Booking System

## Overview

The system sends automated emails for:
- ✉️ Booking confirmations (with QR code)
- ✉️ Booking reminders (scheduled via Quartz)
- ✉️ Cancellation notifications

## Option 1: Using Gmail (Recommended for Testing)

### Step 1: Enable Gmail SMTP

1. **Create/Use a Gmail Account** for testing (don't use your personal email)

2. **Enable 2-Factor Authentication**:
   - Go to: https://myaccount.google.com/security
   - Enable "2-Step Verification"

3. **Generate App Password**:
   - Go to: https://myaccount.google.com/apppasswords
   - Select "Mail" and "Other (Custom name)"
   - Name it: "Hotel Booking App"
   - Click "Generate"
   - **Copy the 16-character password** (you'll need this)

### Step 2: Configure application.properties

Open: `backend-javaee/src/main/resources/application.properties`

```properties
# Email Configuration (Gmail)
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
mail.smtp.username=your-email@gmail.com
mail.smtp.password=your-16-char-app-password
mail.from=your-email@gmail.com
```

**Replace:**
- `your-email@gmail.com` with your Gmail address
- `your-16-char-app-password` with the app password from Step 1

### Step 3: Rebuild and Restart Backend

```bash
# Navigate to backend directory
cd backend-javaee

# Rebuild the application
mvn clean package -DskipTests

# Rebuild Docker image
cd ..
docker-compose build backend

# Restart backend container
docker-compose down backend
docker-compose up -d backend

# Check logs to verify email configuration
docker-compose logs -f backend
```

### Step 4: Test Email Sending

1. **Make a Booking**:
   - Go to: http://localhost:5173 (or http://localhost:3000)
   - Login with your account
   - Browse rooms and make a booking
   - Complete the payment

2. **Check Your Email**:
   - Check the Gmail inbox you configured
   - You should receive a confirmation email with:
     - Booking details
     - Confirmation code
     - QR code image
     - Check-in/check-out dates

3. **Check Email Logs** (in database):
   ```sql
   SELECT * FROM email_logs ORDER BY sent_at DESC LIMIT 10;
   ```

---

## Option 2: Using Mailtrap (Best for Development)

Mailtrap catches all emails without sending them to real addresses.

### Step 1: Create Mailtrap Account

1. Go to: https://mailtrap.io/
2. Sign up for free account
3. Go to "Email Testing" → "Inboxes"
4. Click on your inbox
5. Copy SMTP credentials

### Step 2: Configure application.properties

```properties
# Email Configuration (Mailtrap)
mail.smtp.host=smtp.mailtrap.io
mail.smtp.port=2525
mail.smtp.auth=true
mail.smtp.starttls.enable=true
mail.smtp.username=your-mailtrap-username
mail.smtp.password=your-mailtrap-password
mail.from=noreply@hotelbooking.com
```

### Step 3: Rebuild and Test

Same as Gmail Option (Step 3 & 4 above)

### Step 4: View Emails in Mailtrap

- Go to your Mailtrap inbox
- All emails will appear there
- You can view HTML, text, and attachments (QR codes)

---

## Option 3: Using Outlook/Office 365

### Configuration

```properties
# Email Configuration (Outlook)
mail.smtp.host=smtp.office365.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
mail.smtp.username=your-email@outlook.com
mail.smtp.password=your-password
mail.from=your-email@outlook.com
```

---

## Option 4: Local SMTP Server (MailHog)

For completely local testing without internet.

### Step 1: Add MailHog to docker-compose.yml

```yaml
  mailhog:
    image: mailhog/mailhog:latest
    container_name: hotel-booking-mailhog
    ports:
      - "1025:1025"  # SMTP port
      - "8025:8025"  # Web UI port
    networks:
      - hotel-network
```

### Step 2: Configure application.properties

```properties
# Email Configuration (MailHog)
mail.smtp.host=mailhog
mail.smtp.port=1025
mail.smtp.auth=false
mail.smtp.starttls.enable=false
mail.smtp.username=
mail.smtp.password=
mail.from=noreply@hotelbooking.com
```

### Step 3: Start MailHog

```bash
docker-compose up -d mailhog
```

### Step 4: View Emails

- Open browser: http://localhost:8025
- All emails will appear in the MailHog web interface

---

## Testing Email Features

### 1. Test Booking Confirmation Email

```bash
# Make a booking through the UI
# Or use API directly:

curl -X POST http://localhost:8081/hotel-booking/api/bookings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "roomId": 1,
    "checkInDate": "2026-03-01",
    "checkOutDate": "2026-03-05",
    "guestFullName": "John Doe",
    "guestEmail": "john@example.com",
    "numOfAdults": 2,
    "numOfChildren": 0
  }'
```

**Expected Email Content:**
- Subject: "Booking Confirmation - [Confirmation Code]"
- Booking details (dates, room, guest info)
- QR code image attachment
- Total price

### 2. Test Booking Reminder Email

Reminders are sent automatically by Quartz scheduler:
- Runs daily at 9:00 AM
- Sends reminders for bookings with check-in tomorrow

**To test immediately**, you can:

1. **Check scheduler logs**:
   ```bash
   docker-compose logs backend | grep "BookingReminderJob"
   ```

2. **Manually trigger** (requires code modification):
   - Temporarily change cron expression in `QuartzSchedulerConfig.java`
   - Change: `@Schedule(hour = "9", minute = "0")`
   - To: `@Schedule(second = "*/30")` (every 30 seconds)
   - Rebuild and restart

### 3. Test Cancellation Email

```bash
# Cancel a booking through UI
# Or use API:

curl -X DELETE http://localhost:8081/hotel-booking/api/bookings/1 \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

**Expected Email Content:**
- Subject: "Booking Cancellation - [Confirmation Code]"
- Cancellation confirmation
- Refund information (if applicable)

---

## Troubleshooting

### Problem: Emails not sending

**Check 1: Verify SMTP Configuration**
```bash
# Check backend logs
docker-compose logs backend | grep -i "mail\|smtp\|email"
```

**Check 2: Test SMTP Connection**
```bash
# From inside backend container
docker exec -it hotel-booking-backend bash
telnet smtp.gmail.com 587
```

**Check 3: Check Email Logs Table**
```sql
SELECT * FROM email_logs WHERE status = 'FAILED';
```

### Problem: Gmail "Less secure app" error

**Solution**: Use App Password (see Option 1, Step 1)

### Problem: Emails go to spam

**Solutions**:
- Use a real domain email address
- Configure SPF/DKIM records (production only)
- For testing, check spam folder

### Problem: QR Code not attached

**Check**:
1. QR Code service is working:
   ```bash
   docker-compose logs backend | grep "QRCode"
   ```

2. ZXing library is in classpath:
   ```bash
   docker exec hotel-booking-backend ls /opt/payara/deployments/hotel-booking/WEB-INF/lib/ | grep zxing
   ```

---

## Email Templates

The system uses HTML email templates. To customize:

1. **Location**: `EmailServiceBean.java` (inline HTML)

2. **Customize Template**:
   - Edit the HTML in `sendBookingConfirmation()` method
   - Add your hotel logo
   - Change colors/styling
   - Add footer with contact info

---

## Quick Test Checklist

- [ ] SMTP credentials configured in `application.properties`
- [ ] Backend rebuilt: `mvn clean package -DskipTests`
- [ ] Docker image rebuilt: `docker-compose build backend`
- [ ] Backend restarted: `docker-compose up -d backend`
- [ ] Made a test booking
- [ ] Checked email inbox (or Mailtrap/MailHog)
- [ ] Verified QR code attachment
- [ ] Checked `email_logs` table in database

---

## Recommended Setup for Testing

**Best Option**: **Mailtrap** (Option 2)

**Why?**
- ✅ No real emails sent
- ✅ Safe for testing
- ✅ View all emails in web interface
- ✅ Test with any email address
- ✅ Free tier available
- ✅ No Gmail security hassles

**For Production**: Use Gmail or your company's SMTP server

---

## Current Configuration

Check your current email configuration:

```bash
# View current settings
cat backend-javaee/src/main/resources/application.properties | grep mail
```

---

## Need Help?

1. **Check logs**: `docker-compose logs -f backend`
2. **Check email_logs table**: See which emails failed and why
3. **Test SMTP connection**: Use telnet or online SMTP testers
4. **Verify credentials**: Double-check username/password

---

## Example: Complete Gmail Setup

```bash
# 1. Edit configuration
nano backend-javaee/src/main/resources/application.properties

# Add these lines:
mail.smtp.host=smtp.gmail.com
mail.smtp.port=587
mail.smtp.auth=true
mail.smtp.starttls.enable=true
mail.smtp.username=testhotel2026@gmail.com
mail.smtp.password=abcd efgh ijkl mnop
mail.from=testhotel2026@gmail.com

# 2. Rebuild
cd backend-javaee
mvn clean package -DskipTests
cd ..

# 3. Rebuild Docker
docker-compose build backend

# 4. Restart
docker-compose down backend
docker-compose up -d backend

# 5. Watch logs
docker-compose logs -f backend

# 6. Make a booking and check email!
```

That's it! Your email system should now be working. 📧✅
