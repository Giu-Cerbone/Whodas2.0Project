# Keycloak SSO Setup for WHODAS 2.0 Platform

This guide will help you configure Keycloak SSO for the whodas-be gateway project.

## Prerequisites

- Keycloak running at http://localhost:8080
- Admin credentials: admin/admin
- Spring Boot application with OAuth2 Resource Server support

## Keycloak Client Configuration

### Manual Setup via Admin Console

1. **Login to Keycloak Admin Console**
   - URL: http://localhost:8080/admin
   - Username: admin
   - Password: admin

2. **Create Realm**
   - Click "Create realm"
   - Realm name: `whodas-realm`
   - Display name: `WHODAS 2.0`
   - Click "Create"

3. **Create Client**
   - Go to "Clients" → "Create client"
   - Client ID: `whodas-be`
   - Client authentication: ON
   - Standard flow: ON
   - Access type: `confidential`
   - Valid redirect URIs: `http://localhost:4200/*`
   - Web origins: `http://localhost:4200`
   - Click "Save"

4. **Get Client Secret**
   - Go to the client's "Credentials" tab
   - Copy the "Secret" value
   - Update the configuration below with this secret

5. **Create Roles**
   - Go to "Roles" → "Create role"
   - Role name: `user`
   - Description: "Regular user role"
   - Click "Create"
   - Repeat for `admin` role

6. **Create Test User**
   - Go to "Users" → "Create user"
   - Username: `testuser`
   - Email: `testuser@whodas.com`
   - Enabled: ON
   - Click "Create"
   - Go to "Credentials" tab
   - Set password: `test123`
   - Turn OFF "Temporary"
   - Click "Save"
   - Assign "user" role to the user

### Automated Setup

Run the setup script:
```bash
# Windows
setup-keycloak.bat

# Linux/Mac
chmod +x setup-keycloak.sh
./setup-keycloak.sh
```

Before running, update the `keycloak-realm.json` file with your actual client secret.

## Spring Boot Configuration

The gateway has been configured with the following:

### 1. Dependencies Added
- `spring-boot-starter-oauth2-resource-server`
- `spring-boot-starter-oauth2-client`
- `spring-security-oauth2-jose`

### 2. Security Configuration
Created `SecurityConfig.java` to:
- Protect all endpoints except health checks
- Validate JWT tokens from Keycloak
- Extract roles from Keycloak realm and resource access

### 3. Application Configuration
Updated `application.yml` with:
- JWT issuer URI: `http://localhost:8080/realms/whodas-realm`
- JWK set URI for token validation
- Load balancer discovery for microservices

## Testing the Setup

### Get an Access Token

```bash
# Using curl
curl -X POST http://localhost:8080/realms/whodas-realm/protocol/openid-connect/token \
  -H "Content-Type: application/x-www-form-urlencoded" \
  -d "username=testuser&password=test123&client_id=whodas-be&grant_type=password"
```

### Use the Token

```bash
# Test protected endpoint
curl -X GET http://localhost:8080/api/v1/patients \
  -H "Authorization: Bearer <access_token>"
```

## Configuration Details

### Keycloak Client Settings
- **Client ID**: `whodas-be`
- **Client Secret**: [Your secret from Keycloak]
- **Auth Type**: `client-secret`
- **Flow**: Standard flow
- **Access Type**: confidential

### JWT Token Validation
The gateway validates JWT tokens by:
1. Checking the issuer matches `http://localhost:8080/realms/whodas-realm`
2. Verifying the token signature using Keycloak's public keys
3. Extracting roles from `realm_access.roles` and `resource_access.*.roles`

### Microservice Communication
All microservices are now accessible through the gateway using load balancer discovery:
- Patient Service: `http://localhost:8080/api/v1/patients`
- Questionnaire Service: `http://localhost:8080/api/v1/questionnaire`
- Assessment Service: `http://localhost:8080/api/v1/assessments`
- Certificate Service: `http://localhost:8080/api/v1/certificates`

## Troubleshooting

### Common Issues

1. **"Invalid token" error**
   - Verify the token hasn't expired
   - Check that the issuer URI matches your Keycloak realm
   - Ensure the client secret is correct

2. **"Access denied" error**
   - Check if the user has the required roles
   - Verify the security configuration allows access to the endpoint

3. **"Connection refused" to microservices**
   - Ensure all microservices are running
   - Check that they're registered with the discovery client

### Debugging

Enable debug logging in `application.yml`:
```yaml
logging:
  level:
    it.whodas.gateway: DEBUG
    org.springframework.security: DEBUG
    org.springframework.cloud.gateway: DEBUG
```

## Next Steps

1. Update the `keycloak-realm.json` with your actual client secret
2. Run the setup script to create the realm and client
3. Configure your frontend (Angular app) with the client ID `whodas-be`
4. Test the authentication flow end-to-end