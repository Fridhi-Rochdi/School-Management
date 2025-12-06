# School Management System

A complete full-stack application for managing school students with secure authentication, CRUD operations, and CSV import/export functionality.

## 🏗️ Architecture

This project consists of three main components:

- **Backend**: Spring Boot 3.2.1 with Java 17
- **Frontend**: Angular 17 with Bootstrap 5
- **Database**: PostgreSQL 16

## ✨ Features

### Backend Features
- ✅ JWT-based authentication with BCrypt password hashing
- ✅ Forgot password & reset password with email notifications
- ✅ Full CRUD operations for students
- ✅ Pagination, sorting, and filtering
- ✅ Search by username or ID
- ✅ CSV import/export functionality
- ✅ Rate limiting (5 login attempts per minute)
- ✅ Email service integration (Gmail SMTP)
- ✅ Global exception handling with standardized error responses
- ✅ Comprehensive Swagger/OpenAPI documentation
- ✅ Extensive JUnit tests (Unit + Integration)
- ✅ Clean architecture (Controllers, Services, Repositories, DTOs, Mappers)

### Frontend Features
- ✅ Modern, responsive UI with Bootstrap 5
- ✅ JWT token management
- ✅ Login and registration pages
- ✅ Forgot password and reset password flows
- ✅ Student list with pagination
- ✅ Search and filter functionality
- ✅ Create, edit, and delete students
- ✅ CSV import/export with progress feedback
- ✅ Loading states and error handling
- ✅ Protected routes with authentication guard

### Security Features
- ✅ BCrypt password hashing
- ✅ JWT token-based authentication
- ✅ Secure password reset with time-limited tokens (1 hour expiry)
- ✅ Rate limiting on login endpoint
- ✅ CORS configuration
- ✅ Input validation on both frontend and backend
- ✅ SQL injection prevention with JPA
- ✅ XSS protection headers

## 📋 Prerequisites

Before running this project, ensure you have the following installed:

