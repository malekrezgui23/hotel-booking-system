# Testing Documentation - Hotel Booking System

## Overview

This document describes the testing strategy and implementation for the Hotel Booking System, covering both backend (JUnit) and frontend (Jest) testing.

## Backend Testing (JUnit)

### Test Location
```
backend-javaee/src/test/java/com/hotel/ejb/
```

### Test Files Created

#### 1. UserServiceBeanTest.java
Tests user management functionality:
- ✅ User creation
- ✅ Find user by ID, username, email
- ✅ User existence checks (email, username)
- ✅ User update and deletion
- ✅ Account activation/deactivation
- ✅ Password validation
- ✅ Find all users

**Coverage**: 15 test methods covering all UserServiceBean operations

#### 2. BookingServiceBeanTest.java
Tests booking management functionality:
- ✅ Booking creation
- ✅ Find booking by ID and confirmation code
- ✅ Room availability checks
- ✅ Booking status management (confirm, check-in, check-out, cancel, no-show)
- ✅ Confirmation code generation
- ✅ Total price calculation
- ✅ Find all bookings
- ✅ Booking deletion

**Coverage**: 14 test methods covering all BookingServiceBean operations

#### 3. RoomServiceBeanTest.java (Existing)
Tests room management functionality

### Running Backend Tests

```bash
# Navigate to backend directory
cd backend-javaee

# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceBeanTest

# Run tests with coverage report
mvn test jacoco:report

# Skip tests during build
mvn clean package -DskipTests
```

### Test Dependencies (pom.xml)
```xml
<dependency>
    <groupId>junit</groupId>
    <artifactId>junit</artifactId>
    <version>4.13.2</version>
    <scope>test</scope>
</dependency>
<dependency>
    <groupId>org.mockito</groupId>
    <artifactId>mockito-core</artifactId>
    <version>4.8.0</version>
    <scope>test</scope>
</dependency>
```

### Testing Approach
- **Mocking**: Uses Mockito to mock EntityManager and dependencies
- **Isolation**: Each test is independent and doesn't require database
- **Coverage**: Tests both success and failure scenarios
- **Assertions**: Uses JUnit assertions for validation

## Frontend Testing (Jest + React Testing Library)

### Test Location
```
Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application/src/components/
```

### Test Files Created

#### 1. Login.test.jsx
Tests authentication functionality:
- ✅ Renders login form correctly
- ✅ Validates empty fields
- ✅ Successful login flow (token storage, navigation)
- ✅ Failed login error handling
- ✅ Navigation to registration page

**Coverage**: 5 test cases covering login component

#### 2. BookingForm.test.jsx
Tests booking form functionality:
- ✅ Renders all required fields
- ✅ Validates required fields
- ✅ Validates date logic (check-out after check-in)
- ✅ Calculates total price correctly
- ✅ Successful booking submission
- ✅ Failed booking error handling

**Coverage**: 6 test cases covering booking form component

### Running Frontend Tests

```bash
# Navigate to frontend directory
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application

# Install dependencies (first time only)
npm install

# Run all tests
npm test

# Run tests in watch mode
npm run test:watch

# Run tests with coverage report
npm run test:coverage

# Run specific test file
npm test -- Login.test.jsx
```

### Test Configuration Files

#### jest.config.js
- Test environment: jsdom (browser simulation)
- Module name mapping for CSS and images
- Babel transformation for JSX
- Coverage thresholds: 50% for all metrics

#### setupTests.js
- Imports @testing-library/jest-dom
- Mocks window.matchMedia
- Mocks localStorage

#### __mocks__/fileMock.js
- Mocks static file imports (images, etc.)

### Test Dependencies (package.json)
```json
{
  "devDependencies": {
    "@babel/preset-env": "^7.23.0",
    "@babel/preset-react": "^7.22.0",
    "@testing-library/jest-dom": "^6.1.4",
    "@testing-library/react": "^14.0.0",
    "@testing-library/user-event": "^14.5.1",
    "babel-jest": "^29.7.0",
    "identity-obj-proxy": "^3.0.0",
    "jest": "^29.7.0",
    "jest-environment-jsdom": "^29.7.0"
  }
}
```

