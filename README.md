# Spring Boot OAuth2 Google Login

A production-ready implementation of OAuth2 Google Login using Spring Boot 3.4, Spring Security 6, and JWT — following industry standards and best practices.

---

## Table of Contents

- [Technology Stack](#technology-stack)
- [Project Structure](#project-structure)
- [How It Works](#how-it-works)
- [API Workflow](#api-workflow)
- [Quick Start Guide](#quick-start-guide)
- [Google OAuth2 Setup](#google-oauth2-setup)
- [API Endpoints Reference](#api-endpoints-reference)
- [Swagger UI Guide](#swagger-ui-guide)
- [Testing](#testing)
- [Advantages & Industry Best Practices Applied](#advantages--industry-best-practices-applied)
- [Scaling to Production](#scaling-to-production)

---

## Technology Stack

| Technology            | Version  | Purpose                              |
|-----------------------|----------|--------------------------------------|
| Spring Boot           | 3.4.3    | Application framework                |
| Spring Security       | 6.x      | Security & OAuth2 client             |
| Spring Data JPA       | 3.4.x    | Database access / Hibernate ORM      |
| H2 Database           | Runtime  | In-memory DB for demo                |
| JJWT (jjwt-api)      | 0.12.6   | JWT generation and validation        |
| SpringDoc OpenAPI     | 2.8.3    | Swagger UI                           |
| Lombok                | Latest   | Boilerplate reduction                |
| Mockito               | (via BOM)| Unit testing                         |
| Java                  | 17       | Language version                     |
| Maven                 | 3.x      | Build tool                           |

---

## Project Structure

```
src/
├── main/
│   ├── java/com/example/oauth2login/
│   │   ├── OAuth2LoginApplication.java          # Application entry point
│   │   ├── config/
│   │   │   ├── SecurityConfig.java              # Spring Security filter chain
│   │   │   └── SwaggerConfig.java               # OpenAPI / Swagger UI config
│   │   ├── controller/
│   │   │   ├── AuthController.java              # /api/auth/** endpoints
│   │   │   └── UserController.java              # /api/users/** endpoints
│   │   ├── dto/
│   │   │   ├── ApiResponse.java                 # Generic response wrapper
│   │   │   ├── AuthResponse.java                # JWT token response
│   │   │   ├── TokenValidationResponse.java     # Token validation result
│   │   │   └── UserDto.java                     # Public user data
│   │   ├── entity/
│   │   │   ├── AuthProvider.java                # Enum: GOOGLE, LOCAL
│   │   │   ├── Role.java                        # Enum: USER, ADMIN
│   │   │   └── User.java                        # JPA entity
│   │   ├── exception/
│   │   │   ├── GlobalExceptionHandler.java      # Centralised error handling
│   │   │   ├── OAuth2AuthenticationProcessingException.java
│   │   │   └── ResourceNotFoundException.java
│   │   ├── repository/
│   │   │   └── UserRepository.java              # Spring Data JPA repository
│   │   ├── security/
│   │   │   ├── CurrentUser.java                 # @AuthenticationPrincipal alias
│   │   │   ├── CustomOAuth2UserService.java     # Loads/registers OAuth2 user
│   │   │   ├── GoogleOAuth2UserInfo.java        # Parses Google user attributes
│   │   │   ├── JwtAuthenticationFilter.java     # Validates Bearer token per-request
│   │   │   ├── JwtTokenProvider.java            # JWT generation & validation
│   │   │   ├── OAuth2AuthenticationFailureHandler.java
│   │   │   ├── OAuth2AuthenticationSuccessHandler.java # Issues JWT on success
│   │   │   ├── OAuth2UserInfo.java              # Abstract provider info
│   │   │   ├── OAuth2UserInfoFactory.java       # Provider strategy factory
│   │   │   └── UserPrincipal.java               # Unified UserDetails + OAuth2User
│   │   └── service/
│   │       └── UserService.java                 # Business logic
│   └── resources/
│       ├── application.yml                      # App configuration
│       └── static/
│           ├── index.html                       # Demo landing page
│           ├── auth-success.html                # Post-login token display
│           └── auth-error.html                  # OAuth2 failure page
└── test/
    └── java/com/example/oauth2login/
        ├── OAuth2LoginApplicationTests.java     # Context load test
        ├── controller/
        │   └── AuthControllerTest.java          # Controller layer tests
        ├── security/
        │   └── JwtTokenProviderTest.java        # JWT unit tests
        └── service/
            └── UserServiceTest.java             # Service layer tests
```

---

## How It Works

### Architecture Overview

```
Browser / API Client
        │
        ▼
┌───────────────────────────────┐
│   Spring Boot Application     │
│                               │
│  ┌─────────────────────────┐  │
│  │  JwtAuthenticationFilter│  │  ← Validates Bearer token on each request
│  │  (OncePerRequestFilter) │  │
│  └─────────────┬───────────┘  │
│                │               │
│  ┌─────────────▼───────────┐  │
│  │   SecurityFilterChain   │  │
│  │  - CORS                 │  │
│  │  - CSRF Disabled        │  │
│  │  - Session: STATELESS   │  │
│  │  - OAuth2 Login         │  │
│  └─────────────┬───────────┘  │
│                │               │
│  ┌─────────────▼───────────┐  │
│  │   Controllers           │  │
│  │   (Auth / User)         │  │
│  └─────────────┬───────────┘  │
│                │               │
│  ┌─────────────▼───────────┐  │
│  │   Service Layer         │  │
│  └─────────────┬───────────┘  │
│                │               │
│  ┌─────────────▼───────────┐  │
│  │   Repository (JPA)      │  │
│  └─────────────┬───────────┘  │
│                │               │
│  ┌─────────────▼───────────┐  │
│  │   H2 / Database         │  │
│  └─────────────────────────┘  │
└───────────────────────────────┘
```

### OAuth2 + JWT Authentication Flow

```
Step 1: User visits http://localhost:8080/oauth2/authorization/google
        │
        ▼
Step 2: Spring Security builds the Google authorization URL and redirects the browser
        (includes state parameter to prevent CSRF)
        │
        ▼
Step 3: User logs in to Google and grants permission
        │
        ▼
Step 4: Google redirects to http://localhost:8080/login/oauth2/code/google?code=AUTH_CODE&state=STATE
        │
        ▼
Step 5: Spring Security exchanges the auth code for an access token (server-to-server)
        │
        ▼
Step 6: CustomOAuth2UserService.loadUser() is called
        - Fetches user profile from Google's userinfo endpoint
        - Checks if user exists in DB by email
        - If NEW: creates a new User record (provider=GOOGLE, role=USER)
        - If EXISTING: updates name and profile picture
        - Returns a UserPrincipal (implements both UserDetails + OAuth2User)
        │
        ▼
Step 7: OAuth2AuthenticationSuccessHandler.onAuthenticationSuccess() is called
        - Generates a signed JWT containing userId, email, name
        - Validates the redirect URI against the authorized allowlist
        - Redirects browser to: http://localhost:8080/auth-success.html?token=<JWT>
        │
        ▼
Step 8: auth-success.html displays the JWT and provides a copy button
        User copies the token
        │
        ▼
Step 9: Client sends subsequent API requests with header:
        Authorization: Bearer <JWT>
        │
        ▼
Step 10: JwtAuthenticationFilter intercepts the request
        - Extracts Bearer token from Authorization header
        - Validates signature and expiration
        - Loads user from DB by userId in JWT subject
        - Sets Authentication in SecurityContext
        │
        ▼
Step 11: Controller/service accesses current user via @CurrentUser UserPrincipal
```

---

## API Workflow

### Complete Request/Response Examples

#### 1. Initiate Google Login
```
GET http://localhost:8080/oauth2/authorization/google
```
**Response:** HTTP 302 redirect to Google's OAuth2 consent screen.

---

#### 2. OAuth2 Callback (Handled Automatically by Spring Security)
```
GET http://localhost:8080/login/oauth2/code/google?code=4/0AfJohX...&state=abc123
```
**Response:** HTTP 302 redirect to `/auth-success.html?token=eyJhbGciOiJIUzI1NiJ9...`

---

#### 3. Get Login URL (REST endpoint for programmatic clients)
```http
GET /api/auth/login-url
```
**Response:**
```json
{
  "success": true,
  "message": "Google OAuth2 login URL",
  "data": {
    "loginUrl": "http://localhost:8080/oauth2/authorization/google",
    "provider": "Google",
    "description": "Open this URL in your browser to authenticate with Google"
  }
}
```

---

#### 4. Validate a JWT Token
```http
POST /api/auth/token/validate
Content-Type: application/json

{
  "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIiwiZW1haWwiOiJ1c2VyQGdtYWlsLmNvbSJ9.xxx"
}
```
**Response (valid):**
```json
{
  "success": true,
  "message": "Token is valid",
  "data": {
    "valid": true,
    "userId": 1,
    "email": "user@gmail.com",
    "expiresAt": "2024-01-01T00:00:00.000+00:00",
    "message": "Token is valid"
  }
}
```

---

#### 5. Get Current User Profile (Protected)
```http
GET /api/users/me
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```
**Response:**
```json
{
  "success": true,
  "data": {
    "id": 1,
    "name": "John Doe",
    "email": "john.doe@gmail.com",
    "imageUrl": "https://lh3.googleusercontent.com/a/...",
    "provider": "GOOGLE",
    "role": "USER",
    "emailVerified": true,
    "createdAt": "2024-01-01T10:00:00",
    "updatedAt": "2024-01-01T10:00:00"
  }
}
```

---

#### 6. Get User by ID (Protected)
```http
GET /api/users/{id}
Authorization: Bearer <JWT>
```

---

#### 7. List All Users
```http
GET /api/users
Authorization: Bearer <JWT>
```
**Response:**
```json
{
  "success": true,
  "message": "Found 1 users",
  "data": [
    {
      "id": 1,
      "name": "John Doe",
      "email": "john.doe@gmail.com",
      "imageUrl": "https://lh3.googleusercontent.com/a/...",
      "provider": "GOOGLE",
      "role": "USER",
      "emailVerified": true,
      "createdAt": "2026-03-24T23:00:00",
      "updatedAt": "2026-03-24T23:00:00"
    }
  ]
}

---

#### 8. Check Auth Status (Protected)
```http
GET /api/auth/status
Authorization: Bearer <JWT>
```
**Response:**
```json
{
  "success": true,
  "message": "Authenticated",
  "data": {
    "authenticated": true,
    "message": "Your JWT token is valid and active"
  }
}
```

---

## Quick Start Guide

### Prerequisites

- Java 17+
- Maven 3.6+
- A Google Cloud Console project with OAuth2 credentials

### 1. Clone and Configure

```bash
# Navigate to project
cd springboot-oauth2-google-login

# Copy and configure environment (recommended approach)
```

### 2. Set Google OAuth2 Credentials

**Option A — Environment Variables (recommended):**
```bash
# Windows (PowerShell)
$env:GOOGLE_CLIENT_ID="your-client-id.apps.googleusercontent.com"
$env:GOOGLE_CLIENT_SECRET="your-client-secret"

# Linux/Mac
export GOOGLE_CLIENT_ID="your-client-id.apps.googleusercontent.com"
export GOOGLE_CLIENT_SECRET="your-client-secret"
```

**Option B — Edit `application.yml` directly (dev only, never commit secrets):**
```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: your-actual-client-id
            client-secret: your-actual-client-secret
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

### 4. Access the Application

| URL | Description |
|-----|-------------|
| `http://localhost:8080` | Landing page |
| `http://localhost:8080/swagger-ui.html` | Swagger UI |
| `http://localhost:8080/oauth2/authorization/google` | Start Google login |
| `http://localhost:8080/h2-console` | H2 DB console (JDBC: `jdbc:h2:mem:oauth2db`, User: `sa`, Password: `password`) |

---

## Google OAuth2 Setup

### Step-by-Step in Google Cloud Console

Follow these steps carefully. You must complete them in order — Google requires the consent screen to be configured before credentials can be created.

---

#### Step 1 — Go to Google Cloud Console

Open: [https://console.cloud.google.com](https://console.cloud.google.com)

Sign in with your Google account.

---

#### Step 2 — Create a New Project

1. Click the **project dropdown** at the top-left (next to the "Google Cloud" logo)
2. Click **"NEW PROJECT"** in the top-right of the popup
3. Fill in:
   - **Project name:** `springboot-oauth2-demo` (or any name you like)
   - **Location:** leave as default
4. Click **CREATE**
5. Wait a few seconds — a notification appears saying "Create Project: springboot-oauth2-demo"
6. Click **SELECT PROJECT** in the notification (or select it from the dropdown)

---

#### Step 3 — Configure the OAuth Consent Screen (Required First)

> Google forces you to set up the consent screen **before** creating credentials.

1. In the left sidebar, click **"APIs & Services"**
2. Click **"OAuth consent screen"**
3. You will see two options — select **"External"**
   - **External** = any Google account can log in (what we want for demo)
   - Internal = only accounts in your Google Workspace organization
4. Click **CREATE**
5. Fill in the **App information** form:
   - **App name:** `Spring Boot OAuth2 Demo`
   - **User support email:** select your Gmail from the dropdown
   - **App logo:** skip (optional)
   - **App domain:** skip (optional for dev)
   - **Developer contact information:** type your Gmail address
6. Click **SAVE AND CONTINUE**

7. On the **Scopes** page:
   - Do not add anything
   - Click **SAVE AND CONTINUE**

8. On the **Test users** page:
   > ⚠️ This is important — only test users can log in while the app is in "Testing" mode
   - Click **"+ ADD USERS"**
   - Type your Gmail address (the one you will use to test login)
   - Click **ADD**
   - Click **SAVE AND CONTINUE**

9. On the **Summary** page:
   - Review the settings
   - Click **BACK TO DASHBOARD**

---

#### Step 4 — Create OAuth 2.0 Credentials

1. In the left sidebar, click **"Credentials"**
2. Click **"+ CREATE CREDENTIALS"** (blue button at the top)
3. Select **"OAuth client ID"**
4. For **Application type**, select **"Web application"**
5. For **Name**, enter: `Spring Boot Local Dev`
6. Scroll down to **"Authorized redirect URIs"**
7. Click **"+ ADD URI"**
8. Type **exactly** (copy-paste this):
   ```
   http://localhost:8080/login/oauth2/code/google
   ```
   > ⚠️ This URI must match **exactly** — no trailing slash, no capital letters. Spring Security handles this endpoint automatically.
9. Click **CREATE**

---

#### Step 5 — Copy Your Credentials

A popup appears immediately with your credentials:

```
┌──────────────────────────────────────────────────────┐
│  OAuth client created                                │
│                                                      │
│  Client ID                                           │
│  123456789-xxxxxxxxxxxx.apps.googleusercontent.com  │
│                                           [COPY] ←  │
│                                                      │
│  Client Secret                                       │
│  GOCSPX-xxxxxxxxxxxxxxxxxxxxxxxx                     │
│                                           [COPY] ←  │
└──────────────────────────────────────────────────────┘
```

Copy both values. You can also click **"DOWNLOAD JSON"** to save them as a file.

> If you accidentally close the popup, go to **Credentials** → click your credential name → the values are shown there.

---

#### Step 6 — Add Credentials to the Project

**Option A — Edit `application.yml` directly (simplest for local dev):**

Open `src/main/resources/application.yml` and replace the placeholders:

```yaml
spring:
  security:
    oauth2:
      client:
        registration:
          google:
            client-id: 123456789-xxxxxxxxxxxx.apps.googleusercontent.com
            client-secret: GOCSPX-xxxxxxxxxxxxxxxxxxxxxxxx
```

Replace the entire `${GOOGLE_CLIENT_ID:your-google-client-id-here}` expression with your actual value.

**Option B — Environment Variables (recommended, keeps secrets out of code):**

```powershell
# Windows PowerShell — run before mvn spring-boot:run
$env:GOOGLE_CLIENT_ID="123456789-xxxxxxxxxxxx.apps.googleusercontent.com"
$env:GOOGLE_CLIENT_SECRET="GOCSPX-xxxxxxxxxxxxxxxxxxxxxxxx"
mvn spring-boot:run
```

```bash
# Linux / Mac
export GOOGLE_CLIENT_ID="123456789-xxxxxxxxxxxx.apps.googleusercontent.com"
export GOOGLE_CLIENT_SECRET="GOCSPX-xxxxxxxxxxxxxxxxxxxxxxxx"
mvn spring-boot:run
```

> ⚠️ Never commit real credentials to Git. Option A is fine for local learning but make sure `.gitignore` covers your `application.yml` if it contains secrets.

---

#### Troubleshooting Common Google Login Errors

| Error | Cause | Fix |
|-------|-------|-----|
| `redirect_uri_mismatch` | URI in Google Console doesn't match | Make sure it is exactly `http://localhost:8080/login/oauth2/code/google` |
| `Access blocked: This app has not been verified` | Your Gmail is not a test user | Go to OAuth consent screen → Test users → add your Gmail |
| `Error 400: invalid_client` | Wrong Client ID or Secret | Double-check for extra spaces or missing characters |
| `Error 403: org_internal` | Chose "Internal" instead of "External" | Recreate with "External" user type |
| Blank page after login | Token not passed to success page | Check `app.oauth2.redirect-uri` in `application.yml` |

> **Important:** The redirect URI `http://localhost:8080/login/oauth2/code/google` must be added exactly as shown in the Google Console. Spring Security handles this callback endpoint automatically.

---

## API Endpoints Reference

All protected endpoints only require a valid Google login JWT — there are no role restrictions.

| Method | Endpoint | Google Login Required | Description |
|--------|----------|-----------------------|-------------|
| `GET` | `/` | No | Landing page |
| `GET` | `/oauth2/authorization/google` | No | Start Google OAuth2 login |
| `GET` | `/api/auth/login-url` | No | Get Google login URL (JSON response) |
| `POST` | `/api/auth/token/validate` | No | Validate a JWT token and see claims |
| `GET` | `/api/auth/status` | ✅ Yes | Check if your JWT is valid and active |
| `GET` | `/api/users/me` | ✅ Yes | Get your own Google profile |
| `GET` | `/api/users/{id}` | ✅ Yes | Get any user by their database ID |
| `GET` | `/api/users` | ✅ Yes | List all registered users |
| `GET` | `/api/users/stats` | ✅ Yes | Get total user count |
| `GET` | `/swagger-ui.html` | No | Swagger UI for testing APIs |
| `GET` | `/v3/api-docs` | No | OpenAPI JSON specification |
| `GET` | `/h2-console/**` | No | H2 in-memory database console |
| `GET` | `/auth-success.html` | No | Post-login JWT token display page |

---

## Swagger UI Guide

Swagger UI is pre-configured with JWT Bearer authentication support.

### Testing Protected Endpoints

```
Step 1 — Open Swagger UI
   → http://localhost:8080/swagger-ui.html

Step 2 — Login with Google (open in a NEW browser tab)
   → http://localhost:8080/oauth2/authorization/google
   → Sign in with your Google account
   → You are redirected to: /auth-success.html?token=<JWT>
   → Click "Copy Token to Clipboard"

Step 3 — Authorize in Swagger UI
   → Back in Swagger UI tab
   → Click the green "Authorize 🔓" button (top right)
   → In the "bearerAuth" field, paste your JWT token
     (just the token — no "Bearer" prefix needed here)
   → Click "Authorize" → "Close"

Step 4 — Test any endpoint
   → GET /api/users/me        → See your Google profile
   → GET /api/users           → See all registered users
   → GET /api/users/stats     → See total user count
   → GET /api/auth/status     → Confirm your token is active
```

---

## Testing

### Run All Tests
```bash
mvn test
```

### Run Specific Test Class
```bash
mvn test -Dtest=JwtTokenProviderTest
mvn test -Dtest=UserServiceTest
mvn test -Dtest=AuthControllerTest
```

### Test Coverage

| Test Class | Coverage Area | Test Count |
|-----------|---------------|------------|
| `JwtTokenProviderTest` | JWT generation, validation, extraction | 8 tests |
| `UserServiceTest` | CRUD operations, exception handling | 6 tests |
| `AuthControllerTest` | HTTP endpoints, status codes | 5 tests |
| `OAuth2LoginApplicationTests` | Spring context loads | 1 test |

---

## Advantages & Industry Best Practices Applied

### 1. Stateless JWT Authentication
The application uses **JSON Web Tokens (JWT)** instead of server-side sessions. Each JWT is self-contained and cryptographically signed, eliminating the need for session storage. This enables horizontal scaling — any server instance can validate any token without shared state.

### 2. Layered Security Architecture
- **OAuth2 layer:** Delegates authentication to Google — no passwords stored
- **JWT layer:** Issues short-lived tokens for API access
- **Method security:** Fine-grained RBAC with `@PreAuthorize("hasRole('ADMIN')")`
- **Filter chain:** `JwtAuthenticationFilter` runs before Spring's authentication filter

### 3. Open Redirect Prevention (CWE-601)
The `OAuth2AuthenticationSuccessHandler` validates the post-login redirect URI against a configured allowlist. Only URIs matching authorized hosts and ports are permitted, preventing attackers from hijacking the redirect to malicious sites.

### 4. Account Hijacking Prevention
`CustomOAuth2UserService` checks the provider of existing accounts. If a user tries to log in via Google but originally registered via a different provider, the request is rejected with a clear error message.

### 5. Separation of Concerns (Clean Architecture)
- **Controller:** HTTP handling only
- **Service:** Business logic, no framework dependencies
- **Repository:** Data access via Spring Data JPA interfaces
- **Security:** Isolated in its own package, not mixed with business logic

### 6. Generic API Response Wrapper
All endpoints return `ApiResponse<T>` — a consistent JSON envelope with `success`, `message`, and `data` fields. This simplifies client-side error handling and is a widely-adopted API design pattern.

### 7. Unified Principal (`UserPrincipal`)
A single `UserPrincipal` class implements both `UserDetails` (used by JWT filter) and `OAuth2User` (used by OAuth2 flow). The `@CurrentUser` annotation cleanly injects it into controllers without boilerplate.

### 8. Never Expose Sensitive Data
- The `UserDto` excludes internal fields like `providerId`
- JWT payload includes only what's necessary (userId, email, name)
- Passwords are never stored (OAuth2-only flow)
- `@JsonInclude(NON_NULL)` prevents null fields in API responses

### 9. Centralised Exception Handling
`GlobalExceptionHandler` uses `@RestControllerAdvice` to map all exception types to appropriate HTTP status codes with consistent JSON error bodies. Clients always receive structured error information.

### 10. Extensible Provider Pattern
The `OAuth2UserInfo` abstract class + `OAuth2UserInfoFactory` follows the **Strategy + Factory** pattern. Adding GitHub, Facebook, or Apple login requires only a new `OAuth2UserInfo` subclass and a factory entry — zero changes to the core flow.

### 11. Proper CORS Configuration
CORS is configured server-side with an explicit allowlist of origins, methods, and headers. `allowCredentials` is enabled with explicit origin patterns (not `*`) to comply with the CORS spec.

### 12. Transactional Read Separation
`UserService` is annotated with `@Transactional(readOnly = true)` at the class level. This gives Hibernate permission to optimise read-only queries and prevents accidental writes at the service level.

---

## Scaling to Production

### 1. Replace H2 with PostgreSQL / MySQL

```yaml
# application-prod.yml
spring:
  datasource:
    url: jdbc:postgresql://${DB_HOST}:5432/${DB_NAME}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
  jpa:
    database-platform: org.hibernate.dialect.PostgreSQLDialect
    hibernate:
      ddl-auto: validate  # Never use create-drop in production
```

Add the PostgreSQL driver:
```xml
<dependency>
    <groupId>org.postgresql</groupId>
    <artifactId>postgresql</artifactId>
    <scope>runtime</scope>
</dependency>
```

Use **Flyway** or **Liquibase** for schema migrations.

### 2. Use RS256 (Asymmetric JWT) Instead of HS256

HS256 requires all services to share the secret key. For microservices, switch to RS256:
- Generate an RSA key pair
- Sign tokens with the private key (auth service only)
- Verify tokens with the public key (any service)
- Expose the public key via JWKS endpoint (`/.well-known/jwks.json`)

### 3. Implement JWT Refresh Tokens

Add a separate `RefreshToken` entity with a longer TTL. Clients use refresh tokens to obtain new access tokens without re-authenticating with Google:

```
Access Token:  15 minutes (short-lived, stateless)
Refresh Token: 30 days (stored in DB, can be revoked)
```

### 4. Add Redis for Token Blocklist / Session Management

For token revocation (logout, account suspension), maintain a Redis-based blocklist:
```java
// On logout
redisTemplate.opsForValue().set("blocklist:" + jti, "revoked", expiration);
// On each request
if (redisTemplate.hasKey("blocklist:" + jti)) reject();
```

### 5. Secure All Secrets via Vault / Cloud Secret Manager

Never store secrets in `application.yml`. Use:
- **HashiCorp Vault** with `spring-cloud-vault-config`
- **AWS Secrets Manager** with `spring-cloud-aws`
- **Azure Key Vault**
- **Kubernetes Secrets** (encrypted at rest)

```bash
# Environment variable injection (minimum viable approach)
GOOGLE_CLIENT_ID=prod-client-id
GOOGLE_CLIENT_SECRET=prod-secret
JWT_SECRET=a-random-256-bit-secret-generated-by-openssl
```

Generate a strong JWT secret:
```bash
openssl rand -base64 32
```

### 6. Rate Limiting

Add rate limiting to prevent brute-force and DoS attacks:
```xml
<dependency>
    <groupId>com.bucket4j</groupId>
    <artifactId>bucket4j-core</artifactId>
</dependency>
```

Or use Spring Cloud Gateway / API Gateway rate limiting at the infrastructure level.

### 7. Enable HTTPS / TLS Everywhere

Google OAuth2 requires HTTPS for production redirect URIs. Configure SSL:
```yaml
server:
  ssl:
    key-store: classpath:keystore.p12
    key-store-password: ${SSL_KEYSTORE_PASSWORD}
    key-store-type: PKCS12
```

Use a reverse proxy (Nginx, Traefik, AWS ALB) for TLS termination in production.

### 8. Restrict CORS to Known Origins

```yaml
app:
  oauth2:
    authorized-redirect-uris:
      - https://app.yourdomain.com/auth/callback
```

```java
config.setAllowedOriginPatterns(List.of("https://*.yourdomain.com"));
```

### 9. Add Observability

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-actuator</artifactId>
</dependency>
<dependency>
    <groupId>io.micrometer</groupId>
    <artifactId>micrometer-registry-prometheus</artifactId>
</dependency>
```

Expose metrics to Prometheus and visualise with Grafana. Add distributed tracing with **Micrometer Tracing + Zipkin/Jaeger**.

### 10. Containerise with Docker

```dockerfile
FROM eclipse-temurin:17-jre-alpine
COPY target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

```yaml
# docker-compose.yml
services:
  app:
    build: .
    environment:
      GOOGLE_CLIENT_ID: ${GOOGLE_CLIENT_ID}
      GOOGLE_CLIENT_SECRET: ${GOOGLE_CLIENT_SECRET}
      JWT_SECRET: ${JWT_SECRET}
    ports:
      - "8080:8080"
  db:
    image: postgres:16-alpine
    environment:
      POSTGRES_DB: oauth2db
      POSTGRES_USER: ${DB_USER}
      POSTGRES_PASSWORD: ${DB_PASSWORD}
```

### 11. Database Connection Pooling

Use **HikariCP** (Spring Boot's default) with tuned settings:
```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

### 12. Kubernetes Deployment

For cloud-native deployments:
- Use **Kubernetes Secrets** for credentials
- Configure **Horizontal Pod Autoscaler** (stateless JWT enables this)
- Use **Readiness/Liveness probes** via Actuator endpoints
- Apply **Network Policies** to restrict inter-service traffic
- Use **Ingress** with TLS termination and rate limiting

---

## License

MIT License — free to use for learning and production.
