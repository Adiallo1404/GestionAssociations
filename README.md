# POTTAL_AI — Backend

> L'intelligence au service du collectif.

POTTAL_AI is an AI-powered association management platform designed to help associations and non-profit organizations manage their operations, finances, members, projects and communications through a secure and intelligent digital environment.

Built with Java, Spring Boot, PostgreSQL, Keycloak and Spring AI, the platform combines traditional association management capabilities with an intelligent AI agent capable of analyzing business data, providing contextual assistance and preparing authorized administrative actions.

## Project Status

| Version | Description | Status |
|---------|-------------|--------|
| V1 | Core association management and JWT authentication | Completed |
| V2 | Keycloak integration and centralized identity management | Production |
| V3 | AI agent integration and POTTAL_AI branding | In development |

## Live Demo

The following URLs currently serve the existing V2 production environment.

### Frontend Application

https://gestion-associations-front.vercel.app

### Backend API

https://gestionassociations.onrender.com

### API Documentation

https://gestionassociations.onrender.com/swagger-ui/index.html

The POTTAL_AI V3 environment is currently under development and validation.

## Overview

POTTAL_AI centralizes association management within a secure and maintainable platform.

The application provides business management features, financial reporting, role-based access control and intelligent assistance through an integrated AI agent.

### Core Domains

- Association Management
- Member Management
- Contributions and Payments
- Executive Committee and Governance
- Project Management
- Project Expenses
- Project Partners
- Events and Activities
- Document Management
- Email Communication
- Notifications
- Dashboard and Reporting
- User, Role and Permission Management
- Artificial Intelligence

## Technology Stack

| Layer | Technology |
|-------|------------|
| Language | Java 17 |
| Backend Framework | Spring Boot 3.5.10 |
| Frontend | React |
| Database | PostgreSQL |
| Database Hosting | Neon |
| Persistence | Spring Data JPA / Hibernate |
| Security | Spring Security |
| Identity Provider | Keycloak |
| Authentication | OAuth2 / OpenID Connect / JWT |
| AI Framework | Spring AI 1.0.3 |
| AI Providers | Groq, OpenAI, Anthropic |
| Query Layer | QueryDSL 5.1.0 |
| DTO Mapping | MapStruct |
| Code Generation | Lombok |
| API Documentation | Swagger / OpenAPI 3 |
| Email Provider | Brevo |
| Build Tool | Maven |
| Testing | JUnit 5 / Mockito |
| Code Coverage | JaCoCo |
| Containerization | Docker |
| CI/CD | GitHub Actions |
| Backend Hosting | Render |
| Frontend Hosting | Vercel |

## Architecture

POTTAL_AI follows a modular layered architecture designed to separate business logic, security, persistence and artificial intelligence capabilities.

```text
                    React Frontend
                          |
                       REST API
                          |
              Spring Security / Keycloak
                          |
                  Controller Layer
                          |
                    Service Layer
                     /          \
            Business Services   AI Module
                     |              |
              Repository Layer   AI Providers
                     |              |
                 PostgreSQL     Groq / OpenAI
                                  Anthropic
```

### Architectural Principles

- Separation of concerns
- Modular business architecture
- Service-oriented design
- Dependency injection
- DTO-based API communication
- Repository abstraction
- Transaction management
- Association-scoped authorization
- Centralized exception handling
- Dynamic query filtering
- Provider-independent AI architecture
- Human-in-the-loop action execution

## Artificial Intelligence — V3

POTTAL_AI introduces Pottal AI, an intelligent agent integrated directly into the association management platform.

Unlike a standalone chatbot, Pottal AI can interact with authorized business services, retrieve contextual information, analyze association data and prepare administrative actions.

The agent operates within the authenticated user's permissions and the current association context.

### AI Architecture

```text
                       User Request
                            |
                      AI Controller
                            |
                       AI Chat Service
                            |
                     Agent Orchestrator
                            |
          +-----------------+-----------------+
          |                 |                 |
    Conversation       Model Router      Tool Registry
       Memory               |                 |
          |          +------+------+      Tool Executor
          |          |      |      |          |
          |        Groq   OpenAI Anthropic    |
          |                                   |
          |                          Authorization Checks
          |                                   |
          |                          Human Confirmation
          |                                   |
          |                           Business Services
          |                                   |
          +-------------- PostgreSQL ---------+
```