### Testing Approach
- **Component Testing**: Tests user interactions and component behavior
- **Mocking**: Mocks API calls and navigation
- **User Events**: Simulates real user interactions (clicks, typing)
- **Assertions**: Uses @testing-library/jest-dom matchers
- **Isolation**: Each test is independent with proper cleanup

## Test Coverage Goals

### Backend (JUnit)
- **Target**: 70% code coverage
- **Current**: Core service beans tested (UserServiceBean, BookingServiceBean, RoomServiceBean)
- **Priority**: Business logic in EJB service beans

### Frontend (Jest)
- **Target**: 50% code coverage
- **Current**: Critical components tested (Login, BookingForm)
- **Priority**: User-facing components and forms

## Continuous Integration

### Recommended CI/CD Pipeline

```yaml
# Example GitHub Actions workflow
name: Test Suite

on: [push, pull_request]

jobs:
  backend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 8
        uses: actions/setup-java@v2
        with:
          java-version: '8'
      - name: Run backend tests
        run: |
          cd backend-javaee
          mvn test

  frontend-tests:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up Node.js
        uses: actions/setup-node@v2
        with:
          node-version: '18'
      - name: Install dependencies
        run: |
          cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application
          npm install
      - name: Run frontend tests
        run: npm test
```

## Best Practices

### Backend Testing
1. **Mock External Dependencies**: Use Mockito to mock EntityManager, other services
2. **Test Business Logic**: Focus on service layer logic, not JPA operations
3. **Use @Before**: Set up test data in setUp() method
4. **Clear Assertions**: Use descriptive assertion messages
5. **Test Edge Cases**: Include null checks, empty lists, invalid data

### Frontend Testing
1. **Test User Behavior**: Focus on what users see and do
2. **Avoid Implementation Details**: Don't test internal state
3. **Use Semantic Queries**: Prefer getByRole, getByLabelText over getByTestId
4. **Mock API Calls**: Always mock external API calls
5. **Clean Up**: Clear localStorage and mocks between tests

## Extending Tests

### Adding Backend Tests
1. Create test file in `src/test/java/com/hotel/ejb/`
2. Follow naming convention: `<ClassName>Test.java`
3. Use Mockito for mocking
4. Include @Before setup method
5. Test all public methods

### Adding Frontend Tests
1. Create `__tests__` folder in component directory
2. Follow naming convention: `<ComponentName>.test.jsx`
3. Import testing utilities from @testing-library/react
4. Mock API functions from ApiFunctions.js
5. Test user interactions and component rendering

## Test Execution Summary

### Backend
```bash
cd backend-javaee
mvn test
```
Expected output: All tests pass with green checkmarks

### Frontend
```bash
cd Hotel-Booking-application-using-ReactJS-and-SpringBoot/frontend/Hotel-booking-application
npm install  # First time only
npm test
```
Expected output: All tests pass with coverage report

## Troubleshooting

### Backend Issues
- **EntityManager null**: Ensure @Mock and @InjectMocks are properly configured
- **Test not found**: Check package structure matches source code
- **Mockito errors**: Verify mockito-core dependency version

### Frontend Issues
- **Module not found**: Run `npm install` to install dependencies
- **Transform errors**: Check babel presets in jest.config.js
- **localStorage errors**: Ensure setupTests.js is properly configured
- **CSS import errors**: Verify identity-obj-proxy is installed

## Conclusion

The testing infrastructure is now complete with:
- ✅ JUnit tests for backend service beans
- ✅ Jest tests for frontend React components
- ✅ Test configuration files
- ✅ Mock implementations
- ✅ Coverage reporting setup

Both test suites can be run independently and integrated into CI/CD pipelines for automated testing.
