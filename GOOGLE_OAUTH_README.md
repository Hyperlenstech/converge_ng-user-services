# Google OAuth Integration Documentation

This document describes the Google OAuth2 integration implemented for user authentication using Gmail accounts.

## 🚀 Features Implemented

### 1. **Google OAuth2 Authentication**
- **Status**: ✅ Fully implemented
- **Technology**: Spring Security OAuth2 Client
- **Integration**: Seamless Gmail account login
- **Security**: JWT token generation for OAuth users

### 2. **Dual Authentication Support**
- **Local Authentication**: Traditional username/password login
- **Google OAuth**: Gmail account authentication
- **Account Linking**: Automatic linking of OAuth accounts to existing users

### 3. **User Management**
- **Automatic User Creation**: New users created from Google OAuth data
- **Profile Data Sync**: Google profile information automatically populated
- **Email Verification**: Google verified emails marked as verified

## 🔧 Configuration

### Environment Variables
Set the following environment variables for Google OAuth integration:

```bash
# Google OAuth2 Configuration
GOOGLE_CLIENT_ID=your_google_client_id_here
GOOGLE_CLIENT_SECRET=your_google_client_secret_here
GOOGLE_REDIRECT_URI=http://localhost:8080/login/oauth2/code/google
```

### Google Cloud Console Setup
1. Go to [Google Cloud Console](https://console.cloud.google.com/)
2. Create a new project or select existing one
3. Enable Google+ API
4. Create OAuth2 credentials
5. Add authorized redirect URIs:
   - `http://localhost:8080/login/oauth2/code/google` (development)
   - `https://yourdomain.com/login/oauth2/code/google` (production)

### Application Properties

```properties
spring=
security=
oauth2=
client=
registration=
google=
client-id=${GOOGLE_CLIENT_ID:your_google_client_id}
client-secret=${GOOGLE_CLIENT_SECRET:your_google_client_secret}
redirect-uri=${GOOGLE_REDIRECT_URI:http://localhost:8080/login/oauth2/code/google}
scope=
-=openid
-=profile
-=email
```

## 📡 API Endpoints

### 1. **Get Available Authentication Providers**
```http
GET /api/auth/providers
```

**Response:**
```json
{
  "providers": ["local", "google"],
  "google": {
    "enabled": true,
    "authUrl": "/oauth2/authorization/google"
  }
}
```

### 2. **Get Google OAuth Information**
```http
GET /api/auth/oauth2/google
```

**Response:**
```json
{
  "authUrl": "/oauth2/authorization/google",
  "message": "Redirect to this URL to initiate Google OAuth authentication",
  "redirectUrl": "http://localhost:8080/login/oauth2/code/google"
}
```

### 3. **Initiate Google OAuth Login**
```http
GET /oauth2/authorization/google
```
**Note:** This endpoint redirects users to Google's OAuth consent screen.

### 4. **OAuth Callback**
```http
GET /login/oauth2/code/google
```
**Note:** This endpoint is automatically handled by Spring Security OAuth2.

## 🔄 Authentication Flow

### 1. **Frontend Integration**
```javascript
// Redirect user to Google OAuth
window.location.href = '/oauth2/authorization/google';

// Or use the API endpoint
fetch('/api/auth/oauth2/google')
  .then(response => response.json())
  .then(data => {
    window.location.href = data.authUrl;
  });
```

### 2. **OAuth Success Response**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "username": "user@example.com",
  "email": "user@example.com",
  "role": "USER",
  "provider": "GOOGLE",
  "profilePictureUrl": "https://lh3.googleusercontent.com/...",
  "emailVerified": true,
  "message": "Welcome! Account created successfully.",
  "isNewUser": true
}
```

### 3. **OAuth Failure Response**
```json
{
  "token": null,
  "username": null,
  "email": null,
  "role": null,
  "provider": null,
  "profilePictureUrl": null,
  "emailVerified": false,
  "message": "OAuth authentication failed: Access denied",
  "isNewUser": false
}
```

## 🗄️ Database Schema Changes

### User Entity Updates
```sql
-- New columns added to users table
ALTER TABLE users ADD COLUMN provider VARCHAR(50);
ALTER TABLE users ADD COLUMN provider_id VARCHAR(255);
ALTER TABLE users ADD COLUMN profile_picture_url TEXT;
ALTER TABLE users ADD COLUMN email_verified BOOLEAN DEFAULT FALSE;

-- Make password nullable for OAuth users
ALTER TABLE users ALTER COLUMN password DROP NOT NULL;