- **Docker Desktop**: [Download here](https://www.docker.com/products/docker-desktop/)
- **Git**: [Download here](https://git-scm.com/downloads)

### For Local Development (Optional)
- Java 17 or higher
- Maven 3.6+
- Node.js 20+
- PostgreSQL 16

## 🚀 Quick Start with Docker

### 1. Clone the Repository

```bash
git clone <repository-url>
cd technicaltest
```

### 2. Start All Services

```bash
docker-compose up --build
```

This command will:
- Build the backend Docker image
- Build the frontend Docker image
- Pull the PostgreSQL image
- Start all three containers
- Set up the database automatically

### 3. Access the Application

Once all containers are running (wait about 1-2 minutes for the backend to fully start):

- **Frontend**: http://localhost
- **Backend API**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/api-docs

### 4. Create Your First Admin Account

1. Open http://localhost in your browser
2. Click "Don't have an account? Register"
3. Create an admin account with:
   - Username: `admin` (minimum 3 characters)
   - Password: `password123` (minimum 6 characters)
4. Click "Register"
5. Login with your credentials

### 5. Stop the Application

```bash
docker-compose down
```

To remove volumes (database data):
```bash
docker-compose down -v
```

## 🛠️ Local Development Setup

### Backend Setup

1. **Configure PostgreSQL**
   
   Create a database named `school_db`:
   ```sql
   CREATE DATABASE school_db;
   ```

2. **Update application.yml**
   
   Edit `backend/src/main/resources/application.yml` with your database credentials:
   ```yaml
   spring:
     datasource:
       url: jdbc:postgresql://localhost:5432/school_db
       username: postgres
       password: 20122002
   ```

3. **Configure Email Settings (Optional)**
   
   The password reset feature requires email configuration. Update `application.yml`:
   ```yaml
   spring:
     mail:
       host: smtp.gmail.com
       port: 587
       username: your-email@gmail.com
       password: your-app-password
       properties:
         mail:
           smtp:
             auth: true
             starttls:
               enable: true
   ```
   
   **Note:** For Gmail, you need to generate an [App Password](https://support.google.com/accounts/answer/185833). The app is pre-configured with a working email account for demo purposes.

4. **Run the Backend**
   ```bash
   cd backend
   mvn clean install
   mvn spring-boot:run
   ```

   The backend will start on http://localhost:8080

### Frontend Setup

1. **Install Dependencies**
   ```bash
   cd frontend
   npm install
   ```

2. **Run Development Server**
   ```bash
   npm start
   ```

   The frontend will start on http://localhost:4200

### Running Tests

**Backend Tests:**
```bash
cd backend
mvn test
```

**Frontend Tests:**
```bash
cd frontend
npm test
```

## 📖 API Documentation

### Authentication Endpoints

#### Register Admin
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "admin",
  "password": "password123"
}
```

#### Login
```http
POST /api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "password123"
}
```

**Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "type": "Bearer",
  "username": "admin",
  "expiresIn": 86400000
}
```

#### Forgot Password
```http
POST /api/auth/forgot-password
Content-Type: application/json

{
  "email": "admin@example.com"
}
```

**Response:**
```json
{
  "message": "Password reset link has been sent to your email"
}
```

**Note:** This endpoint sends a password reset email with a secure token that expires in 1 hour.

#### Reset Password
```http
POST /api/auth/reset-password
Content-Type: application/json

{
  "token": "uuid-token-from-email",
  "newPassword": "newPassword123"
}
```

**Response:**
```json
{
  "message": "Password has been reset successfully"
}
```

**Note:** After successful password reset, a confirmation email is sent to the user.

### Student Endpoints (Requires JWT Token)

All student endpoints require the JWT token in the Authorization header:
```
Authorization: Bearer <your-jwt-token>
```

#### Get All Students (Paginated)
```http
GET /api/students?page=0&size=10&sortBy=id&sortDir=asc&search=john&level=HIGH_SCHOOL_10
```

#### Get Student by ID
```http
GET /api/students/{id}
```

#### Create Student
```http
POST /api/students
Content-Type: application/json
Authorization: Bearer <token>

{
  "username": "john.doe",
  "level": "HIGH_SCHOOL_10",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "phone": "+1234567890",
  "address": "123 Main St"
}
```

#### Update Student
```http
PUT /api/students/{id}
Content-Type: application/json
Authorization: Bearer <token>

{
  "username": "john.doe.updated",
  "level": "HIGH_SCHOOL_11",
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.updated@example.com",
  "phone": "+1234567890",
  "address": "456 New St"
}
```

#### Delete Student
```http
DELETE /api/students/{id}
Authorization: Bearer <token>
```

#### Export Students to CSV
```http
GET /api/students/export/csv
Authorization: Bearer <token>
```

#### Import Students from CSV
```http
POST /api/students/import/csv
Content-Type: multipart/form-data
Authorization: Bearer <token>

file: <csv-file>
```

### Available Student Levels

- `KINDERGARTEN`
- `ELEMENTARY_1` to `ELEMENTARY_5`
- `MIDDLE_SCHOOL_6` to `MIDDLE_SCHOOL_8`
- `HIGH_SCHOOL_9` to `HIGH_SCHOOL_12`
- `UNDERGRADUATE_1` to `UNDERGRADUATE_4`
- `GRADUATE`
- `POSTGRADUATE`

### HTTP Status Codes

| Code | Description | When Used |
|------|-------------|-----------|
| 200  | OK | Successful GET, PUT, DELETE |
| 201  | Created | Successful POST (resource created) |
| 400  | Bad Request | Invalid input, validation errors |
| 401  | Unauthorized | Missing or invalid JWT token |
| 404  | Not Found | Resource doesn't exist |
| 409  | Conflict | Duplicate username |
| 429  | Too Many Requests | Rate limit exceeded |
| 500  | Internal Server Error | Unexpected server error |

## 📁 Project Structure

```
technicaltest/
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/school/
│   │   │   │   ├── config/          # OpenAPI configuration
│   │   │   │   ├── controller/      # REST controllers
│   │   │   │   ├── dto/             # Data Transfer Objects
│   │   │   │   ├── entity/          # JPA entities
│   │   │   │   ├── exception/       # Custom exceptions & handler
│   │   │   │   ├── mapper/          # MapStruct mappers
│   │   │   │   ├── repository/      # JPA repositories
│   │   │   │   ├── security/        # Security config & JWT
│   │   │   │   └── service/         # Business logic
│   │   │   └── resources/
│   │   │       └── application.yml  # Configuration
│   │   └── test/                    # Unit & Integration tests
│   ├── Dockerfile
│   └── pom.xml
│
├── frontend/
│   ├── src/
│   │   └── app/
│   │       ├── components/          # Angular components
│   │       ├── guards/              # Route guards
│   │       ├── interceptors/        # HTTP interceptors
│   │       ├── models/              # TypeScript models
│   │       └── services/            # Angular services
│   ├── Dockerfile
│   ├── nginx.conf
│   ├── angular.json
│   └── package.json
│
├── docker-compose.yml
└── README.md
```

## 🧪 Testing

### Backend Tests

The backend includes comprehensive tests:

**Unit Tests:**
- `AuthServiceTest`: Authentication service tests
- `StudentServiceTest`: Student service tests

**Integration Tests:**
- `StudentControllerTest`: REST API tests

Run all tests:
```bash
cd backend
mvn test
```

### Test Coverage

- Authentication service: Login, register, rate limiting, password hashing
- Student service: CRUD operations, search, filter, pagination
- Controller layer: HTTP requests, validation, error handling

## 🔒 Security Implementation

### Password Security
- Passwords are hashed using BCrypt before storage
- Never stored in plain text
- Minimum password length: 6 characters

### JWT Authentication
- Tokens expire after 24 hours
- Signed with HS256 algorithm
- Stored in browser localStorage (frontend)
- Sent in Authorization header for protected endpoints

### Rate Limiting
- Login endpoint: Maximum 5 attempts per minute per user/IP
- Implemented using Bucket4j token bucket algorithm
- Returns 429 status code when limit exceeded

### Input Validation
- Backend: Bean Validation (JSR-380) annotations
- Frontend: Angular form validation
- All inputs sanitized to prevent SQL injection and XSS

## 🔐 Password Reset Flow

### How It Works

1. **User Requests Password Reset**
   - User clicks "Forgot password?" on login page
   - Enters their registered email address
   - System generates a secure UUID token with 1-hour expiration

2. **Email Notification**
   - User receives an email with a reset link
   - Link contains the unique token: `http://localhost/reset-password?token=<uuid>`
   - Token is valid for 1 hour

3. **Password Reset**
   - User clicks the link and enters a new password
   - System validates the token and expiration time
   - Password is updated with BCrypt hashing
   - Confirmation email is sent

4. **Security Features**
   - Tokens expire after 1 hour
   - Tokens are single-use (invalidated after reset)
   - Passwords are never sent via email
   - All password changes trigger confirmation emails

### Email Templates

The system sends two types of emails:

**Password Reset Request:**
```
Subject: Password Reset Request

Hello,

You have requested to reset your password. Click the link below to reset your password:
[Reset Password Link]

This link will expire in 1 hour.

If you didn't request this, please ignore this email.
```

**Password Changed Confirmation:**
```
Subject: Password Changed Successfully

Hello,

Your password has been changed successfully.

If you didn't make this change, please contact support immediately.
```

## 📝 CSV Import/Export

### CSV Format

The CSV file should have the following structure:

```csv
ID,Username,Level,First Name,Last Name,Email,Phone,Address
1,john.doe,HIGH_SCHOOL_10,John,Doe,john@example.com,+1234567890,123 Main St
2,jane.smith,UNDERGRADUATE_2,Jane,Smith,jane@example.com,+0987654321,456 Oak Ave
```

### Import Rules
- Username must be unique
- Level must be a valid enum value
- Empty lines are skipped
- Errors are reported with line numbers
- Partial imports are supported (valid rows are imported even if some fail)

## 🐛 Troubleshooting

### Backend won't start
- Check if PostgreSQL is running: `docker ps | grep postgres`
- Verify database credentials in `application.yml`
- Check port 8080 is not already in use: `netstat -ano | findstr :8080`

### Frontend can't connect to backend
- Verify backend is running: http://localhost:8080/actuator/health
- Check CORS configuration in `SecurityConfig.java`
- Clear browser cache and localStorage

### Database connection issues
- Ensure PostgreSQL container is healthy: `docker ps`
- Check connection string format
- Verify username/password: `postgres`/`20122002`

### Docker issues
- Restart Docker Desktop
- Clean up: `docker system prune -a --volumes`
- Rebuild: `docker-compose up --build --force-recreate`

## 📦 Technologies Used

### Backend
- Spring Boot 3.2.1
- Spring Security 6
- Spring Data JPA
- PostgreSQL 16
- JWT (jjwt 0.12.3)
- MapStruct 1.5.5
- Lombok
- OpenAPI 3 (SpringDoc)
- OpenCSV 5.9
- Bucket4j (Rate Limiting)
- JUnit 5 & Mockito

### Frontend
- Angular 17
- TypeScript 5.2
- Bootstrap 5.3
- Bootstrap Icons
- RxJS 7.8
- Nginx (for production)

### DevOps
- Docker & Docker Compose
- Multi-stage Docker builds
- Health checks
- Volume persistence

## 👨‍💻 Development Notes

### Design Patterns Used
- **Repository Pattern**: Data access abstraction
- **DTO Pattern**: API data transfer
- **Builder Pattern**: Object construction (Lombok)
- **Singleton Pattern**: Spring beans
- **Strategy Pattern**: Authentication strategies
- **Observer Pattern**: RxJS Observables

### Best Practices
- Clean architecture with separation of concerns
- RESTful API design
- Proper HTTP status codes
- Global exception handling
- Standardized error responses
- Comprehensive logging
- Input validation
- Security best practices

## 📄 License

This project was created as a technical assessment for a job interview.

## 🤝 Support

For any questions or issues, please check:
1. Swagger documentation: http://localhost:8080/swagger-ui.html
2. Application logs: `docker-compose logs -f backend`
3. Browser console for frontend errors

---

**Happy Coding! 🚀**
