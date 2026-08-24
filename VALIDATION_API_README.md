# User Validation API Documentation

This document describes the new validation services implemented for BVN, NIN, and Address validation with third-party API integration.

## Features Implemented

### 1. Password Hashing
- **Status**: ✅ Already implemented
- **Technology**: BCryptPasswordEncoder
- **Location**: `SecurityConfig.java`
- **Implementation**: Passwords are automatically hashed before storage in the database

### 2. BVN Validation Service
- **Endpoint**: `POST /api/validation/bvn`
- **Authentication**: Requires USER or ADMIN role
- **Request Body**:
```json
{
  "bvn": "12345678901",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+2348012345678"
}
```

### 3. NIN Validation Service
- **Endpoint**: `POST /api/validation/nin`
- **Authentication**: Requires USER or ADMIN role
- **Request Body**:
```json
{
  "nin": "12345678901",
  "firstName": "John",
  "lastName": "Doe",
  "phone": "+2348012345678"
}
```

### 4. Address Validation Service
- **Endpoint**: `POST /api/validation/address`
- **Authentication**: Requires USER or ADMIN role
- **Request Body**:
```json
{
  "address": "123 Main Street",
  "state": "Lagos",
  "lga": "Ikeja",
  "country": "Nigeria",
  "postalCode": "100001"
}
```

### 5. Comprehensive User Validation
- **Endpoint**: `POST /api/validation/user`
- **Authentication**: Requires USER or ADMIN role
- **Description**: Validates BVN, NIN, and Address in a single request
- **Request Body**: Same as SignUpRequest

## Configuration

### Environment Variables
Set the following environment variables for third-party API integration:

```bash
# Third-party API Configuration
BVN_API_URL=https://api.paystack.co/bvn/verify
NIN_API_URL=https://api.paystack.co/nin/verify
ADDRESS_API_URL=https://api.paystack.co/address/verify
THIRD_PARTY_API_KEY=your_api_key_here
THIRD_PARTY_SECRET_KEY=your_secret_key_here
ENABLE_VALIDATION=true
API_ENVIRONMENT=sandbox
```

### Application Properties
The following properties are configured in `application.properties`:

```properties
third-party=
api=
bvn-validation-url=${BVN_API_URL:https://api.paystack.co/bvn/verify}
nin-validation-url=${NIN_API_URL:https://api.paystack.co/nin/verify}
address-validation-url=${ADDRESS_API_URL:https://api.paystack.co/address/verify}
api-key=${THIRD_PARTY_API_KEY:your_api_key_here}
secret-key=${THIRD_PARTY_SECRET_KEY:your_secret_key_here}
connection-timeout=30000
read-timeout=30000
enable-validation=${ENABLE_VALIDATION:true}
environment=${API_ENVIRONMENT:sandbox}
```

## Integration with User Registration

The validation services are automatically integrated into the user registration process:

1. When a user signs up via `POST /api/auth/signup`, the system automatically validates:
   - BVN (if provided)
   - NIN (if provided)
   - Address (if provided)

2. If any validation fails, the registration is rejected with appropriate error messages.

3. Only validated users are created in the database.

## Response Formats

### Successful Validation Response
```json
{
  "valid": true,
  "message": "Validation successful",
  "status": "SUCCESS",
  "validatedAt": "2024-01-01T12:00:00",
  "validationData": {
    // Additional data from third-party API
  }
}
```

### Failed Validation Response
```json
{
  "valid": false,
  "message": "Validation failed",
  "status": "FAILED",
  "validatedAt": "2024-01-01T12:00:00"
}
```

## Error Handling

### Custom Exceptions
- `ValidationException`: For validation-specific errors
- `ThirdPartyApiException`: For third-party API errors

### Error Response Format
```json
{
  "error": "Error message",
  "validationType": "BVN|NIN|ADDRESS",
  "field": "fieldName"
}
```

## Mock Mode

For development and testing, the validation services can be run in mock mode by setting:
```bash
ENABLE_VALIDATION=false
```

In mock mode, all validations return successful responses with mock data.

## Security Features

1. **Password Hashing**: All passwords are hashed using BCrypt before storage
2. **JWT Authentication**: All validation endpoints require valid JWT tokens
3. **Role-based Access**: Validation endpoints require USER or ADMIN roles
4. **API Key Security**: Third-party API keys are stored as environment variables

## Testing

### Test Registration with Validation
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "password123",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+2348012345678",
    "bvn": "12345678901",
    "nin": "12345678901",
    "country": "Nigeria",
    "state": "Lagos",
    "lga": "Ikeja",
    "postalCode": "100001",
    "address": "123 Main Street"
  }'
```

### Test Individual Validation
```bash
curl -X POST http://localhost:8080/api/validation/bvn \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "bvn": "12345678901",
    "firstName": "John",
    "lastName": "Doe",
    "phone": "+2348012345678"
  }'
```

## Files Created/Modified

### New Files
- `BvnValidationRequest.java` - BVN validation request DTO
- `NinValidationRequest.java` - NIN validation request DTO
- `AddressValidationRequest.java` - Address validation request DTO
- `ValidationResponse.java` - Base validation response DTO
- `BvnValidationResponse.java` - BVN validation response DTO
- `NinValidationResponse.java` - NIN validation response DTO
- `ThirdPartyApiConfig.java` - Configuration for third-party APIs
- `HttpClientConfig.java` - HTTP client configuration
- `BvnValidationService.java` - BVN validation service
- `NinValidationService.java` - NIN validation service
- `AddressValidationService.java` - Address validation service
- `UserValidationService.java` - Comprehensive user validation service
- `ValidationController.java` - REST endpoints for validation services
- `ValidationException.java` - Custom validation exception
- `ThirdPartyApiException.java` - Custom third-party API exception

### Modified Files
- `AuthService.java` - Integrated validation into user registration
- `GlobalExceptionHandler.java` - Added exception handlers for new exceptions
- `application.properties` - Added third-party API configuration

## Next Steps

1. **Configure Real API Endpoints**: Replace the placeholder URLs with actual third-party API endpoints
2. **Set API Keys**: Configure real API keys for the third-party services
3. **Testing**: Test with real BVN/NIN data (in sandbox mode first)
4. **Monitoring**: Add logging and monitoring for API calls
5. **Rate Limiting**: Implement rate limiting for validation requests
6. **Caching**: Consider caching validation results to reduce API calls