### AI Providers

The AI module supports a multi-provider architecture.

| Provider | Model Family | Current Configuration |
|----------|--------------|-----------------------|
| Groq | GPT-OSS | Enabled |
| OpenAI | GPT | Disabled |
| Anthropic | Claude | Disabled |

Groq is the currently configured default provider.

OpenAI and Anthropic can be enabled through application configuration and valid API credentials.

The architecture supports configurable model routing and provider fallback. Automatic fallback is disabled in the current configuration.

### AI Agent Capabilities

- Contextual business assistance
- Association information retrieval
- Member directory analysis
- Personal profile assistance
- Personal contribution analysis
- Association financial analysis
- Contribution and payment tracking
- Outstanding contribution analysis
- Overdue member identification
- Financial risk analysis
- Project information retrieval
- Project budget analysis
- Project expense analysis
- General reminder preparation
- Payment reminder preparation
- Authorized email reminder execution
- Conversation history management
- Context-aware multi-turn conversations

Available capabilities depend on the authenticated user's permissions.

### Tool Calling

Pottal AI uses registered tools to interact with existing business services.

The backend includes 23 registered AI tools covering business information retrieval, analysis and authorized administrative operations.

Each tool is associated with:

- A unique tool name
- An input schema
- An execution scope
- Required permissions
- Confirmation requirements
- Execution status
- Persistent execution records

The AI agent cannot directly execute arbitrary database queries or bypass backend authorization.

### Conversation Memory

The AI module provides persistent conversation management.

Features include:

- Conversation creation
- Conversation history
- Conversation renaming
- Conversation archiving
- Conversation restoration
- Message persistence
- Recent conversation context
- Configurable context limits
- Association and user isolation

### Human-in-the-Loop

Sensitive administrative actions require explicit user confirmation before execution.

```text
User Request
     |
AI Analysis
     |
Action Preparation
     |
Authorization Validation
     |
Pending Confirmation
     |
     +-------------------+
     |                   |
  Approved            Rejected
     |                   |
Permission Recheck    Cancellation
     |
Action Execution
     |
Execution Tracking
     |
Result Reporting
```

The AI agent cannot approve sensitive actions on behalf of the user.

The backend controls confirmation expiration, approval, rejection, cancellation and execution.

### AI Security

The AI module applies multiple security controls:

- JWT-based authentication
- Association-scoped data access
- Role-based authorization
- Permission-based tool access
- User-specific conversation isolation
- Restricted financial information access
- Tool execution authorization
- Human confirmation for sensitive actions
- Confirmation expiration
- Authorization revalidation before execution
- Approved action payload validation
- Protection against repeated action execution
- Persistent execution tracking

Prompt-level security instructions complement backend authorization but do not replace it.

### AI Execution Tracking

The platform persists AI activity through dedicated entities.

| Entity | Responsibility |
|--------|----------------|
| AiConversationEntity | Conversation lifecycle |
| AiMessageEntity | Conversation messages and model metadata |
| AiToolExecutionEntity | Tool execution tracking |
| AiActionConfirmationEntity | Sensitive action approval workflow |
| AiReminderDeliveryEntity | Individual reminder delivery tracking |

The execution records support traceability, troubleshooting and administrative action auditing.

### Reminder Delivery Reliability

The reminder workflow includes:

- Approved recipient validation
- Recipient eligibility verification
- Persistent delivery reservations
- Deterministic idempotency keys
- Duplicate execution protection
- Individual delivery status tracking
- External provider response tracking
- Uncertain delivery outcome handling

Provider acceptance is distinguished from actual email delivery.

The platform does not automatically retry uncertain sensitive actions.

## Security

POTTAL_AI uses Keycloak as its identity provider and Spring Security as its backend authorization layer.

### Authentication

- OAuth2 Resource Server
- OpenID Connect
- JWT access token validation
- Centralized identity management
- Keycloak realm roles
- Protected REST endpoints

### Supported Roles

| Role | Scope |
|------|-------|
| USER | Authorized member-level operations |
| ADMIN | Authorized association administration |
| SUPER_ADMIN | Platform-level administration |

