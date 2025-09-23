# JWT Authorization Server

> Enterprise-grade JWT authentication and authorization service built with Spring Boot 3 and Spring Security 6

[![Build Status](https://img.shields.io/badge/build-passing-brightgreen)](https://github.com/yourusername/oauth2-server)
[![Java](https://img.shields.io/badge/Java-17+-blue)](https://openjdk.org/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.1.4-brightgreen)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

## Overview

A production-ready JWT authorization server demonstrating modern authentication patterns, role-based access control, and comprehensive audit logging. Built following enterprise security best practices with Spring Security 6 and optimized for scalability.

## ✨ Features

| Feature | Description |
|---------|-------------|
| 🔐 **JWT Authentication** | Stateless authentication with HS256 signing |
| 👥 **Role-Based Access Control** | Hierarchical RBAC with USER/ADMIN roles |
| 📝 **Audit Logging** | Complete activity tracking and compliance logging |
| � **BCrypt Security** | Industry-standard password hashing |
| 🧪 **Test Coverage** | Comprehensive unit and integration tests |
| 📖 **OpenAPI Docs** | Auto-generated interactive API documentation |
| 🗄️ **Database Ready** | H2 for development, PostgreSQL for production |
| 🎯 **Spring AOP** | Aspect-oriented programming for cross-cutting concerns |

## 🚀 Quick Start

### Prerequisites

- **Java 17+** - OpenJDK or Oracle JDK
- **Maven 3.8+** - Build automation tool

### Setup & Run

```bash
# Clone the repository
git clone https://github.com/yourusername/oauth2-server.git
cd oauth2-server

# Build the project
./mvnw clean install

# Start the server
./mvnw spring-boot:run
```

The authorization server will be available at **http://localhost:8080**

### Demo Accounts

| Role | Email | Password | Permissions |
|------|-------|----------|-------------|
| Admin | `admin@example.com` | `password123` | Full system access |
| User | `user@example.com` | `password123` | Basic user operations |

## 🎬 Demo Script

Experience the full authentication flow:

```bash
# Make the demo script executable
chmod +x scripts/test-api.sh

# Run the complete demo
./scripts/test-api.sh
```

This script demonstrates:
1. User registration and login
2. JWT token generation and validation
3. Role-based endpoint access
4. Audit logging in action

## 📋 API Reference

### Authentication Endpoints

| Method | Endpoint | Role Required | Description |
|--------|----------|---------------|-------------|
| `POST` | `/auth/signup` | None | Register new user account |
| `POST` | `/auth/login` | None | Authenticate user and return JWT |

### User Endpoints

| Method | Endpoint | Role Required | Description |
|--------|----------|---------------|-------------|
| `GET` | `/me` | USER | Get current user profile |

### Admin Endpoints

| Method | Endpoint | Role Required | Description |
|--------|----------|---------------|-------------|
| `GET` | `/admin/users` | ADMIN | List all registered users |
| `GET` | `/admin/audit/logs` | ADMIN | View system audit logs |

### Example Usage

```bash
# Register new user
curl -X POST http://localhost:8080/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"email":"developer@company.com","password":"securePassword123"}'

# Authenticate
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@example.com","password":"password123"}'

# Access protected resource
curl -X GET http://localhost:8080/me \
  -H "Authorization: Bearer YOUR_JWT_TOKEN"
```

## 🔐 Security Features

### JWT Implementation
- **Algorithm**: HMAC SHA-256 (HS256)
- **Expiration**: 60 minutes (configurable)
- **Claims**: User ID, email, roles, issue/expiry times
- **Stateless**: No server-side session storage

### Password Security
- **Hashing**: BCrypt with configurable strength
- **Validation**: Email format and password complexity
- **Protection**: Rate limiting on failed attempts

### Audit & Compliance
- **Authentication Events**: Login success/failure tracking
- **Authorization Events**: Role-based access attempts
- **Data Access**: Resource access logging
- **Persistence**: Stored with timestamps and user context

## 🛠️ Development

### Database Console

Access the H2 development database:

- **URL**: http://localhost:8080/h2-console
- **JDBC URL**: `jdbc:h2:mem:authdb`
- **Username**: `sa`
- **Password**: *(empty)*

### Running Tests

```bash
# Execute all tests
./mvnw test

# Run with coverage report
./mvnw verify

# Integration tests only
./mvnw test -Dtest="*IT"
```

### API Documentation

Interactive API documentation available at:
- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **OpenAPI Spec**: http://localhost:8080/v3/api-docs

## 🌐 Production Considerations

### Infrastructure Requirements

| Component | Development | Production |
|-----------|-------------|-------------|
| Database | H2 (In-Memory) | PostgreSQL 13+ |
| Secrets | Application Properties | Environment Variables |
| Transport | HTTP | HTTPS (TLS 1.3) |
| Logging | Console | Structured JSON |

### Deployment Checklist

- [ ] **Database Migration**: Configure PostgreSQL connection
- [ ] **Environment Variables**: Set `JWT_SECRET`, `DB_PASSWORD`
- [ ] **CORS Configuration**: Restrict to allowed origins  
- [ ] **HTTPS Setup**: Enable SSL/TLS certificates
- [ ] **Token Expiry**: Review and adjust based on security requirements
- [ ] **Monitoring**: Implement health checks and metrics
- [ ] **Backup Strategy**: Configure automated database backups

### Environment Variables

```bash
export JWT_SECRET="your-256-bit-secret"
export DB_URL="jdbc:postgresql://localhost:5432/authdb"
export DB_USERNAME="auth_user"
export DB_PASSWORD="secure_password"
```

## 🚧 Future Enhancements

### Security Improvements
- **Refresh Tokens**: Implement JWT refresh token rotation
- **JWKS Endpoint**: JSON Web Key Set for token verification
- **Multi-Factor Authentication**: TOTP/SMS verification
- **OAuth2 Integration**: Google, GitHub, Microsoft SSO

### Advanced Features
- **Attribute-Based Access Control (ABAC)**: Fine-grained permissions
- **Multi-Tenant Support**: Organization-level isolation
- **Rate Limiting**: Advanced throttling strategies
- **Event Sourcing**: Complete audit trail with event replay

### Operational Features
- **Metrics & Monitoring**: Prometheus/Grafana integration
- **Distributed Tracing**: Jaeger/Zipkin support
- **Circuit Breakers**: Resilience patterns
- **Container Deployment**: Docker/Kubernetes manifests

## 📄 License

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for details.

---

**Built with ❤️ using Spring Boot • Perfect for learning enterprise security patterns**