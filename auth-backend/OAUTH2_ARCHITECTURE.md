# OAuth2 Architecture Diagram

## Overall Flow Diagram

```
User Browser
    |
    | Click "Login with Google"
    |
    v
Frontend
    |
    | Redirect to:
    | /oauth2/authorization/google
    |
    v
Spring Security OAuth2Client
    |
    | Redirect to Google Login
    |
    v
Google
    |
    | User enters credentials
    |
    v
Google
    |
    | Redirect back with authCode
    | to: /login/oauth2/code/google
    |
    v
Spring DispatcherServlet
    |
    | OAuth2LoginAuthenticationFilter intercepts
    | (Built-in Spring Security filter)
    |
    v
OAuth2LoginAuthenticationProvider
    |
    | Exchange authCode for OAuth2 tokens
    | Get OAuth2User from provider
    |
    v
SecurityFilterChain
    |
    | Calls OAuth2AuthenticationSuccessHandler
    |
    v
OAuth2AuthenticationSuccessHandler.onAuthenticationSuccess()
    |
    +---> Extract OAuth2User
    |
    +---> Get registrationId ("google")
    |
    +---> Factory.getHandler("google")
    |     |
    |     v
    |     GoogleOAuth2ProviderHandler
    |     |
    |     +---> validateRequiredAttributes()
    |     |
    |     +---> extractUserInfo()
    |           Returns OAuth2UserInfo
    |
    +---> OAuth2UserService.createOrGetOAuth2User()
    |     |
    |     v
    |     Check UserRepository.findByEmail()
    |     |
    |     If exists: return existing user
    |     If not: create user with Provider.GOOGLE
    |
    +---> JwtService.generateAccessToken(user)
    |
    +---> JwtService.generateOpaqueRefreshToken()
    |
    +---> TokenRepository.save(refreshToken)
    |
    +---> CookieService.attachRefreshTokenCookie()
    |
    +---> Return TokenResponseDTO as JSON
         {
           "accessToken": "...",
           "refreshToken": "...",
           "user": { ... }
         }
    |
    v
HttpServletResponse
    |
    | Status: 200 OK
    | Content-Type: application/json
    | Set-Cookie: refreshToken=...; HttpOnly; Secure
    |
    v
Browser
    |
    | Frontend receives tokens & user data
    | Stores accessToken in state
    | Cookie auto-sent with future requests
    |
    v
Authenticated User ✓
```

---

## Provider Handler Strategy Pattern

```
┌─────────────────────────────────────────────────────────────┐
│                    OAuth2UserInfo                            │
│  (Standardized DTO - all providers output this)             │
│                                                              │
│  - email (required)                                          │
│  - firstName                                                 │
│  - lastName                                                  │
│  - picture                                                   │
│  - gender                                                    │
│  - provider (GOOGLE, GITHUB, etc.)                          │
└─────────────────────────────────────────────────────────────┘
                          ▲
                          │ Returns
                          │
        ┌─────────────────┼─────────────────┐
        │                 │                 │
        v                 v                 v
   ┌──────────────┐  ┌──────────────┐  ┌──────────────┐
   │   Google     │  │   GitHub     │  │  Facebook    │
   │   Handler    │  │   Handler    │  │   Handler    │
   │              │  │              │  │              │
   │ Parses:      │  │ Parses:      │  │ Parses:      │
   │ - email      │  │ - email      │  │ - email      │
   │ - given_name │  │ - login      │  │ - first_name │
   │ - family_name│  │ - avatar_url │  │ - last_name  │
   │ - picture    │  │ - name       │  │ - picture    │
   └──────────────┘  └──────────────┘  └──────────────┘
        │                 │                 │
        └─────────────────┼─────────────────┘
                          │ Implements
                          │
         ┌────────────────┴────────────────┐
         │                                 │
         v                                 v
    ┌─────────────────────┐      ┌──────────────────────┐
    │OAuth2ProviderHandler│      │Factory discovers all │
    │    (Interface)      │      │  handler implementations
    │                     │      │  and registers them   │
    │extractUserInfo()    │      │  by provider ID       │
    │validateRequired()   │      │                      │
    │getProviderId()      │      │  handlers = {         │
    │                     │      │    "google" -> ...,   │
    │                     │      │    "github" -> ...,   │
    │                     │      │    "facebook" -> ...  │
    │                     │      │  }                    │
    └─────────────────────┘      └──────────────────────┘
```