### Authorization

The authorization model combines global roles, association membership and business permissions.

A user's access to an association does not automatically grant administrative privileges.

The backend validates the user's association membership and required permissions before executing protected operations.

### AI Authorization

| Capability | USER | ADMIN | SUPER_ADMIN |
|------------|------|-------|-------------|
| AI conversation | Yes | Yes | Yes |
| Personal information | Yes | Yes | Yes |
| Member directory | Yes | Yes | Yes |
| Personal contribution analysis | Yes | Yes | Yes |
| Association financial analysis | No | Yes | Yes |
| Outstanding member analysis | No | Yes | Yes |
| General reminder preparation | Yes | Yes | Yes |
| Payment reminder preparation | No | Yes | Yes |
| Confirmation of authorized actions | Yes | Yes | Yes |

All operations remain subject to association access, assigned permissions and backend validation.

## Business Features

### Association Management

- Association creation and management
- Association information updates
- Association member assignment
- User assignment
- Role assignment
- Association-level administration

### Member Management

- Member creation
- Member profile management
- Membership history
- Active and inactive member management
- Association membership tracking

### Contributions and Payments

- Contribution creation and management
- Payment tracking
- Contribution status management
- Outstanding contribution monitoring
- Overdue contribution identification
- Penalty tracking
- Payment history
- Multi-currency financial reporting

### Governance

- Executive committee management
- Bureau member management
- Administrative role assignment
- Association governance tracking

### Project Management

- Project creation and management
- Project budget tracking
- Project expense management
- Project partner management
- Project financial analysis

### Events and Activities

- Association event management
- Activity management
- Calendar integration

### Document Management

- Document storage
- Document access management
- Document sharing

### Communication

- Email sending through Brevo
- Email verification codes
- General reminders
- Payment reminders
- Notification management
- Email history

### Dashboard and Reporting

- Association statistics
- Member statistics
- Contribution analytics
- Financial reporting
- Project budget analysis
- Personal statistics

## Project Structure

```text
src/
├── main/
│   ├── java/
│   │   └── gestionAssociations/
│   │       ├── ai/
│   │       │   ├── memory/
│   │       │   ├── orchestrator/
│   │       │   ├── prompt/
│   │       │   ├── provider/
│   │       │   ├── router/
│   │       │   └── tool/
│   │       ├── configurations/
│   │       ├── controllers/
│   │       ├── dto/
│   │       ├── entity/
│   │       ├── exception/
│   │       ├── mapper/
│   │       ├── repository/
│   │       ├── security/
│   │       └── services/
│   │           └── impl/
│   └── resources/
│       └── application.properties
└── test/
    └── java/
```

The existing Java package namespace is retained for compatibility with previous application versions.

## Getting Started

### Prerequisites

- Java 17 or later
- Maven 3.9 or later
- PostgreSQL database
- Keycloak instance
- Groq API key
- Brevo API key for real email operations
- Git
- Docker (optional)

### Clone the Repository

```bash
git clone https://github.com/Adiallo1404/GestionAssociations.git
cd GestionAssociations
git switch v3
```

The V3 branch must be available in the repository before it can be checked out from a fresh clone.

### Environment Configuration

Create a `.env` file at the project root.

```dotenv
DB_URL=jdbc:postgresql://localhost:5432/pottal_ai
DB_USERNAME=postgres
DB_PASSWORD=your_database_password

KEYCLOAK_CLIENT_SECRET=your_keycloak_client_secret

BREVO_API_KEY=your_brevo_api_key

GROQ_API_KEY=your_groq_api_key
GROQ_MODEL=openai/gpt-oss-120b

OPENAI_API_KEY=
ANTHROPIC_API_KEY=

AI_ACTIONS_ENABLED=false
```

Replace the placeholder values with credentials from your development environment.

Configure the Keycloak issuer URI, authentication server URL, realm and client ID in `application.properties` to match your development Keycloak instance.

Never commit the `.env` file or expose API keys, passwords and authentication tokens.

### Build the Project

```bash
mvn clean verify
```

### Run the Application

Before starting the application, verify that the database and Keycloak configuration point to an isolated development environment.

```bash
mvn spring-boot:run
```

The backend is available at:

http://localhost:8082

