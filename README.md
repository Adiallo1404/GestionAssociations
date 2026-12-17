
<div align="center">

# 🌍 POTTAL AI

### Intelligence at the service of communities

**AI-Powered Association Management Platform — Backend**

[![Live Demo](https://img.shields.io/badge/Live_Demo-POTTAL_AI-6366F1?style=for-the-badge&logo=vercel)](https://pottalai.vercel.app)
[![Backend](https://img.shields.io/badge/Backend-Render-46E3B7?style=for-the-badge&logo=render)](https://gestionassociations.onrender.com)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Alassane_Diallo-0077B5?style=for-the-badge&logo=linkedin)](https://www.linkedin.com/in/alassane-diallo-dev)

![Java](https://img.shields.io/badge/Java-17-ED8B00?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5-6DB33F?style=flat-square&logo=springboot&logoColor=white)
![Spring AI](https://img.shields.io/badge/Spring_AI-1.0-6DB33F?style=flat-square&logo=spring)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=flat-square&logo=postgresql&logoColor=white)
![Keycloak](https://img.shields.io/badge/Keycloak-Identity_Management-4D4D4D?style=flat-square&logo=keycloak)
![Docker](https://img.shields.io/badge/Docker-2496ED?style=flat-square&logo=docker&logoColor=white)
![Version](https://img.shields.io/badge/Version-3.0-8B5CF6?style=flat-square)
![Status](https://img.shields.io/badge/Status-Deployed-success?style=flat-square)

---

**Manage. Connect. Analyze. Empower.**

[Live Application](https://pottalai.vercel.app) •
[Frontend Repository](https://github.com/Adiallo1404/gestion-associations-front) •
[API Documentation](https://gestionassociations.onrender.com/swagger-ui/index.html)

</div>

---

## 📖 About the Project

**POTTAL AI** is a full-stack, AI-powered platform designed to modernize the management of associations, communities and non-profit organizations.

The platform centralizes membership management, financial operations, organizational governance, project monitoring, documents and communication within a secure digital ecosystem.

Version 3 introduces an intelligent AI agent, multi-currency financial management, hierarchical association structures and a redesigned user experience.

The backend is built with Java, Spring Boot, Spring AI and PostgreSQL, with centralized identity management through Keycloak.

---

## 🌐 Live Deployment

| Component | Technology | Access |
|---|---|---|
| Web Application | React / TypeScript / Vercel | [Open POTTAL AI](https://pottalai.vercel.app) |
| Backend API | Spring Boot / Render | [Backend API](https://gestionassociations.onrender.com) |
| Identity Provider | Keycloak | [Identity Server](https://gestassoc-keycloak-v2.onrender.com) |
| Database | PostgreSQL / Neon | Managed cloud database |
| AI Inference | Groq | Server-side integration |
| API Documentation | Swagger / OpenAPI | [Swagger UI](https://gestionassociations.onrender.com/swagger-ui/index.html) |

> The application is deployed using cloud services. Free-tier infrastructure may introduce cold-start delays. Authentication is required to access protected features.

---

## ✨ What's New in Version 3

| Feature | Description |
|---|---|
| 🤖 Intelligent AI Agent | Context-aware assistant integrated with business services |
| ⚡ SSE Streaming | Progressive AI responses using Server-Sent Events |
| 🧠 Conversation Memory | Persistent conversations and contextual message history |
| 🔀 AI Provider Routing | Extensible routing architecture for multiple AI providers |
| 🛡️ AI Authorization | Association-scoped access and permission-aware tools |
| 💱 Multi-Currency Finance | Original, converted and net payment amounts |
| 🌐 Association Hierarchy | Parent-child organizational structures |
| 📊 Consolidated Reporting | Financial analysis across authorized association hierarchies |
| 📋 Human-in-the-Loop | Confirmation workflow for sensitive AI actions |
| 🎨 Modern User Experience | Redesigned React dashboard and AI interface |

---

## 🤖 POTTAL AI — Intelligent Agent

POTTAL AI is designed as a business-oriented AI agent rather than a standalone conversational chatbot.

It connects language models to authorized application services, enabling users to interact with association data through natural language.

### Agent Capabilities

- Natural language interaction
- Association information retrieval
- Personal statistics and contribution analysis
- Association financial analysis
- Project financial summaries
- Financial risk identification
- Consolidated financial reporting
- Persistent conversation history
- Permission-aware tool execution
- AI tool execution tracking
- Reminder preparation and confirmation workflows

### Example Questions

```text
Introduce my association and summarize its activities.

Analyze my contributions and payment history.

Provide a financial overview of my association.

Identify projects with potential budget risks.

Summarize my personal statistics.

Prepare a reminder for association members.
```

Available capabilities depend on the authenticated user's role, association membership and effective permissions.

### AI Provider Architecture

| Provider | Integration | Deployment Status |
|---|---|---|
| Groq | OpenAI-compatible API | Active |
| OpenAI | Spring AI | Configurable |
| Anthropic | Spring AI | Configurable |

The provider routing architecture supports configurable retry and fallback strategies.

Groq is the currently active production provider.

### AI Execution Workflow

```mermaid
flowchart TD
    A[Authenticated User] --> B[AI Chat Controller]
    B --> C[AI Chat Service]
    C --> D[Agent Orchestrator]

    D --> E[Conversation Memory]
    D --> F[Prompt Builder]
    D --> G[AI Model Router]

    G --> H[Groq]
    G -. Configurable .-> I[OpenAI]
    G -. Configurable .-> J[Anthropic]

    D --> K[AI Tool Registry]
    K --> L[Permission Validation]
    L --> M[Authorized Business Tools]
    M --> N[Business Services]
    N --> O[(PostgreSQL)]

    M --> P{Sensitive Action?}
    P -->|Yes| Q[Confirmation Required]
    P -->|No| R[Tool Result]

    Q --> D
    R --> D

    D --> S[Response Generation]
    S --> T[SSE Response]
    T --> A

    classDef primary fill:#4338ca,color:#fff,stroke:#6366f1
    classDef ai fill:#0891b2,color:#fff,stroke:#06b6d4
    classDef security fill:#047857,color:#fff,stroke:#10b981
    classDef data fill:#334155,color:#fff,stroke:#64748b

    class B,C,D primary
    class G,H,I,J,S,T ai
    class L,P,Q security
    class E,O data
```

### Responsible AI Design

- Authentication and authorization remain enforced by the backend.
- AI tools operate within authorized association boundaries.
- Sensitive actions require an explicit confirmation workflow.
- AI conversations and tool executions are persisted.
- Provider credentials remain server-side.
- Action execution can be disabled through configuration.

AI action execution is currently disabled in production. Read-only conversational and analytical capabilities remain available according to permissions.

---

## 💱 Multi-Currency Financial Management

POTTAL AI supports financial operations across associations operating in different monetary environments.

### Financial Capabilities

- Contribution management
- Payment recording and tracking
- Association reference currency
- Exchange rate management
- Currency conversion
- Transfer fee tracking
- Net payment calculation
- Payment reference management
- Association-level financial summaries
- Consolidated financial reporting
- Financial risk analysis
- PDF and Excel reporting through the web application

### Payment Model

```mermaid
flowchart LR
    A[Original Payment] --> B[Exchange Rate]
    B --> C[Converted Amount]
    C --> D[Transfer Fees]
    D --> E[Net Amount Received]
    E --> F[Contribution Allocation]
    F --> G[Financial Reporting]
```

The financial model distinguishes recorded payment transactions from contribution statuses to improve reporting accuracy.

---

## 🏢 Core Business Modules

| Module | Responsibilities |
|---|---|
| Association Management | Organizational information and hierarchy |
| Membership | Member profiles, assignments and history |
| Contributions | Contribution configuration and status tracking |
| Payments | Financial transactions and currency conversion |
| Governance | Bureau management and role assignment |
| Projects | Project management and budget monitoring |
| Documents | Document storage and access management |
| Communication | Email and member communication |
| Notifications | User notifications and activity updates |
| Administration | Users, roles and permissions |
| Artificial Intelligence | Conversational assistance and business tools |
| Reporting | Financial summaries and dashboard statistics |

---

## 🏗️ System Architecture

POTTAL AI follows a modular, layered backend architecture with separation between presentation, business logic, persistence, security and AI orchestration.

```mermaid
flowchart TB
    U[Users] --> F[React / TypeScript Frontend]

    F <-->|OpenID Connect| KC[Keycloak]
    F -->|HTTPS / JWT / REST / SSE| API[Spring Boot API]

    API --> SEC[Spring Security]
    SEC --> CTRL[REST Controllers]

    CTRL --> SVC[Business Services]
    CTRL --> AI[AI Agent Module]

    AI --> ROUTER[AI Provider Router]
    ROUTER --> GROQ[Groq LLM API]

    AI --> TOOLS[Authorized AI Tools]
    TOOLS --> SVC

    SVC --> REPO[JPA / QueryDSL Repositories]
    REPO --> DB[(PostgreSQL / Neon)]

    SVC --> MAIL[Brevo Email API]
    SVC --> KADMIN[Keycloak Admin API]
    KADMIN --> KC

    classDef frontend fill:#4338ca,color:#fff,stroke:#6366f1
    classDef backend fill:#166534,color:#fff,stroke:#22c55e
    classDef ai fill:#0e7490,color:#fff,stroke:#06b6d4
    classDef external fill:#334155,color:#fff,stroke:#64748b

    class F frontend
    class API,SEC,CTRL,SVC,REPO backend
    class AI,ROUTER,TOOLS,GROQ ai
    class DB,KC,MAIL,KADMIN external
```

### Backend Design Principles

- Layered architecture
- Modular business services
- DTO-based API contracts
- Separation of concerns
- Dependency injection
- Transaction management
- Centralized exception handling
- Dynamic query filtering
- Role and permission-based authorization
- Extensible AI provider integration

---

## 🛠️ Technology Stack

<div align="center">

<img src="https://skillicons.dev/icons?i=java,spring,postgres,docker,maven,git,github,react,ts,vite" />

</div>

| Category | Technologies |
|---|---|
| Programming Language | Java 17 |
| Backend Framework | Spring Boot 3.5 |
| Artificial Intelligence | Spring AI 1.0, Groq |
| Persistence | Spring Data JPA, Hibernate |
| Database | PostgreSQL, Neon |
| Dynamic Queries | QueryDSL |
| Object Mapping | MapStruct |
| Security | Spring Security, OAuth2, JWT |
| Identity Management | Keycloak, OpenID Connect |
| API Communication | REST, JSON, SSE |
| API Documentation | Swagger, OpenAPI 3 |
| Email Integration | Brevo |
| Build & Dependencies | Maven |
| Containerization | Docker |
| Frontend | React, TypeScript, Vite |
| Deployment | Render, Vercel, Neon |
| Version Control | Git, GitHub |

---

## 🔐 Security & Identity Management

Authentication is centralized through Keycloak using OAuth2 and OpenID Connect.

The Spring Boot backend operates as an OAuth2 Resource Server and independently validates incoming JWT access tokens.

Application-specific authorization is enforced through Spring Security, association membership and database-backed permissions.

### Role-Based Access Control

| Role | Access Scope |
|---|---|
| `SUPER_ADMIN` | Platform-wide administrative access |
| `ADMIN` | Administrative operations within authorized associations |
| `USER` | Personal and permitted association-level operations |

### AI Access Control

All three supported roles can access the AI assistant when their effective permissions allow it.

AI capabilities are restricted according to role, association membership and tool-specific permissions.

| Capability | USER | ADMIN | SUPER_ADMIN |
|---|---|---|---|
| AI Conversation | Authorized | Authorized | Authorized |
| Personal Statistics | Permission-based | Permission-based | Available |
| Association Analysis | Permission-based | Permission-based | Available |
| Financial Administration | Restricted | Permission-based | Available |
| Platform-wide Operations | Restricted | Restricted | Available |

### Security Features

- JWT validation
- Stateless API authentication
- OAuth2 / OpenID Connect
- Role-based access control
- Association-scoped permissions
- Keycloak Admin API integration
- Protected REST endpoints
- Server-side AI credentials
- AI tool authorization
- Sensitive action confirmation
- Environment-based configuration

### Keycloak Clients

| Client | Type | Purpose |
|---|---|---|
| `gestassoc-front` | Public | Browser-based authentication |
| `gestassoc-api` | Confidential | Backend identity administration |

---

## 📂 Backend Project Structure

```text
GestionAssociations/
├── database/
├── src/
│   ├── main/
│   │   ├── java/gestionAssociations/
│   │   │   ├── ai/
│   │   │   │   ├── memory/
│   │   │   │   ├── orchestrator/
│   │   │   │   ├── router/
│   │   │   │   └── tool/
│   │   │   ├── controllers/
│   │   │   ├── dto/
│   │   │   ├── entity/
│   │   │   ├── enums/
│   │   │   ├── exception/
│   │   │   ├── repository/
│   │   │   ├── security/
│   │   │   └── services/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
├── Dockerfile
├── pom.xml
├── .gitignore
└── README.md
```

Simplified structure highlighting the main backend components.

---

## 🚀 Getting Started

### Prerequisites

- Java 17 or later
- Maven 3.9+
- PostgreSQL
- Keycloak
- Groq API key for AI functionality
- Docker (optional)

### 1. Clone the Repository

```bash
git clone --branch v3 https://github.com/Adiallo1404/GestionAssociations.git

cd GestionAssociations
```

### 2. Configure Environment Variables

Configure the following environment variables in your IDE, operating system or deployment environment.

```properties
# Application
PORT=8082

# PostgreSQL
DB_URL=jdbc:postgresql://localhost:5432/gestassoc
DB_USERNAME=postgres
DB_PASSWORD=your_database_password
DB_DDL_AUTO=validate

# Keycloak
KEYCLOAK_ISSUER_URI=http://localhost:8080/realms/gestassoc
KEYCLOAK_AUTH_SERVER_URL=http://localhost:8080
KEYCLOAK_CLIENT_SECRET=your_client_secret

# Email
BREVO_API_KEY=your_brevo_api_key

# AI Provider
GROQ_ENABLED=true
GROQ_API_KEY=your_groq_api_key
GROQ_MODEL=openai/gpt-oss-120b
GROQ_MAX_TOKENS=1024

# Optional AI Providers
OPENAI_ENABLED=false
ANTHROPIC_ENABLED=false

# AI Routing
AI_DEFAULT_PROVIDER=GROQ
AI_FALLBACK_ENABLED=false

# AI Memory
AI_MEMORY_MAX_MESSAGES=10
AI_MEMORY_MAX_CONTEXT_TOKENS=3000

# Sensitive Actions
AI_ACTIONS_ENABLED=false
```

> Never commit real credentials or API keys to version control. The database schema must be initialized and compatible with the application before starting with Hibernate validation enabled.

### 3. Build and Verify

```bash
mvn clean verify
```

Using the Maven Wrapper on Windows:

```powershell
.\mvnw.cmd clean verify
```

### 4. Start the Backend

```bash
mvn spring-boot:run
```

The backend runs at:

```text
http://localhost:8082
```

---

## 📚 API Documentation

Interactive API documentation is provided through Swagger and OpenAPI.

| Environment | Documentation |
|---|---|
| Production | [Swagger UI](https://gestionassociations.onrender.com/swagger-ui/index.html) |
| Local | [Swagger UI](http://localhost:8082/swagger-ui/index.html) |

### AI Chat Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/v1/associations/{associationId}/ai/chat` | Standard AI conversation |
| POST | `/v1/associations/{associationId}/ai/chat/stream` | SSE AI conversation |

Protected endpoints require a valid JWT access token and appropriate permissions.

---

## 🐳 Docker Deployment

Build the backend container:

```bash
docker build -t pottal-ai-api:v3 .
```

Run the container with a configured environment file:

```bash
docker run --rm \
  --name pottal-ai-api \
  --env-file .env \
  -p 8082:8082 \
  pottal-ai-api:v3
```

The database and identity provider must be reachable from the container.

---

## ☁️ Cloud Infrastructure

```mermaid
flowchart LR
    USER[Web / Mobile Browser] --> V[Vercel]
    V --> R[Render - Spring Boot API]
    V <--> K[Render - Keycloak]
    R --> K
    R --> N[(Neon PostgreSQL)]
    R --> G[Groq AI]
    R --> B[Brevo Email]

    classDef cloud fill:#4338ca,color:#fff,stroke:#6366f1
    classDef data fill:#047857,color:#fff,stroke:#10b981
    classDef ai fill:#0e7490,color:#fff,stroke:#06b6d4

    class V,R,K cloud
    class N data
    class G ai
```

| Service | Hosting Platform |
|---|---|
| Frontend | Vercel |
| Backend | Render |
| Identity Provider | Render |
| Database | Neon |
| AI Inference | Groq |
| Email | Brevo |

---

## 🧪 Engineering Practices

- RESTful API design
- Clean separation of responsibilities
- DTO validation and mapping
- Transactional business operations
- Centralized error handling
- Structured application logging
- Dynamic filtering with QueryDSL
- Secure configuration management
- AI execution tracking
- Container-based deployment
- Git-based version control

---

## 🗺️ Project Roadmap

### Version 1 — Core Platform

- [x] Association management
- [x] Member management
- [x] Contributions management
- [x] Project management
- [x] Bureau and governance
- [x] Documents and communication

### Version 2 — Security & Cloud

- [x] Keycloak integration
- [x] OAuth2 / OpenID Connect
- [x] JWT authentication
- [x] Role-based access control
- [x] Docker containerization
- [x] Cloud deployment

### Version 3 — Artificial Intelligence & Finance

- [x] Spring AI integration
- [x] Groq provider integration
- [x] AI agent orchestration
- [x] Conversation persistence
- [x] AI tool registry
- [x] Permission-aware AI tools
- [x] SSE response support
- [x] Multi-currency financial model
- [x] Association hierarchy
- [x] Consolidated financial reporting
- [x] Modern frontend dashboard
- [x] Production deployment

### Future Enhancements

- [ ] Extended automated test coverage
- [ ] Advanced monitoring and observability
- [ ] Automated database migrations
- [ ] AI response quality evaluation
- [ ] Improved token and cost optimization
- [ ] Retrieval-Augmented Generation (RAG)
- [ ] Advanced financial forecasting
- [ ] React Native mobile application
- [ ] Extended CI/CD automation

---

## 🔗 Related Repositories

| Repository | Description |
|---|---|
| [GestionAssociations](https://github.com/Adiallo1404/GestionAssociations/tree/v3) | Spring Boot backend and AI agent |
| [gestion-associations-front](https://github.com/Adiallo1404/gestion-associations-front/tree/v3) | React / TypeScript frontend |
| [gestassoc-keycloak-image](https://github.com/Adiallo1404/gestassoc-keycloak-image) | Keycloak identity infrastructure |

---

## 👨‍💻 About the Author

<div align="center">

### Alassane Diallo

**Full Stack Software Developer**

Java • Spring Boot • React • Angular • React Native

Artificial Intelligence • Microservices • Secure APIs • Cloud Deployment

Passionate about building secure, maintainable and intelligent software solutions that address real-world challenges.

**Open to full-time software engineering opportunities (CDI) in France.**

[![GitHub](https://img.shields.io/badge/GitHub-Adiallo1404-181717?style=for-the-badge&logo=github)](https://github.com/Adiallo1404)
[![LinkedIn](https://img.shields.io/badge/LinkedIn-Alassane_Diallo-0077B5?style=for-the-badge&logo=linkedin)](https://www.linkedin.com/in/alassane-diallo-dev)
[![Email](https://img.shields.io/badge/Email-Contact_Me-EA4335?style=for-the-badge&logo=gmail&logoColor=white)](mailto:alassanediallozig@gmail.com)

---

### ⭐ Support the Project

If you find POTTAL AI interesting, consider giving this repository a star.

**POTTAL AI — Technology, Intelligence & Community**

![Visitors](https://komarev.com/ghpvc/?username=Adiallo1404&label=Profile%20views&color=6366f1&style=flat-square)

</div>