---

## Class Interaction Diagram

```
┌──────────────────────────────────────────────────────────────────┐
│              Spring Security OAuth2 Flow                          │
└──────────────────────────────────────────────────────────────────┘
                            │
                            v
            OAuth2AuthenticationSuccessHandler
                    (Main Orchestrator)
                    │
        ┌───────────┼───────────┬──────────────┬─────────────┐
        │           │           │              │             │
        v           v           v              v             v
    Factory    UserService   JwtService   CookieService  Mapper
        │           │           │              │             │
        │           │           │              │             │
        │ getHandler()           │              │             │
        │           │           │              │             │
        │           │    generateAccessToken() │             │
        │           │           │              │             │
        │           │    generateRefreshToken()│             │
        │           │           │              │             │
        │           │           │    attachCookie()          │
        │           │           │              │             │
        │    createOrGetUser()   │              │  toDTO()    │
        │           │           │              │             │
        v           v           v              v             v
    Handler    UserRepository TokenRepository Response  UserDTO
        │           │           │              │             │
        │    Finds/Creates User │              │             │
        │                       │    Saves Refresh Token     │
        │                       │                            │
        │                       v                            v
        │              ┌─────────────────────────────────────┐
        v              │  HTTP Response 200 OK               │
    Parses             │  {                                  │
    Provider           │    "accessToken": "...",            │
    Response           │    "refreshToken": "...",           │
    (Attributes)       │    "user": { ... }                  │
                       │  }                                  │
                       │  Set-Cookie: refreshToken=...      │
                       └─────────────────────────────────────┘
```

---

## Database Schema

```
┌──────────────────┐                    ┌──────────────────┐
│      Users       │                    │  RefreshTokens   │
├──────────────────┤                    ├──────────────────┤
│ id (PK)          │──┐            ┌───│ id (PK)          │
│ email (UNIQUE)   │  │            │   │ user_id (FK)     │
│ password         │  │            │   │ jti              │
│ first_name       │  │            │   │ hashed_token     │
│ last_name        │  │            │   │ created_at       │
│ gender           │  │            │   │ expires_at       │
│ provider         │◄─┼────────────┼──►│ is_revoked       │
│ created_at       │  │            │   │ revoked_at       │
│ updated_at       │  │            │   │ replaced_by_token│
│ is_deleted       │  │            │   │ created_at       │
└──────────────────┘  │            │   │ updated_at       │
                      │            │   └──────────────────┘
                      │            │
                      └────────────┘

Provider Enum Values:
- LOCAL (traditional email/password)
- GOOGLE (OAuth2 login)
- GITHUB (OAuth2 login)
- FACEBOOK (OAuth2 login)
```

---

## Configuration Hierarchy

```
application.properties
│
├─ Database Config
│  ├─ spring.datasource.url=${DB_URL}
│  └─ spring.datasource.username=${DB_USERNAME}
│
├─ JWT Config
│  ├─ security.jwt.secret=${JWT_SECRET}
│  ├─ security.jwt.access-ttl-seconds=3600
│  └─ security.jwt.refresh-ttl-seconds=86400
│
├─ Google OAuth2 Config
│  ├─ spring.security.oauth2.client.registration.google.client-id=${GOOGLE_CLIENT_ID}
│  ├─ spring.security.oauth2.client.registration.google.client-secret=${GOOGLE_CLIENT_SECRET}
│  ├─ spring.security.oauth2.client.registration.google.scope=openid,profile,email
│  └─ spring.security.oauth2.client.registration.google.redirect-uri=${GOOGLE_REDIRECT_URI}
│
├─ GitHub OAuth2 Config (future)
│  ├─ spring.security.oauth2.client.registration.github.client-id=${GITHUB_CLIENT_ID}
│  ├─ spring.security.oauth2.client.registration.github.client-secret=${GITHUB_CLIENT_SECRET}
│  └─ spring.security.oauth2.client.registration.github.scope=user:email
│
└─ Environment Variables (.env file)
   ├─ GOOGLE_CLIENT_ID
   ├─ GOOGLE_CLIENT_SECRET
   ├─ GOOGLE_REDIRECT_URI=http://localhost:8181/login/oauth2/code/google
   ├─ GITHUB_CLIENT_ID (future)
   ├─ GITHUB_CLIENT_SECRET (future)
   └─ etc.
```