### Run the Executable JAR

```bash
java -jar target/pottal-ai-api-3.0.0-SNAPSHOT.jar
```

### Enable AI Actions

Sensitive AI action execution is disabled by default.

```dotenv
AI_ACTIONS_ENABLED=false
```

Enable it only in an authorized environment after verifying permissions, confirmation workflows and email provider configuration.

```dotenv
AI_ACTIONS_ENABLED=true
```

## API Documentation

The REST API is documented using Swagger and OpenAPI 3.

### Local Development

- Swagger UI: http://localhost:8082/swagger-ui.html
- OpenAPI specification: http://localhost:8082/api-docs

### Authentication

1. Obtain a valid Keycloak access token.
2. Open Swagger UI.
3. Select Authorize.
4. Provide the JWT access token.
5. Execute authorized API requests.

## AI API Endpoints

All AI endpoints are scoped to the current association.

### AI Chat

| Method | Endpoint |
|--------|----------|
| POST | /v1/associations/{associationId}/ai/chat |

### Conversations

| Method | Endpoint |
|--------|----------|
| POST | /v1/associations/{associationId}/ai/conversations |
| GET | /v1/associations/{associationId}/ai/conversations |
| GET | /v1/associations/{associationId}/ai/conversations/{conversationId}/messages |
| PATCH | /v1/associations/{associationId}/ai/conversations/{conversationId}/title |
| PATCH | /v1/associations/{associationId}/ai/conversations/{conversationId}/archive |
| PATCH | /v1/associations/{associationId}/ai/conversations/{conversationId}/restore |

### Action Confirmations

| Method | Endpoint |
|--------|----------|
| GET | /v1/associations/{associationId}/ai/confirmations |
| GET | /v1/associations/{associationId}/ai/confirmations/{confirmationId} |
| POST | /v1/associations/{associationId}/ai/confirmations/{confirmationId}/decision |
| PATCH | /v1/associations/{associationId}/ai/confirmations/{confirmationId}/cancel |

### Tool Executions

| Method | Endpoint |
|--------|----------|
| GET | /v1/associations/{associationId}/ai/tool-executions/{executionId} |
| GET | /v1/associations/{associationId}/ai/conversations/{conversationId}/tool-executions |
| GET | /v1/associations/{associationId}/ai/conversations/{conversationId}/messages/{messageId}/tool-executions |

## AI Use Cases

### Personal Contribution Analysis

```text
Analyse mes cotisations personnelles pour l'année 2026.
Présente les montants attendus, payés, impayés,
en retard et les pénalités pour chaque devise.
```

The agent retrieves authorized personal financial information and presents a structured analysis.

### Association Financial Analysis

```text
Analyse la situation financière de mon association.
Identifie les cotisations en retard et présente
les principaux risques financiers.
```

This operation requires appropriate association-level financial permissions.

### General Reminder

```text
Prépare un rappel général pour tous les membres actifs
concernant notre prochaine réunion.
```

The agent prepares an authorized reminder and initiates the confirmation workflow.

No email is sent before official approval.

### Payment Reminder

```text
Prépare un rappel de paiement pour les membres
ayant des cotisations en retard en 2026.
```

The agent identifies eligible recipients and prepares an action requiring administrative authorization and confirmation.

## Docker

Build the Docker image:

```bash
docker build -t pottal-ai-api:3.0.0 .
```

Run the container with an appropriate development environment configuration:

```bash
docker run --rm \
  --name pottal-ai-api \
  --env-file .env \
  -p 8082:8082 \
  pottal-ai-api:3.0.0
```

The configured database and identity provider must be accessible from the container.

Do not use production credentials for local container testing.

## Testing

The project uses automated tests and manual integration validation.

### Automated Testing

- JUnit 5
- Mockito
- Spring Boot Test
- Spring Security Test
- JaCoCo

Run the test suite:

```bash
mvn clean verify
```

Generate and access the JaCoCo report:

```text
target/site/jacoco/index.html
```

### Backend Validation

The latest successful backend validation before the POTTAL_AI renaming reported:

| Metric | Result |
|--------|--------|
| Tests discovered | 30 |
| Tests passed | 29 |
| Tests skipped | 1 |
| Failures | 0 |
| Errors | 0 |
| Maven build | SUCCESS |