-- Add indexes for performance
CREATE INDEX idx_users_provider_provider_id ON users(provider, provider_id);
CREATE INDEX idx_users_email_provider ON users(email, provider);
```

## 🔐 Security Features

### 1. **JWT Token Generation**
- OAuth users receive JWT tokens just like local users
- Tokens contain user role and authentication status
- Same token validation for both authentication methods

### 2. **Account Linking**
- Existing users can link Google accounts
- Email-based account matching
- Prevents duplicate accounts

### 3. **Data Privacy**
- Only necessary Google profile data is stored
- Profile pictures stored as URLs (not downloaded)
- Email verification status preserved

## 🧪 Testing

### 1. **Test OAuth Flow**
```bash
# Get available providers
curl -X GET http://localhost:8080/api/auth/providers

# Get Google OAuth info
curl -X GET http://localhost:8080/api/auth/oauth2/google

# Test OAuth callback (after Google authentication)
curl -X GET http://localhost:8080/login/oauth2/code/google
```

### 2. **Test with Postman**
1. Send GET request to `/oauth2/authorization/google`
2. Complete Google authentication in browser
3. Check callback response for JWT token

### 3. **Frontend Integration Test**
```html
<!DOCTYPE html>
<html>
<head>
    <title>OAuth Test</title>
</head>
<body>
    <button onclick="loginWithGoogle()">Login with Google</button>
    
    <script>
        function loginWithGoogle() {
            window.location.href = '/oauth2/authorization/google';
        }
    </script>
</body>
</html>
```

## 📁 Files Created/Modified

### New Files Created
- `AuthProvider.java` - Enum for authentication providers
- `GoogleOAuthUserInfo.java` - DTO for Google user information
- `OAuthResponse.java` - DTO for OAuth authentication response
- `OAuth2Config.java` - Configuration class for OAuth2 settings
- `GoogleOAuthService.java` - Service for processing OAuth users
- `OAuth2AuthenticationSuccessHandler.java` - Success handler for OAuth
- `OAuth2AuthenticationFailureHandler.java` - Failure handler for OAuth
- `OAuthController.java` - REST endpoints for OAuth operations

### Modified Files
- `User.java` - Added OAuth fields and constructors
- `UserRepository.java` - Added OAuth-specific queries
- `SecurityConfig.java` - Added OAuth2 configuration
- `AuthController.java` - Added OAuth endpoints
- `application.properties` - Added Google OAuth configuration
- `pom.xml` - Added OAuth2 client dependency

## 🚀 Deployment

### 1. **Environment Setup**
```bash
# Set environment variables
export GOOGLE_CLIENT_ID="your_production_client_id"
export GOOGLE_CLIENT_SECRET="your_production_client_secret"
export GOOGLE_REDIRECT_URI="https://yourdomain.com/login/oauth2/code/google"
```

### 2. **Google Cloud Console**
- Add production domain to authorized origins
- Update redirect URIs for production
- Enable required APIs

### 3. **Database Migration**
```bash
# Run database migration to add OAuth columns
mvn flyway:migrate
```

## 🔍 Troubleshooting

### Common Issues

1. **"Invalid redirect URI"**
   - Check Google Cloud Console settings
   - Ensure redirect URI matches exactly

2. **"Client ID not found"**
   - Verify environment variables are set
   - Check application.properties configuration

3. **"Access denied"**
   - User cancelled OAuth consent
   - Check OAuth scopes configuration

4. **Database errors**
   - Ensure new columns are added to database
   - Check database migration scripts

### Debug Mode
```properties
# Enable OAuth debugging
logging.level.org.springframework.security=DEBUG
logging.level.org.springframework.security.oauth2=DEBUG
```

## 📈 Monitoring

### Logs to Monitor
- OAuth authentication success/failure
- User creation from OAuth
- Account linking events
- JWT token generation

### Metrics to Track
- OAuth vs local authentication ratio
- New user registrations via OAuth
- Authentication failure rates
- Account linking success rates

## 🔄 Future Enhancements

1. **Additional Providers**
   - Facebook OAuth
   - Twitter OAuth
   - GitHub OAuth

2. **Enhanced Security**
   - Two-factor authentication for OAuth users
   - Account unlinking functionality
   - OAuth token refresh handling

3. **User Experience**
   - Custom OAuth consent screen
   - Progressive profile completion
   - Social login buttons in UI

## 📞 Support

For issues related to Google OAuth integration:
1. Check Google Cloud Console configuration
2. Verify environment variables
3. Review application logs
4. Test with different Google accounts

The Google OAuth integration provides a seamless, secure way for users to authenticate using their Gmail accounts while maintaining compatibility with the existing local authentication system.
