# 🏢 Association Management Platform — Backend

A modern and secure REST API for managing associations, members, contributions, projects, governance, documents, notifications, and communications.

Built with Spring Boot and PostgreSQL, the platform provides role-based access control, JWT authentication, API documentation, and a scalable architecture designed for future enterprise identity management.

---

## 🌐 Live Demo

### Frontend Application

https://gestion-associations-front.vercel.app

### Backend API

https://gestionassociations.onrender.com

---

## 🚀 Overview

This platform helps associations and non-profit organizations centralize and manage their daily operations through a secure and scalable web application.

### Core Domains

* 👥 Member Management
* 💰 Contributions & Payments
* 🏛️ Bureau & Governance
* 📅 Events & Activities
* 📁 Document Management
* 📨 Email Communication
* 🔔 Notifications
* 📊 Dashboard & Reporting
* 🔐 Role-Based Access Control

---

## 🛠️ Technology Stack

| Layer                 | Technology            |
| --------------------- | --------------------- |
| Language              | Java 17               |
| Framework             | Spring Boot 3.5       |
| Database              | PostgreSQL            |
| Security              | Spring Security + JWT |
| Documentation         | Swagger / OpenAPI 3   |
| Query Layer           | QueryDSL              |
| Mapping               | MapStruct             |
| Boilerplate Reduction | Lombok                |
| Build Tool            | Maven                 |
| Containerization      | Docker                |

---

## 🏗️ Architecture

The application follows a layered architecture:

```text
Controller Layer
       ↓
Service Layer
       ↓
Repository Layer
       ↓
PostgreSQL Database
```

### Cross-Cutting Concerns

* Authentication & Authorization
* Validation
* Exception Handling
* API Documentation
* DTO Mapping
* QueryDSL Dynamic Queries

---

## 🔐 Security

### Version 1 (Current)

The current implementation uses a custom JWT authentication system built with Spring Security.

#### Supported Roles

* USER
* ADMIN
* SUPER_ADMIN

#### Features

* JWT Authentication
* Protected REST Endpoints
* Role-Based Access Control (RBAC)
* Secure Password Management
* Authorization Filters

---

### Version 2 (Planned)

The next major version will migrate authentication and authorization to Keycloak.

#### Planned Improvements

* OAuth2 Authorization Server
* OpenID Connect (OIDC)
* Single Sign-On (SSO)
* Centralized User Management
* Identity Federation
* Enterprise Security Model

---

## 📦 Features

### 👥 Member Management

* Create and manage members
* Update member profiles
* Track member history
* Manage active and inactive members
* Association assignment

### 💰 Contributions & Payments

* Contribution creation and tracking
* Payment management
* Due date monitoring
* Contribution status management
* Payment history

### 🏛️ Association Administration

* Association management
* User assignment
* Role assignment
* Administrative dashboard

### 📁 Document Management

* Document storage
* Document access management
* Secure sharing links

### 📨 Communication

* Email sending
* Email code verification
* Notification management
* Activity tracking

### 📊 Dashboard

* Global statistics
* Member evolution charts
* Contribution analytics
* Recent activity overview

### 🔐 Access Control

* User Management
* Role Management
* Bureau Management
* RBAC Authorization

---

## 🚀 Getting Started

### Prerequisites

* Java 17+
* PostgreSQL
* Maven 3.9+

### Clone the Repository

```bash
git clone https://github.com/Adiallo1404/GestionAssociations.git
cd GestionAssociations
```

### Build the Project

```bash
mvn clean install
```

### Run the Application

```bash
mvn spring-boot:run
```

Application URL:

```text
http://localhost:8082
```

---

## 📚 API Documentation

### Production

#### Swagger UI

https://gestionassociations.onrender.com/swagger-ui/index.html

### Local Development

#### Swagger UI

http://localhost:8082/swagger-ui/index.html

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

* Layered Architecture
* DTO Pattern
* Service-Oriented Design
* Validation & Exception Handling
* OpenAPI Documentation
* QueryDSL Dynamic Filtering
* Secure Authentication & Authorization

---

## 🗺️ Roadmap

### Completed

* [x] JWT Authentication
* [x] RBAC Authorization
* [x] Association Management
* [x] Member Management
* [x] Contributions Management
* [x] Payment Tracking
* [x] Bureau Management
* [x] Project Management
* [x] Email Notifications
* [x] Swagger Documentation
* [x] Docker Support

### Version 2

* [ ] Keycloak Integration
* [ ] OAuth2 / OpenID Connect
* [ ] Single Sign-On (SSO)
* [ ] Centralized Identity Management
* [ ] CI/CD Pipeline

### Future Enhancements

* [ ] Automated Testing
* [ ] Monitoring & Observability
* [ ] Audit Logs
* [ ] Multi-Tenant Architecture

---

## 👨‍💻 Author

**Alassane Diallo**

Java / Spring Boot Backend Developer

Focused on secure, scalable and maintainable enterprise applications.
