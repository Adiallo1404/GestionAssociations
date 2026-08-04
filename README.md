# 🏢 Association Management Platform — Backend

A modern and secure REST API for managing associations, members, contributions, projects, governance, documents, notifications, and communications.

Built with **Spring Boot** and **PostgreSQL**, the platform provides role-based access control, centralized authentication via **Keycloak** (OpenID Connect / OAuth2), API documentation, and a scalable architecture designed for enterprise identity management.

---

## 🌐 Live Demo

| Service | URL |
|---|---|
| Frontend Application | https://gestion-associations-front.vercel.app |
| Backend API | https://gestionassociations.onrender.com |
| Identity Provider (Keycloak) | https://gestassoc-keycloak-v2.onrender.com |

---

## 🚀 Overview

This platform helps associations and non-profit organizations centralize and manage their daily operations through a secure and scalable web application.

### Core Domains

- 👥 Member Management
- 💰 Contributions & Payments
- 🏛️ Bureau & Governance
- 📅 Events & Activities
- 📁 Document Management
- 📨 Email Communication
- 🔔 Notifications
- 📊 Dashboard & Reporting
- 🔐 Role-Based Access Control (Keycloak)

---

## 🛠️ Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5 |
| Database | PostgreSQL |
| Security | Spring Security + OAuth2 Resource Server (Keycloak) |
| Identity Provider | Keycloak (OpenID Connect / OAuth2) |
| Documentation | Swagger / OpenAPI 3 |
| Query Layer | QueryDSL |
| Mapping | MapStruct |
| Boilerplate Reduction | Lombok |
| Build Tool | Maven |
| Containerization | Docker |

---

## 🏗️ Architecture

The application follows a layered architecture:

Controller Layer
↓
Service Layer
↓
Repository Layer
↓
PostgreSQL Database

### Cross-Cutting Concerns

- Authentication & Authorization (delegated to Keycloak)
- Validation
- Exception Handling
- API Documentation
- DTO Mapping
- QueryDSL Dynamic Queries

---

## 🔐 Security

Authentication and authorization are fully delegated to **Keycloak**, following the OAuth2 / OpenID Connect standard, rather than a custom in-house implementation.

### Identity Architecture

Frontend  <----->  Keycloak (OIDC Identity Provider)  <----->  Backend
 (React)              (gestassoc realm)                    (Spring Boot)

- The frontend authenticates against Keycloak and obtains a signed JWT
- The backend acts as an **OAuth2 Resource Server**, independently validating every incoming token against Keycloak's public keys (`issuer-uri`)
- The backend also integrates the **Keycloak Admin API** (via `keycloak-admin-client`) to provision and manage user accounts programmatically, keeping the application's own user table synchronized with Keycloak

### Supported Roles

- `USER`
- `ADMIN`
- `SUPER_ADMIN`

Roles are defined and assigned at the Keycloak realm level (`gestassoc`), and enforced on the backend through Spring Security's method- and route-level authorization based on the `realm_access.roles` claim.

### Features

- OAuth2 Resource Server (JWT validation)
- Centralized identity management via Keycloak
- Role-Based Access Control (RBAC)
- Keycloak Admin API integration for user provisioning
- Stateless, session-less authentication
- Protected REST endpoints
- Client separation by concern: a confidential client (`gestassoc-api`) for backend/service operations, and a public client (`gestassoc-front`) for the browser-based frontend

---

## 📦 Features

### 👥 Member Management
- Create and manage members
- Update member profiles
- Track member history
- Manage active and inactive members
- Association assignment

### 💰 Contributions & Payments
- Contribution creation and tracking
- Payment management
- Due date monitoring
- Contribution status management
- Payment history

### 🏛️ Association Administration
- Association management
- User assignment
- Role assignment
- Administrative dashboard

### 📁 Document Management
- Document storage
- Document access management
- Secure sharing links

### 📨 Communication
- Email sending
- Email code verification
- Notification management
- Activity tracking

### 📊 Dashboard
- Global statistics
- Member evolution charts
- Contribution analytics
- Recent activity overview

### 🔐 Access Control
- User Management
- Role Management (Keycloak realm roles)
- Bureau Management
- RBAC Authorization

---

## 🚀 Getting Started

### Prerequisites

- Java 17+
- PostgreSQL
- Maven 3.9+
- A running Keycloak instance with the `gestassoc` realm configured

### Clone the Repository

```bash
git clone https://github.com/Adiallo1404/GestionAssociations.git
cd GestionAssociations
```

### Environment Variables

Configure the following variables (or rely on the local defaults in `application.properties`):

```properties
DB_PASSWORD=your_database_password
KEYCLOAK_ISSUER_URI=http://localhost:8080/realms/gestassoc
KEYCLOAK_AUTH_SERVER_URL=http://localhost:8080
KEYCLOAK_CLIENT_SECRET=your_client_secret
```

### Build the Project

```bash
mvn clean install
```

### Run the Application

```bash
mvn spring-boot:run
```

Application URL: `http://localhost:8082`

---

## 📚 API Documentation

| Environment | Swagger UI |
|---|---|
| Production | https://gestionassociations.onrender.com/swagger-ui/index.html |
| Local Development | http://localhost:8082/swagger-ui/index.html |

---

## 🐳 Docker

Build and start the application:

```bash
docker-compose up --build
```

Run in detached mode:

```bash
docker-compose up -d
```

---

## 🧪 Development Practices

- Layered Architecture
- DTO Pattern
- Service-Oriented Design
- Validation & Exception Handling
- OpenAPI Documentation
- QueryDSL Dynamic Filtering
- Secure Authentication & Authorization via Keycloak

---

## 🗺️ Roadmap

### Completed
- [x] Keycloak Integration
- [x] OAuth2 / OpenID Connect
- [x] Centralized Identity Management
- [x] RBAC Authorization
- [x] Association Management
- [x] Member Management
- [x] Contributions Management
- [x] Payment Tracking
- [x] Bureau Management
- [x] Project Management
- [x] Email Notifications
- [x] Swagger Documentation
- [x] Docker Support
- [x] Production Deployment (Render)

### Future Enhancements
- [ ] Single Sign-On (SSO) across additional applications
- [ ] Automated Testing
- [ ] Monitoring & Observability
- [ ] Audit Logs
- [ ] Multi-Tenant Architecture

---

## 👨‍💻 Author

**Alassane Diallo**

Java / Spring Boot Backend Developer
Focused on secure, scalable and maintainable enterprise applications.

📧 [alassanediallozig@gmail.com](mailto:alassanediallozig@gmail.com)
