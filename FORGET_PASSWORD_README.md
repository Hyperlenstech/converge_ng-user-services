# Forget/Reset Password System Documentation

This document describes the complete forget/reset password implementation with email notifications and RabbitMQ integration.

## 🚀 Features Implemented

### 1. **Complete Forget Password Flow**
- **Step 1**: Submit email address
- **Step 2**: Verify 6-digit code sent via email
- **Step 3**: Reset password with new credentials

### 2. **Email Notification System**
- **SMTP Integration**: Third-party email service support
- **HTML Templates**: Beautiful, responsive email templates
- **RabbitMQ Queuing**: Asynchronous email processing
- **Template Engine**: FreeMarker for dynamic content

### 3. **Security Features**
- **Rate Limiting**: Max 3 requests per hour per email
- **Code Expiry**: 15-minute expiration for verification codes
- **One-time Use**: Codes become invalid after use
- **Secure Generation**: Cryptographically secure random codes

### 4. **Database Schema**
- **EmailVerificationCode Entity**: Stores verification codes with metadata
- **Status Tracking**: PENDING, VERIFIED, USED, EXPIRED
- **Audit Trail**: Creation time, expiry time, usage time

## 🔧 Configuration

### Environment Variables
```bash
# SMTP Configuration
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=your_email@gmail.com
SMTP_PASSWORD=your_app_password

# RabbitMQ Configuration
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest
RABBITMQ_VHOST=/

# Application Configuration
BASE_URL=http://localhost:8080
```

### Gmail SMTP Setup
1. Enable 2-Factor Authentication on your Gmail account
2. Generate an App Password:
   - Go to Google Account settings
   - Security → 2-Step Verification → App passwords
   - Generate password for "Mail"
3. Use the App Password in `SMTP_PASSWORD`

### Application Properties
```properties
# Email Configuration
spring.mail.host=${SMTP_HOST:smtp.gmail.com}
spring.mail.port=${SMTP_PORT:587}
spring.mail.username=${SMTP_USERNAME:your_email@gmail.com}
spring.mail.password=${SMTP_PASSWORD:your_app_password}

# RabbitMQ Configuration
spring.rabbitmq.host=${RABBITMQ_HOST:localhost}
spring.rabbitmq.port=${RABBITMQ_PORT:5672}
spring.rabbitmq.username=${RABBITMQ_USERNAME:guest}
spring.rabbitmq.password=${RABBITMQ_PASSWORD:guest}

# FreeMarker Configuration
spring.freemarker.template-loader-path=classpath:/templates/
spring.freemarker.suffix=.html
spring.freemarker.cache=false
```

## 📡 API Endpoints

### 1. **Initiate Forget Password**
```http
POST /api/auth/password/forget
Content-Type: application/json

{
  "email": "user@example.com"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Verification code sent to your email",
  "email": "user@example.com",
  "sentAt": "2024-01-01T12:00:00",
  "expiryMinutes": 15
}
```

### 2. **Verify Code**
```http
POST /api/auth/password/verify-code
Content-Type: application/json

{
  "email": "user@example.com",
  "code": "123456"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Verification code is valid",
  "email": "user@example.com",
  "verified": true,
  "verifiedAt": "2024-01-01T12:05:00"
}
```

### 3. **Reset Password**
```http
POST /api/auth/password/reset
Content-Type: application/json

{
  "email": "user@example.com",
  "code": "123456",
  "newPassword": "newSecurePassword123",
  "confirmPassword": "newSecurePassword123"
}
```

**Response:**
```json
{
  "success": true,
  "message": "Password reset successfully",
  "email": "user@example.com",
  "resetAt": "2024-01-01T12:10:00"
}
```

### 4. **Check Status**
```http
GET /api/auth/password/status/user@example.com
```

**Response:**
```json
{
  "email": "user@example.com",
  "canRequestReset": true,
  "message": "Password reset is available"
}
```

## 🔄 Email Templates

### 1. **Forget Password Email**
- **Template**: `forget-password-email.html`
- **Variables**: firstName, lastName, email, verificationCode
- **Features**: Responsive design, security warnings, clear instructions

### 2. **Welcome Email**
- **Template**: `welcome-email.html`
- **Variables**: firstName, lastName, username, email, accountType, registrationDate, loginUrl
- **Features**: Feature highlights, security tips, social links

## 🗄️ Database Schema

### EmailVerificationCode Table
```sql
CREATE TABLE email_verification_codes (
    id BIGSERIAL PRIMARY KEY,
    email VARCHAR(100) NOT NULL,
    code VARCHAR(10) NOT NULL,
    type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP,
    used_at TIMESTAMP,
    user_agent TEXT,
    ip_address VARCHAR(45)
);

-- Indexes
CREATE INDEX idx_email_verification_email_type_status ON email_verification_codes(email, type, status);
CREATE INDEX idx_email_verification_expires_at ON email_verification_codes(expires_at);
```

### User Table Updates
```sql
-- Password is now nullable for OAuth users
ALTER TABLE users ALTER COLUMN password DROP NOT NULL;

-- Add OAuth fields
ALTER TABLE users ADD COLUMN provider VARCHAR(50);
ALTER TABLE users ADD COLUMN provider_id VARCHAR(255);
ALTER TABLE users ADD COLUMN profile_picture_url TEXT;
ALTER TABLE users ADD COLUMN email_verified BOOLEAN DEFAULT FALSE;
```

## 🧪 Testing