---

## Request/Response Flow

### Request: OAuth2 Login

```
GET /oauth2/authorization/google
Host: localhost:8181

Response 302 Redirect:
Location: https://accounts.google.com/o/oauth2/v2/auth?
  client_id=...&
  redirect_uri=http://localhost:8181/login/oauth2/code/google&
  response_type=code&
  scope=openid+profile+email
```

### Callback: Authorization Code

```
GET /login/oauth2/code/google?code=4/0AY...&state=...
Host: localhost:8181

[Spring exchanges code for tokens internally]

Response 200 OK:
Content-Type: application/json
Set-Cookie: refreshToken=eyJ0eXAi...; HttpOnly; Secure; SameSite=Lax

{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiI1NTBlODQwMC1lMjliLTQxZDQtYTcxNi00NDY2NTU0NDAwMDAiLCJlbWFpbCI6InVzZXJAZ21haWwuY29tIiwicm9sZXMiOltdLCJ0eXAiOiJhY2Nlc3MifQ...",
  "refreshToken": "2h4K9pL7mN2vX8qR5tY3wZ1bC6dF9gH",
  "user": {
    "id": "550e8400-e29b-41d4-a716-446655440000",
    "email": "user@gmail.com",
    "firstName": "John",
    "lastName": "Doe",
    "gender": "Other",
    "roles": []
  }
}
```

---

## Token Usage After OAuth2 Login

### Subsequent API Request

```
GET /api/protected-endpoint
Host: localhost:8181
Authorization: Bearer eyJhbGciOiJIUzUxMiJ9...
Cookie: refreshToken=2h4K9pL7mN2vX8qR5tY3wZ1bC6dF9gH

Response 200 OK:
{ ... protected resource ... }
```

### When Access Token Expires

```
POST /auth/refresh
Host: localhost:8181
Cookie: refreshToken=2h4K9pL7mN2vX8qR5tY3wZ1bC6dF9gH

[JwtAuthenticationFilter validates refresh token]

Response 200 OK:
Set-Cookie: refreshToken=9mK2pL7wN3vX9qR6tY4zZ2bC7dG1hI; HttpOnly; Secure

{
  "accessToken": "eyJhbGciOiJIUzUxMiJ9...[NEW TOKEN]...",
  "refreshToken": "9mK2pL7wN3vX9qR6tY4zZ2bC7dG1hI",
  "user": { ... }
}
```

---

## Extensibility: Adding GitHub

### Step 1: Create GitHubOAuth2ProviderHandler

```
src/main/java/org/auth/auth_backend/oauth/
└── GitHubOAuth2ProviderHandler.java

@Component
public class GitHubOAuth2ProviderHandler implements OAuth2ProviderHandler {
    // Handles GitHub-specific attribute parsing
    // Returns OAuth2UserInfo
}
```

### Step 2: Update application.properties

```
spring.security.oauth2.client.registration.github.client-id=${GITHUB_CLIENT_ID}
spring.security.oauth2.client.registration.github.client-secret=${GITHUB_CLIENT_SECRET}
spring.security.oauth2.client.registration.github.scope=user:email
```

### Step 3: No other changes needed!

- Factory auto-discovers GitHubOAuth2ProviderHandler
- Factory registers it as handlers["github"]
- When user logs in with GitHub, same flow works
- OAuth2AuthenticationSuccessHandler unchanged
- SecurityConfig unchanged
- Database schema unchanged (provider column already supports GITHUB)

---

## Session & Token Lifecycle