### AI Integration Validation

The following scenarios have been manually tested in a development environment:

- AI conversation creation
- Personal financial analysis
- Association financial analysis
- Role-based AI authorization
- Cross-association access denial
- Unauthorized financial access denial
- General reminder preparation
- Payment reminder preparation
- Action approval
- Action cancellation
- Duplicate confirmation rejection
- Simulated email provider acceptance
- Individual reminder delivery tracking

Email execution tests use a mock Brevo provider to avoid sending real emails.

Production email delivery, load testing and broader provider compatibility testing remain to be validated.

## Continuous Integration

GitHub Actions is used to configure automated backend validation.

The CI workflow includes:

- Java environment setup
- Maven dependency management
- Project compilation
- Automated test execution
- Maven verification
- JaCoCo coverage reporting

Remote workflow execution for V3 remains to be validated.

## Development Practices

- Clean and maintainable code
- Modular architecture
- Layered application design
- DTO-based communication
- Service interfaces and implementations
- Centralized exception handling
- Bean validation
- Dynamic QueryDSL filtering
- Secure authentication and authorization
- Transaction management
- Environment-based configuration
- Automated testing
- Persistent AI execution tracking
- Human-in-the-loop AI actions

## Roadmap

### V1 — Core Platform

- [x] JWT authentication
- [x] Role-based access control
- [x] Association management
- [x] Member management
- [x] Contribution management
- [x] Payment tracking
- [x] Executive committee management
- [x] Project management
- [x] Document management
- [x] Email communication
- [x] Swagger documentation
- [x] Docker support

### V2 — Identity and Security

- [x] Keycloak integration
- [x] OAuth2 Resource Server
- [x] OpenID Connect
- [x] Centralized identity management
- [x] Association-scoped authorization
- [x] Role and permission management
- [x] Production deployment

### V3 — POTTAL_AI

- [x] Spring AI integration
- [x] Multi-provider AI architecture
- [x] AI model routing
- [x] AI agent orchestration
- [x] Persistent conversation memory
- [x] AI tool registry
- [x] Business service integration
- [x] Permission-based tool authorization
- [x] Association-scoped AI access
- [x] Financial analysis capabilities
- [x] Human confirmation workflow
- [x] General reminder preparation
- [x] Payment reminder preparation
- [x] Persistent tool execution tracking
- [x] Reminder delivery tracking
- [x] Duplicate execution protection
- [x] Automated backend tests
- [x] JaCoCo coverage reporting
- [x] GitHub Actions workflow configuration
- [ ] POTTAL_AI backend branding validation
- [ ] React AI chat interface
- [ ] Conversation management interface
- [ ] Action confirmation interface
- [ ] AI execution status interface
- [ ] POTTAL_AI frontend branding
- [ ] Remote CI workflow validation
- [ ] Isolated staging deployment
- [ ] End-to-end validation
- [ ] V3 production release

### Future Enhancements

- [ ] Retrieval-Augmented Generation (RAG)
- [ ] Semantic document search
- [ ] Vector database integration
- [ ] Model Context Protocol (MCP)
- [ ] Advanced AI analytics
- [ ] AI usage and cost monitoring
- [ ] Provider fallback validation
- [ ] Streaming AI responses
- [ ] Advanced monitoring and observability
- [ ] Database migration management
- [ ] Extended automated test coverage
- [ ] Performance and load testing
- [ ] Automated deployment pipelines

## Documentation

Additional project documentation:

- [CHANGELOG.md](CHANGELOG.md)
- [INTEGRATION.md](INTEGRATION.md)

## Author

**Alassane Diallo**

Software Engineer — Java, Spring Boot, React and Artificial Intelligence

Focused on designing secure, scalable and maintainable enterprise applications with intelligent automation and modern software architecture.

GitHub: https://github.com/Adiallo1404

## POTTAL_AI

**L'intelligence au service du collectif.**

Empowering associations through technology, intelligence and collaboration.
## V3 - Hierarchical financial reporting

The application also supports independent associations and optional parent/child
organizations. See [V3 finalization guide](V3_FINALISATION.md) for the new consolidated
endpoint, permissions, calculation rules, migration and deployment checks.