### 1. **Interactive Test Page**
- **URL**: `http://localhost:8080/forget-password-test.html`
- **Features**: Step-by-step wizard, real-time validation, response display

### 2. **API Testing with cURL**
```bash
# Step 1: Submit email
curl -X POST http://localhost:8080/api/auth/password/forget \
  -H "Content-Type: application/json" \
  -d '{"email": "test@example.com"}'

# Step 2: Verify code (check your email for the code)
curl -X POST http://localhost:8080/api/auth/password/verify-code \
  -H "Content-Type: application/json" \
  -d '{"email": "test@example.com", "code": "123456"}'

# Step 3: Reset password
curl -X POST http://localhost:8080/api/auth/password/reset \
  -H "Content-Type: application/json" \
  -d '{"email": "test@example.com", "code": "123456", "newPassword": "newPass123", "confirmPassword": "newPass123"}'
```

### 3. **Frontend Integration**
```javascript
// Step 1: Submit email
const submitEmail = async (email) => {
  const response = await fetch('/api/auth/password/forget', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email })
  });
  return await response.json();
};

// Step 2: Verify code
const verifyCode = async (email, code) => {
  const response = await fetch('/api/auth/password/verify-code', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, code })
  });
  return await response.json();
};

// Step 3: Reset password
const resetPassword = async (email, code, newPassword, confirmPassword) => {
  const response = await fetch('/api/auth/password/reset', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ email, code, newPassword, confirmPassword })
  });
  return await response.json();
};
```

## 🔐 Security Features

### 1. **Rate Limiting**
- Maximum 3 verification requests per hour per email
- Prevents abuse and spam

### 2. **Code Security**
- 6-digit random codes
- 15-minute expiration
- One-time use only
- Cryptographically secure generation

### 3. **Data Protection**
- Email addresses validated
- Passwords hashed with BCrypt
- Audit trail for all operations

### 4. **Error Handling**
- Graceful error responses
- No sensitive information leaked
- Comprehensive logging

## 📁 Files Created/Modified

### New Files Created (20 files)
- **Entities**: `EmailVerificationCode.java`, `VerificationType.java`, `VerificationStatus.java`
- **DTOs**: `ForgetPasswordRequest.java`, `VerifyCodeRequest.java`, `ResetPasswordRequest.java`, `ForgetPasswordResponse.java`, `VerifyCodeResponse.java`, `ResetPasswordResponse.java`, `EmailMessage.java`
- **Services**: `ForgetPasswordService.java`, `NotificationService.java`, `EmailMessageListener.java`
- **Controllers**: `ForgetPasswordController.java`
- **Configuration**: `RabbitMQConfig.java`
- **Templates**: `forget-password-email.html`, `welcome-email.html`
- **Test Pages**: `forget-password-test.html`
- **Documentation**: `FORGET_PASSWORD_README.md`

### Modified Files (4 files)
- **AuthService.java** - Added welcome email integration
- **application.properties** - Added email and RabbitMQ configuration
- **pom.xml** - Added email, RabbitMQ, and FreeMarker dependencies
- **User.java** - Already had OAuth fields (verified complete)

## 🚀 Deployment

### 1. **Prerequisites**
- RabbitMQ server running
- SMTP server configured
- Database with new tables

### 2. **Environment Setup**
```bash
# Set required environment variables
export SMTP_HOST=smtp.gmail.com
export SMTP_USERNAME=your_email@gmail.com
export SMTP_PASSWORD=your_app_password
export RABBITMQ_HOST=localhost
export RABBITMQ_USERNAME=guest
export RABBITMQ_PASSWORD=guest
```

### 3. **Database Migration**
```bash
# Run database migration
mvn flyway:migrate
```

### 4. **Start Services**
```bash
# Start RabbitMQ (if not running)
sudo systemctl start rabbitmq-server

# Start the application
mvn spring-boot:run
```

## 🔍 Monitoring

### 1. **Logs to Monitor**
- Email sending success/failure
- Verification code generation
- Password reset attempts
- RabbitMQ message processing

### 2. **Metrics to Track**
- Password reset completion rate
- Email delivery success rate
- Code verification success rate
- Average processing time

### 3. **RabbitMQ Management**
- Access: `http://localhost:15672`
- Monitor queue depths
- Check failed message counts
- Review message processing rates

## 🛠️ Troubleshooting

### Common Issues

1. **"Email not sent"**
   - Check SMTP configuration
   - Verify Gmail App Password
   - Check RabbitMQ connection

2. **"Verification code invalid"**
   - Check code expiration (15 minutes)
   - Verify code hasn't been used
   - Check rate limiting

3. **"RabbitMQ connection failed"**
   - Ensure RabbitMQ server is running
   - Check connection credentials
   - Verify network connectivity

### Debug Mode
```properties
# Enable debug logging
logging.level.com.hyperlens.convergeng=DEBUG
logging.level.org.springframework.mail=DEBUG
logging.level.org.springframework.amqp=DEBUG
```

## 🔄 Future Enhancements

1. **Additional Providers**
   - SMS verification
   - WhatsApp notifications
   - Push notifications

2. **Enhanced Security**
   - Two-factor authentication
   - Biometric verification
   - Device fingerprinting

3. **User Experience**
   - Remember device option
   - Password strength indicator
   - Account recovery options

The forget password system is now fully implemented with enterprise-grade security, beautiful email templates, and robust error handling. The system supports both traditional email/password users and OAuth users seamlessly.

