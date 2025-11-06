# Notification Service - TechTorque 2025

Email and In-App Notification service for the TechTorque Automobile Service Management System.

## Features

- ✅ Email notifications with Thymeleaf templates
- ✅ In-app notifications stored in database
- ✅ Multiple notification categories (APPOINTMENT, SERVICE, PAYMENT, PROJECT)
- ✅ Asynchronous notification sending
- ✅ Automatic retry for failed notifications
- ✅ Automatic cleanup of old notifications (30 days)
- ✅ JWT authentication via API Gateway
- ✅ RESTful API with Swagger documentation
- ✅ Unread notification tracking

## Technology Stack

- **Framework**: Spring Boot 3.5.6
- **Database**: PostgreSQL
- **Authentication**: JWT (via API Gateway headers)
- **Email**: Spring Mail with SMTP
- **Templates**: Thymeleaf
- **Port**: 8090

## Prerequisites

- Java 17+
- Maven 3.6+
- PostgreSQL 12+
- Database: `techtorque_notifications`

## Setup

### 1. Create Database

```sql
CREATE DATABASE techtorque_notifications;
```

### 2. Configure Environment

Set the database password environment variable:

**Windows (PowerShell):**
```powershell
$env:DB_PASS="techtorque123"
```

**Windows (CMD):**
```cmd
set DB_PASS=techtorque123
```

**Linux/Mac:**
```bash
export DB_PASS=techtorque123
```

### 3. Configure Email (Optional)

Edit `src/main/resources/application.properties`:

```properties
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
```

**Note**: If email is not configured, notifications will still be saved to the database but emails won't be sent.

### 4. Run Service

**Using Maven:**
```bash
cd notification-service
mvn clean install
mvn spring-boot:run
```

**Using the batch script (Windows):**
```bash
cd notification-service
run.bat
```

**Using JAR:**
```bash
java -jar target/notification-service-0.0.1-SNAPSHOT.jar
```

## API Endpoints

### Create Notification
`POST /api/v1/notify`

**Request:**
```json
{
  "userId": "user123",
  "type": "EMAIL",
  "category": "APPOINTMENT",
  "subject": "Appointment Confirmed",
  "message": "Your appointment has been confirmed for tomorrow at 10:00 AM",
  "recipientEmail": "customer@example.com"
}
```

**Response:**
```json
{
  "id": 1,
  "userId": "user123",
  "type": "EMAIL",
  "category": "APPOINTMENT",
  "subject": "Appointment Confirmed",
  "message": "Your appointment has been confirmed...",
  "status": "SENT",
  "createdAt": "2025-11-06T00:00:00",
  "sentAt": "2025-11-06T00:00:01"
}
```

### Get User Notifications
`GET /api/v1/notify/user/{userId}`

Returns all notifications for a user.

### Get Unread Notifications
`GET /api/v1/notify/user/{userId}/unread`

Returns only unread notifications.

### Get Unread Count
`GET /api/v1/notify/user/{userId}/unread/count`

**Response:**
```json
{
  "unreadCount": 5
}
```

### Mark as Read
`PUT /api/v1/notify/{notificationId}/read`

Marks a notification as read.

### Mark All as Read
`PUT /api/v1/notify/user/{userId}/read-all`

Marks all notifications as read for a user.

### Delete Notification
`DELETE /api/v1/notify/{notificationId}`

Deletes a specific notification.

### Health Check
`GET /api/v1/notify/health`

## Notification Types

- `EMAIL`: Sends email to recipient
- `IN_APP`: Stores in database for in-app display
- `SMS`: Placeholder for future SMS integration

## Notification Categories

- `APPOINTMENT`: Appointment-related notifications
- `SERVICE`: Service progress updates
- `PAYMENT`: Payment and billing notifications
- `PROJECT`: Project status updates

Each category has its own styled email template.

## Email Templates

Templates are located in `src/main/resources/templates/`:

- `email-generic.html` - Generic template (fallback)
- `email-appointment.html` - Appointment notifications (green theme)
- `email-service.html` - Service updates (orange theme)
- `email-payment.html` - Payment notifications (purple theme)
- `email-project.html` - Project updates (cyan theme)

## API Gateway Integration

Already configured in `API_Gateway/config.yaml`:

```yaml
- name: "notifications"
  path_prefix: "/api/v1/notify"
  target_url: "http://localhost:8090"
  strip_prefix: "/api/v1"
  auth_required: true
```

Access via gateway: `http://localhost:8080/api/v1/notify`

## Scheduled Tasks

### Cleanup Old Notifications
Runs daily at midnight to delete notifications older than 30 days.

### Retry Failed Notifications
Runs every hour to retry sending failed notifications.

## Integration Examples

### From Another Service

```java
@Autowired
private RestTemplate restTemplate;

public void sendNotification(String userId, String email, String subject, String message) {
    NotificationRequest request = NotificationRequest.builder()
        .userId(userId)
        .type("EMAIL")
        .category("APPOINTMENT")
        .subject(subject)
        .message(message)
        .recipientEmail(email)
        .build();

    restTemplate.postForObject(
        "http://localhost:8090/api/v1/notify",
        request,
        NotificationResponse.class
    );
}
```

### Via WebSocket Service

The WebSocket Service can trigger notifications when real-time updates occur.

## Swagger Documentation

API documentation available at:
`http://localhost:8090/swagger-ui/index.html`

## Troubleshooting

### Database Connection Failed
- Ensure PostgreSQL is running
- Verify database `techtorque_notifications` exists
- Check `DB_PASS` environment variable is set correctly
- Verify password matches your PostgreSQL configuration

### Email Not Sending
- Check SMTP configuration in `application.properties`
- For Gmail, you need an "App Password" (not your regular password)
- Enable "Less secure app access" or use OAuth2
- Service will still work for in-app notifications even if email fails

### Port Already in Use
- Check if another service is running on port 8090
- Change port in `application.properties`: `server.port=8090`

## Database Schema

The service automatically creates the following table:

```sql
CREATE TABLE notifications (
    id BIGSERIAL PRIMARY KEY,
    user_id VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    category VARCHAR(50) NOT NULL,
    subject VARCHAR(255) NOT NULL,
    message TEXT,
    recipient_email VARCHAR(255),
    recipient_phone VARCHAR(50),
    status VARCHAR(50) NOT NULL,
    sent_at TIMESTAMP,
    read_at TIMESTAMP,
    created_at TIMESTAMP NOT NULL,
    error_message TEXT
);
```

## Authors

TechTorque Development Team - 2025