```
Timeline (User Login to Logout)
├────────────────────────────────────────────────────┐
│ T=0: User clicks "Login with Google"               │
│ └─> Redirected to /oauth2/authorization/google     │
│                                                     │
│ T=1: User logs in to Google                        │
│ └─> Google redirects with authCode                 │
│                                                     │
│ T=2: /login/oauth2/code/google (callback)          │
│ ├─> Spring exchanges authCode for OAuth2 tokens    │
│ ├─> Success handler creates/finds user             │
│ ├─> Issues access token (TTL: 1 hour)              │
│ ├─> Issues refresh token (TTL: 24 hours)           │
│ └─> Returns TokenResponseDTO                       │
│                                                     │
│ T=3-3600: Access token is valid                    │
│ └─> Frontend uses it for API requests              │
│                                                     │
│ T=3601: Access token expires                       │
│ ├─> API returns 401 Unauthorized                   │
│ ├─> Frontend calls POST /auth/refresh              │
│ ├─> Cookie sent with refresh token                 │
│ ├─> JwtService validates refresh token             │
│ ├─> New access token issued (rotated)              │
│ └─> New refresh token issued (rotated)             │
│                                                     │
│ T=3-86400: Refresh token is valid                  │
│ └─> Can get new access tokens                      │
│                                                     │
│ T=86401: Refresh token expires                     │
│ └─> User must login again                          │
│                                                     │
│ Logout (anytime):                                  │
│ ├─> Frontend calls POST /auth/logout               │
│ ├─> Backend marks refresh token as revoked         │
│ ├─> Cookie cleared                                 │
│ └─> All access tokens become invalid               │
└────────────────────────────────────────────────────┘
```

---

## Security Layers

```
┌─────────────────────────────────────────────────────────────┐
│  1. OAuth2 Provider (Google, GitHub, etc.)                 │
│     ├─ User verification via OAuth2                        │
│     └─ Secure token exchange (authCode → OAuth2 tokens)    │
├─────────────────────────────────────────────────────────────┤
│  2. Spring Security Framework                              │
│     ├─ OAuth2LoginAuthenticationFilter                     │
│     ├─ CSRF protection (disabled for API)                  │
│     └─ SessionCreationPolicy.STATELESS (JWT-based)         │
├─────────────────────────────────────────────────────────────┤
│  3. JWT Access Token                                       │
│     ├─ Signed with HS512 algorithm                         │
│     ├─ Includes user ID, email, roles as claims            │
│     ├─ 1-hour expiration                                   │
│     └─ Verified on every request (JwtAuthenticationFilter) │
├─────────────────────────────────────────────────────────────┤
│  4. Opaque Refresh Token                                   │
│     ├─ 256-bit random token (Base64-encoded)               │
│     ├─ Hashed with SHA-256 before storage                  │
│     ├─ HttpOnly cookie (JavaScript can't access)           │
│     ├─ Secure flag (HTTPS only in production)              │
│     ├─ SameSite=Lax (CSRF protection)                      │
│     ├─ 24-hour expiration                                  │
│     └─ Token rotation on each refresh                      │
├─────────────────────────────────────────────────────────────┤
│  5. Database Layer                                         │
│     ├─ Refresh token hashes stored (not raw tokens)        │
│     ├─ Revocation tracking                                 │
│     ├─ Token family chain (detects reuse attacks)          │
│     └─ User provider field (tracks login method)           │
└─────────────────────────────────────────────────────────────┘
```

---

## Error Handling Paths

```
OAuth2 Login
│
├─ Invalid OAuth2 Provider
│  └─> OAuth2AuthenticationFailureHandler.onAuthenticationFailure()
│      └─> 401 Unauthorized { "error": "OAuth2 authentication failed" }
│
├─ Missing OAuth2 Credentials
│  └─> OAuth2ProviderHandler.validateRequiredAttributes() returns false
│      └─> OAuth2AuthenticationSuccessHandler catches
│      └─> 400 Bad Request { "error": "Missing required OAuth2 attributes" }
│
├─ OAuth2 Provider Returns Error (user denies, invalid scope, etc.)
│  └─> OAuth2AuthenticationFailureHandler.onAuthenticationFailure()
│      └─> 401 Unauthorized { "error": exception.getMessage() }
│
└─ Database Error (can't save user/token)
   └─> Exception caught in OAuth2AuthenticationSuccessHandler
       └─> 500 Internal Server Error { "error": "An error occurred..." }
```

---

This architecture provides:
- ✅ **Extensibility** - Add new providers without changing core code
- ✅ **Security** - Multiple layers of protection
- ✅ **Consistency** - Same response format as local login
- ✅ **Maintainability** - Clear separation of concerns
- ✅ **Testability** - Each component has single responsibility

