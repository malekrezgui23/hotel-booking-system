# How to Run Tests - Quick Guide

## Backend Tests (JUnit)

### Step 1: Navigate to Backend Directory
```bash
cd backend-javaee
```

### Step 2: Run All Tests
```bash
mvn test
```

**Expected Output:**
```
-------------------------------------------------------
 T E S T S
-------------------------------------------------------
Running com.hotel.ejb.UserServiceBeanTest
Tests run: 15, Failures: 0, Errors: 0, Skipped: 0

Running com.hotel.ejb.BookingServiceBeanTest
Tests run: 14, Failures: 0, Errors: 0, Skipped: 0

Running com.hotel.ejb.RoomServiceBeanTest
Tests run: X, Failures: 0, Errors: 0, Skipped: 0

Results :
Tests run: 29+, Failures: 0, Errors: 0, Skipped: 0

[INFO] BUILD SUCCESS
```

### Step 3: Run Specific Test Class (Optional)
```bash
# Run only UserServiceBeanTest
mvn test -Dtest=UserServiceBeanTest

# Run only BookingServiceBeanTest
mvn test -Dtest=BookingServiceBeanTest
```

### Step 4: Generate Coverage Report (Optional)
```bash
mvn test jacoco:report
```
Report will be in: `target/site/jacoco/index.html`

---

## Frontend Tests (Jest)

### Step 1: Navigate to Frontend Directory
```bash
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application
```

### Step 2: Install Dependencies (First Time Only)
```bash
npm install
```

This will install:
- Jest
- React Testing Library
- Babel presets
- All testing utilities

### Step 3: Run All Tests
```bash
npm test
```

**Expected Output:**
```
 PASS  src/components/auth/__tests__/Login.test.jsx
  Login Component
    ✓ renders login form with username and password fields
    ✓ displays error message when fields are empty
    ✓ successful login stores token and redirects
    ✓ displays error message on login failure
    ✓ navigates to registration page when clicking register link

 PASS  src/components/booking/__tests__/BookingForm.test.jsx
  BookingForm Component
    ✓ renders booking form with all required fields
    ✓ validates required fields before submission
    ✓ validates check-out date is after check-in date
    ✓ calculates total price correctly
    ✓ successful booking submission
    ✓ displays error message on booking failure

Test Suites: 2 passed, 2 total
Tests:       11 passed, 11 total
Snapshots:   0 total
Time:        X.XXXs
```

### Step 4: Run Tests in Watch Mode (Optional)
```bash
npm run test:watch
```
Tests will re-run automatically when you save files.

### Step 5: Generate Coverage Report (Optional)
```bash
npm run test:coverage
```

**Coverage Output:**
```
--------------------|---------|----------|---------|---------|
File                | % Stmts | % Branch | % Funcs | % Lines |
--------------------|---------|----------|---------|---------|
All files           |   XX.XX |    XX.XX |   XX.XX |   XX.XX |
 Login.jsx          |   XX.XX |    XX.XX |   XX.XX |   XX.XX |
 BookingForm.jsx    |   XX.XX |    XX.XX |   XX.XX |   XX.XX |
--------------------|---------|----------|---------|---------|
```

Coverage report will be in: `coverage/lcov-report/index.html`

---

## Quick Test Commands Summary

### Backend (from project root)
```bash
# Run all backend tests
cd backend-javaee && mvn test

# Run specific test
cd backend-javaee && mvn test -Dtest=UserServiceBeanTest

# With coverage
cd backend-javaee && mvn test jacoco:report
```

### Frontend (from project root)
```bash
# Install dependencies (first time)
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application && npm install

# Run all frontend tests
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application && npm test

# With coverage
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application && npm run test:coverage
```

---

## Troubleshooting

### Backend Issues

**Problem**: `mvn: command not found`
**Solution**: Install Maven or use the Maven wrapper:
```bash
./mvnw test  # Linux/Mac
mvnw.cmd test  # Windows
```

**Problem**: Tests fail with database errors
**Solution**: Tests use mocks, no database needed. Check that Mockito dependency is in pom.xml

**Problem**: Compilation errors
**Solution**: 
```bash
mvn clean install -DskipTests
mvn test
```

### Frontend Issues

**Problem**: `npm: command not found`
**Solution**: Install Node.js from https://nodejs.org/

**Problem**: Module not found errors
**Solution**: 
```bash
rm -rf node_modules package-lock.json
npm install
npm test
```

**Problem**: Jest configuration errors
**Solution**: Check that these files exist:
- `jest.config.js`
- `src/setupTests.js`
- `__mocks__/fileMock.js`

**Problem**: Tests hang or don't exit
**Solution**: Press `q` to quit, or use:
```bash
npm test -- --watchAll=false
```

---

## What the Tests Cover

### Backend Tests

**UserServiceBeanTest.java** (15 tests):
- ✅ Create user
- ✅ Find user by ID, username, email
- ✅ Check if email/username exists
- ✅ Update user
- ✅ Delete user
- ✅ Activate/deactivate user
- ✅ Password validation

**BookingServiceBeanTest.java** (14 tests):
- ✅ Create booking
- ✅ Find booking by ID and confirmation code
- ✅ Check room availability
- ✅ Cancel booking
- ✅ Confirm booking
- ✅ Check-in/check-out
- ✅ Mark no-show
- ✅ Generate confirmation code
- ✅ Calculate total price

### Frontend Tests

**Login.test.jsx** (5 tests):
- ✅ Renders login form
- ✅ Validates empty fields
- ✅ Successful login flow
- ✅ Failed login handling
- ✅ Navigation to registration

**BookingForm.test.jsx** (6 tests):
- ✅ Renders booking form
- ✅ Validates required fields
- ✅ Validates date logic
- ✅ Calculates price correctly
- ✅ Successful booking
- ✅ Failed booking handling

---

## Running Tests Before Submission

### Complete Test Run
```bash
# 1. Backend tests
cd backend-javaee
mvn clean test
cd ..

# 2. Frontend tests
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application
npm install
npm test -- --watchAll=false
cd ../../..

# 3. Verify all passed
echo "✅ All tests completed!"
```

### Expected Results
- ✅ Backend: All tests pass (29+ tests)
- ✅ Frontend: All tests pass (11+ tests)
- ✅ No failures or errors
- ✅ BUILD SUCCESS for backend
- ✅ Test Suites passed for frontend

---

## Viewing Test Files

### Backend Test Files
```
backend-javaee/src/test/java/com/hotel/ejb/
├── UserServiceBeanTest.java
├── BookingServiceBeanTest.java
└── RoomServiceBeanTest.java
```

### Frontend Test Files
```
src/components/
├── auth/__tests__/Login.test.jsx
└── booking/__tests__/BookingForm.test.jsx
```

---

## Next Steps

After running tests successfully:

1. ✅ Include test results in your project documentation
2. ✅ Take screenshots of successful test runs
3. ✅ Include coverage reports if required
4. ✅ Mention test coverage in your project presentation

---

## Need Help?

- Check `TESTING_DOCUMENTATION.md` for detailed information
- Review test files to understand what's being tested
- Ensure all dependencies are installed
- Make sure you're in the correct directory

**Quick Check:**
```bash
# Backend - should show test files
ls backend-javaee/src/test/java/com/hotel/ejb/

# Frontend - should show test files
ls Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application/src/components/auth/__tests__/
```
