# POTTAL_AI — Integration and Validation Guide

> L'intelligence au service du collectif.

## 1. Purpose

This document describes the integration, configuration, validation and deployment preparation of POTTAL_AI V3.

V3 introduces an intelligent AI agent into the existing association management platform while preserving compatibility with the V2 business architecture and infrastructure.

V3 is currently under development and validation. It is not yet a production-certified release.

## 2. Version Strategy

| Version | Description | Status |
|---------|-------------|--------|
| V1 | Core association management | Completed |
| V2 | Keycloak integration and centralized identity management | Production |
| V3 | AI agent integration and POTTAL_AI branding | In development |

The existing V2 production environment must remain operational throughout V3 development and integration.

No production deployment or infrastructure migration should occur before completing staging validation.

## 3. Application Identity

| Component | Identifier |
|-----------|------------|
| Platform | POTTAL_AI |
| AI Assistant | Pottal AI |
| Backend | pottal-ai-api |
| Frontend | pottal-ai-web |
| Maven Version | 3.0.0-SNAPSHOT |
| Development Branch | v3 |
| Java Version | 17 |
| Spring Boot Version | 3.5.10 |
| Spring AI Version | 1.0.3 |

The existing technical identifiers are intentionally preserved:

- Java package namespace: gestionAssociations
- Maven group ID: gestion.associations.sn
- Keycloak realm: gestassoc
- Keycloak client ID: gestassoc-api
- Existing database table names
- Existing REST API endpoint paths
- Existing GitHub repository
- Existing production URLs
- Existing reminder idempotency key namespace

Commercial branding changes do not require immediate infrastructure renaming.

## 4. Integration Prerequisites

The development environment requires:

- Java 17 or later
- Maven 3.9 or later
- Git
- PostgreSQL
- Keycloak
- Groq API credentials
- An isolated development database
- A mock email provider for sensitive action testing

Optional components:

- Docker
- OpenAI API credentials
- Anthropic API credentials

OpenAI and Anthropic remain disabled by default.

## 5. Git Integration Strategy

All V3 development must remain isolated from the production branch.

Check the current branch:

```bash
git branch --show-current
```

Switch to the existing V3 development branch:

```bash
git switch v3
```

Inspect local changes:

```bash
git status
git diff
git diff --stat HEAD
```

Before committing, verify that sensitive and temporary files are excluded from version control:

```bash
git check-ignore .env uploads/ mock_brevo.py
git ls-files -- .env uploads/ mock_brevo.py
```

If a temporary file is not ignored, update `.gitignore` before staging.

If sensitive files are already tracked, resolve the issue before committing.

Do not commit:

- Environment credentials
- Database passwords
- AI provider API keys
- Keycloak client secrets
- Authentication tokens
- Uploaded user documents
- Temporary local email simulation scripts

Preserve the existing `.git` directory and local environment configuration.

Do not merge V3 into the production branch before completing release validation.

## 6. Environment Configuration

Create or update the local `.env` file using development credentials.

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

Replace all placeholder values with valid development credentials.

Configure the Keycloak issuer URI, authentication server URL, realm and client ID to match the isolated development identity provider.

The current application configuration retains existing infrastructure defaults for compatibility.

Always verify the effective database and Keycloak configuration before starting the application.

Never start V3 against the production database for development or integration testing.

## 7. Database Integration

POTTAL_AI V3 introduces persistent AI entities for:

- Conversations
- Messages
- Tool executions
- Action confirmations
- Reminder deliveries

The AI module requires database support for:

- Entity relationships
- Foreign key constraints
- Unique constraints
- Execution status tracking
- Confirmation status tracking
- Optimistic locking
- Pessimistic locking
- Recipient delivery reservations
- Role and permission assignments

### Development Database

Use an isolated PostgreSQL database or a dedicated Neon development branch.

Before running V3:

1. Verify the database connection URL.
2. Verify that the database is not the production database.
3. Prepare the required V3 schema.
4. Update permission constraints where required.
5. Assign AI permissions to isolated test accounts.
6. Verify existing V2 data compatibility.
7. Validate the resulting schema.

After preparing the schema, use:

```properties
spring.jpa.hibernate.ddl-auto=validate
```

The application must not rely on automatic Hibernate schema updates for production migrations.

Versioned database migrations must be prepared and validated before the V3 production release.

## 8. AI Provider Configuration

The AI architecture supports multiple providers.

| Provider | Default Status |
|----------|----------------|
| Groq | Enabled |
| OpenAI | Disabled |
| Anthropic | Disabled |

The current default provider is Groq.

```properties
ai.providers.groq.enabled=true
ai.providers.openai.enabled=false
ai.providers.anthropic.enabled=false

ai.routing.default-provider=GROQ
ai.routing.fallback-enabled=false
```

Provider credentials must be supplied through environment variables.

The current configuration does not automatically switch to another provider when Groq fails.

Before enabling automatic fallback:

- Validate each provider independently.
- Verify tool calling compatibility.
- Verify structured tool arguments.
- Verify response handling.
- Verify timeout behavior.
- Verify retry behavior.
- Verify rate limit handling.
- Verify provider-specific errors.
- Verify conversation continuity.
- Verify that sensitive actions cannot be duplicated.

## 9. AI Authorization

POTTAL_AI uses Keycloak authentication and backend business permissions to authorize AI operations.

The authorization model combines:

- Authenticated user identity
- Global Keycloak roles
- Association membership
- Association-level roles
- Business permissions
- AI tool execution scope
- Action confirmation ownership

### Supported Roles

- USER
- ADMIN
- SUPER_ADMIN

### USER Permissions

The standard USER AI permission allowlist includes:

```text
AI_CHAT
ASSOCIATION_READ
MEMBER_READ
PERSONAL_PROFILE_READ
PERSONAL_STATISTICS_READ
PERSONAL_CONTRIBUTION_READ
GENERAL_REMINDER_SEND
```

A USER may access authorized personal information, association information and member directory data.

A USER may prepare and confirm an authorized general reminder when sensitive AI actions are enabled.

A USER must not access restricted association financial information or execute targeted payment reminders.

### ADMIN Permissions

The AI-related ADMIN permission set includes:

```text
AI_CHAT
AI_ADMINISTRATIVE_ACTION_APPROVE
ASSOCIATION_READ
MEMBER_READ
PERSONAL_PROFILE_READ
PERSONAL_STATISTICS_READ
PERSONAL_CONTRIBUTION_READ
CONTRIBUTION_READ
UNPAID_MEMBER_READ
PROJECT_READ
PROJECT_EXPENSE_READ
ASSOCIATION_STATISTICS_READ
ASSOCIATION_ANALYSIS
ASSOCIATION_FINANCIAL_READ
GENERAL_REMINDER_SEND
PAYMENT_REMINDER_SEND
```

Administrative operations remain restricted to authorized association contexts.

These permissions supplement existing V2 business permissions and must not replace unrelated role grants.

### SUPER_ADMIN Authorization

SUPER_ADMIN retains platform-level authorization according to the existing security architecture.

AI conversation ownership, execution context and confirmation lifecycle requirements must still be respected.

### Permission Integration

AI permissions are not automatically granted to existing production roles.

Database permission constraints and role assignments must be prepared, reviewed and validated before deployment.

Never apply test permission changes directly to production without a reviewed migration.

## 10. Automated Backend Validation

Stop any running backend instance before performing a clean build.

Verify the Java and Maven versions:

```bash
java -version
mvn -version
```

Execute the complete verification lifecycle:

```bash
mvn clean verify
```

The standard verification process must not require access to production infrastructure.

### Test Reports

Surefire reports:

```text
target/surefire-reports/
```

JaCoCo coverage report:

```text
target/site/jacoco/index.html
```

### Full Application Context Test

The full application context test is explicitly opt-in.

Environment variable:

```dotenv
RUN_EXTERNAL_CONTEXT_TEST=true
```

Enable this test only when using:

- An isolated database
- An isolated identity provider
- Controlled AI provider configuration
- A mock email provider
- Appropriate test credentials

Leave this variable unset during normal Maven verification and standard CI execution.

### Latest Local Validation

The latest successful Maven verification before the POTTAL_AI branding changes reported:

| Metric | Result |
|--------|--------|
| Tests discovered | 30 |
| Tests passed | 29 |
| Tests skipped | 1 |
| Failures | 0 |
| Errors | 0 |
| Maven build | SUCCESS |

The skipped test is the opt-in full application context test.

A final Maven verification is required after completing the branding changes.

### Coverage Limitations

JaCoCo reporting is configured.

No mandatory coverage threshold is currently enforced.

Additional tests are required before considering the backend comprehensively validated.

## 11. Local Backend Startup

Before starting the application:

- Verify the effective database URL.
- Verify the Keycloak configuration.
- Verify AI provider credentials.
- Verify the email provider configuration.
- Keep sensitive AI actions disabled unless required by a controlled test.

Start the backend:

```bash
mvn spring-boot:run
```

Alternatively, after a successful build:

```bash
java -jar target/pottal-ai-api-3.0.0-SNAPSHOT.jar
```

Default backend URL:

```text
http://localhost:8082
```

Swagger UI:

```text
http://localhost:8082/swagger-ui.html
```

OpenAPI specification:

```text
http://localhost:8082/api-docs
```

Verify that Swagger displays:

```text
POTTAL_AI API
```

Verify that JWT bearer authentication remains available.

## 12. AI Chat Integration

AI chat endpoint:

```http
POST /v1/associations/{associationId}/ai/chat
```

Required headers:

```http
Authorization: Bearer <access_token>
Content-Type: application/json
```

Example request:

```json
{
  "message": "Analyse mes cotisations personnelles pour l'année 2026."
}
```

The backend must:

1. Authenticate the user.
2. Validate association access.
3. Validate AI_CHAT permission.
4. Resolve or create the conversation.
5. Persist the user message.
6. Load the authorized conversation context.
7. Select an available AI provider.
8. Expose authorized tools.
9. Execute authorized operations.
10. Persist the assistant response.
11. Return the conversation and execution information.

The AI agent must never bypass backend authorization.

## 13. Conversation Management Integration

The frontend must support:

- Creating conversations
- Listing conversations
- Loading conversation messages
- Renaming conversations
- Archiving conversations
- Restoring conversations
- Continuing existing conversations

All conversation operations must remain scoped to the authenticated user and the current association.

The frontend must not expose conversations belonging to another user or association.

## 14. Human Confirmation Workflow

Sensitive AI operations use a persistent confirmation lifecycle.

```text
User Request
     |
Action Preparation
     |
Authorization Validation
     |
PENDING
     |
     +------------------------+
     |                        |
  APPROVED                 REJECTED
     |                        |
Authorization Recheck      No Execution
     |
Tool Execution
     |
Execution Result
```

Additional confirmation states include:

- CANCELLED
- EXPIRED

The backend controls all confirmation state transitions.

The frontend must not simulate approval or infer approval from conversational messages.

### Action Decision Endpoint

```http
POST /v1/associations/{associationId}/ai/confirmations/{confirmationId}/decision
```

Example approval:

```json
{
  "approved": true,
  "reason": "Approved by the authorized user."
}
```

Example rejection:

```json
{
  "approved": false,
  "reason": "Action no longer required."
}
```

### Confirmation Requirements

The backend must validate:

- Confirmation ownership
- Association access
- Current confirmation status
- Confirmation expiration
- Action-specific permissions
- Approved action payload
- Tool execution status
- Recipient eligibility where applicable

Repeated decisions on processed confirmations must return an appropriate conflict response.

## 15. Mock Email Provider Integration

Sensitive email actions must initially be tested using a local mock provider.

The mock provider must:

- Bind only to 127.0.0.1
- Listen on port 8099
- Accept the expected email submission endpoint
- Return controlled provider responses
- Avoid sending real emails
- Avoid logging private recipient information unnecessarily

Mock provider endpoint:

```text
http://127.0.0.1:8099/v3/smtp/email
```

Temporary test configuration:

```properties
brevo.api.url=http://127.0.0.1:8099/v3/smtp/email
brevo.api.key=mock-test-key
ai.actions.enabled=true
```

Use these overrides only in a controlled development environment.

Do not commit temporary test credentials or mock provider configuration as production defaults.

## 16. General Reminder Validation

General reminders are available to authorized USER and ADMIN accounts.

Required permissions include:

```text
AI_CHAT
GENERAL_REMINDER_SEND
MEMBER_READ
```

### Test Scenario

Send the following request to the AI chat endpoint:

```text
Envoie un rappel général à tous les membres actifs
de mon association avec pour objet TEST POTTAL_AI
et pour contenu Merci de participer à notre prochaine réunion.
```

Expected behavior:

1. The agent identifies the general reminder tool.
2. The backend validates user permissions.
3. The backend resolves eligible recipients.
4. The backend prepares the action.
5. A persistent confirmation is created.
6. The confirmation status is PENDING.
7. No email submission occurs before approval.
8. The user approves the confirmation.
9. The backend revalidates permissions and recipients.
10. The mock provider receives the authorized submissions.
11. Individual delivery records are persisted.
12. The assistant reports the execution results accurately.

### Expected Pending Response

```text
Le rappel a été préparé et reste en attente de votre
confirmation. Aucun envoi n'a encore été effectué.
```

### Expected Execution Reporting

The response must distinguish:

- Targeted recipients
- Provider-accepted submissions
- Failed or rejected operations
- Uncertain operations
- Skipped operations

Provider acceptance must not be presented as confirmed inbox delivery.

## 17. Payment Reminder Validation

Payment reminders require administrative authorization.

Required permissions include:

```text
AI_CHAT
AI_ADMINISTRATIVE_ACTION_APPROVE
PAYMENT_REMINDER_SEND
UNPAID_MEMBER_READ
CONTRIBUTION_READ
MEMBER_READ
```

Example request:

```text
Prépare un rappel de paiement pour les membres
ayant des cotisations en retard en 2026.
```

Expected behavior:

- Validate the requested contribution period.
- Identify eligible overdue members.
- Prepare the reminder subject and content.
- Create a pending confirmation.
- Prevent execution before approval.
- Revalidate administrative authorization.
- Revalidate approved recipients.
- Execute only after official approval.

A standard USER must not be authorized to prepare or execute targeted payment reminders.

The general reminder tool must not be used to bypass payment reminder authorization.

## 18. Duplicate Execution Validation

After successfully approving a confirmation, submit the same decision again.

Expected HTTP response:

```http
409 Conflict
```

Example response:

```json
{
  "code": 409,
  "message": "Confirmation is no longer pending",
  "errors": null
}
```

Verify that:

- The confirmation is not processed again.
- The original execution is not repeated.
- No additional reminder delivery records are created.
- No additional provider submissions occur.

The database and mock provider logs must both be inspected.

## 19. Reminder Delivery Tracking

Reminder delivery records provide individual recipient execution tracking.

Supported delivery statuses:

| Status | Description |
|--------|-------------|
| PROCESSING | Delivery reservation created |
| ACCEPTED | Submission accepted by the provider |
| REJECTED | Submission rejected or prevented |
| UNKNOWN | Final delivery outcome could not be established |

Example database verification:

```sql
SELECT
    member_id,
    status,
    provider_http_status,
    email_id
FROM ai_reminder_deliveries
WHERE tool_execution_id = :execution_id
ORDER BY member_id;
```

Replace the execution ID placeholder with the actual test execution ID.

Verify duplicate records:

```sql
SELECT
    tool_execution_id,
    member_id,
    COUNT(*) AS delivery_count
FROM ai_reminder_deliveries
GROUP BY tool_execution_id, member_id
HAVING COUNT(*) > 1;
```

Expected result:

```text
No duplicate delivery records.
```

Persistent delivery reservations and deterministic idempotency keys reduce duplicate execution risks.

They do not establish an unconditional exactly-once delivery guarantee across external systems.

Uncertain or interrupted operations require controlled reconciliation.

## 20. Confirmation Payload Confidentiality

Public confirmation payloads must not expose internal approved recipient email addresses.

The public payload may contain:

- Reminder subject
- Reminder content
- Contribution period where applicable
- Recipient count

The internal payload retains the information required for execution validation.

The backend must compare approved internal payloads with internal execution arguments.

Redacted public payloads must not be used for internal execution authorization comparisons.

MapStruct payload transformation must apply only to the intended payload field.

Action names, descriptions and decision reasons must remain intact.

## 21. Financial Analysis Validation

Financial AI responses must preserve the currency of every monetary amount.

Example request:

```text
Analyse mes cotisations personnelles du 1er janvier 2026
au 31 décembre 2026. Présente les montants attendus,
payés, impayés, en retard et les pénalités pour chaque devise.
```

Verify that the response:

- Separates monetary amounts by currency.
- Distinguishes expected and paid amounts.
- Distinguishes unpaid and overdue contributions.
- Reports penalties separately.
- Avoids unsupported currency conversions.
- Avoids aggregating different currencies.
- Avoids unsupported penalty explanations.
- Avoids unsupported claims about penalty cancellation.
- Distinguishes remaining project budgets from available cash.
- Avoids unsupported financial risk thresholds.

AI-generated financial recommendations must be based on verified business information.

## 22. Security Validation Matrix

| Scenario | Expected Result |
|----------|-----------------|
| Unauthenticated AI request | HTTP 401 |
| Unauthorized association access | HTTP 403 |
| Missing AI_CHAT permission | HTTP 403 |
| USER personal financial analysis | Authorized |
| USER member directory access | Authorized when permitted |
| USER restricted financial analysis | Denied |
| USER general reminder preparation | Authorized when permitted |
| USER payment reminder preparation | Denied |
| ADMIN financial analysis | Authorized when permitted |
| ADMIN payment reminder preparation | Authorized when permitted |
| Foreign conversation access | Denied |
| Foreign confirmation access | Denied |
| Expired confirmation execution | Prevented |
| Rejected confirmation execution | Prevented |
| Duplicate confirmation decision | HTTP 409 |
| Sensitive action before approval | Prevented |

For unauthorized AI tool requests submitted through the chat endpoint, the expected result may be a successful HTTP chat response containing a refusal.

The important requirement is that restricted information is not disclosed and unauthorized tools are not executed.

Direct API authorization failures must return the appropriate HTTP error.

## 23. Integration Validation Status

The following scenarios were successfully exercised before the branding changes:

- AI conversation creation
- Personal financial analysis
- Association financial analysis
- Multi-currency financial reporting
- USER-level authorization
- ADMIN-level authorization
- Cross-association access denial
- Unauthorized financial access denial
- General reminder preparation
- Payment reminder preparation
- Confirmation approval
- Confirmation cancellation
- Duplicate confirmation rejection
- Simulated general reminder execution
- Simulated payment reminder execution
- Individual reminder delivery tracking
- Email provider acceptance reporting

These validations were performed in a development environment.

Email execution tests used a mock Brevo provider.

No actual recipient inbox delivery was established.

Additional regression testing remains necessary after the final branding and frontend integration changes.

## 24. Continuous Integration

GitHub Actions is configured to perform automated backend verification.

The workflow is intended to:

1. Check out the repository.
2. Configure Java 17.
3. Configure Maven dependency caching.
4. Compile the application.
5. Execute automated tests.
6. Run Maven verification.
7. Generate JaCoCo coverage reports.

Standard CI must not depend on production database credentials.

The full application context test must remain disabled during standard CI execution.

Remote V3 workflow execution must be validated before release.

Before pushing V3, review:

- Workflow branch triggers
- Deployment integrations
- Repository secrets
- Environment protection rules
- Production deployment restrictions

A push to V3 must not unintentionally deploy changes to the existing V2 production environment.

## 25. Docker Integration

Build the backend image after validating the Dockerfile:

```bash
docker build -t pottal-ai-api:3.0.0 .
```

Run the image with an isolated development configuration:

```bash
docker run --rm \
  --name pottal-ai-api \
  --env-file .env \
  -p 8082:8082 \
  pottal-ai-api:3.0.0
```

Verify:

- Java runtime compatibility
- Maven artifact naming
- Application startup
- Environment variable loading
- Database connectivity
- Keycloak connectivity
- API accessibility
- Swagger accessibility

Do not include local secrets or uploaded documents in the Docker image.

Docker compatibility must be revalidated after the Maven artifact renaming.

## 26. Frontend Integration

The React frontend will integrate the POTTAL_AI backend through the existing authenticated REST API architecture.

Required frontend modules include:

- AI chat interface
- Conversation sidebar
- Conversation history
- Conversation renaming
- Conversation archiving
- Conversation restoration
- Message rendering
- Loading indicators
- Error handling
- Pending action confirmations
- Approval and rejection controls
- Tool execution status
- Reminder execution summaries

The frontend must:

- Reuse the existing Keycloak authentication flow.
- Include valid access tokens in API requests.
- Preserve the current association context.
- Handle expired authentication tokens.
- Respect backend authorization.
- Avoid exposing unauthorized administrative controls.
- Avoid displaying internal tool arguments unnecessarily.
- Distinguish pending actions from completed actions.
- Prevent repeated confirmation submissions.
- Display partial and uncertain execution results accurately.

Frontend permission checks improve the user experience but do not replace backend security.

The frontend must never execute sensitive actions directly without the backend confirmation workflow.

## 27. Staging Deployment

V3 must be deployed to an isolated staging environment before production release.

Recommended staging components:

| Component | Environment |
|-----------|-------------|
| Backend | Dedicated staging service |
| Frontend | Dedicated preview or staging deployment |
| Database | Dedicated PostgreSQL or Neon branch |
| Identity Provider | Isolated Keycloak configuration |
| Email Provider | Mock or controlled test provider |
| AI Provider | Dedicated development credentials |

Staging must not modify V2 production data.

Before staging deployment:

- Validate database migrations.
- Validate role and permission assignments.
- Validate environment variables.
- Validate CORS configuration.
- Validate authentication.
- Validate AI provider connectivity.
- Validate action confirmation workflows.
- Validate Docker compatibility.
- Validate CI workflow execution.
- Validate frontend and backend integration.

## 28. Production Readiness Checklist

### Backend

- [x] AI agent architecture implemented
- [x] Persistent conversation management implemented
- [x] AI tool registration implemented
- [x] Business service integration implemented
- [x] Association-scoped authorization implemented
- [x] Human confirmation workflow implemented
- [x] Reminder delivery tracking implemented
- [x] Duplicate confirmation protection implemented
- [x] Public confirmation payload redaction implemented
- [x] Automated backend tests added
- [x] JaCoCo reporting configured
- [x] Local Maven verification completed before branding
- [ ] Final branding validation
- [ ] Complete V2 regression testing
- [ ] PostgreSQL integration testing
- [ ] Concurrent execution testing
- [ ] Extended automated test coverage
- [ ] Database migration validation

### Artificial Intelligence

- [x] Groq integration validated
- [x] Authorized tool execution validated
- [x] General reminder preparation validated
- [x] Payment reminder preparation validated
- [x] Simulated email execution validated
- [ ] OpenAI integration validation
- [ ] Anthropic integration validation
- [ ] Automatic provider fallback validation
- [ ] Provider timeout and failure testing
- [ ] AI response quality evaluation
- [ ] AI performance and load testing
- [ ] AI usage and cost monitoring

### Frontend

- [ ] POTTAL_AI branding
- [ ] AI chat interface
- [ ] Conversation management
- [ ] Confirmation interface
- [ ] Tool execution feedback
- [ ] Permission-aware interface
- [ ] Responsive design validation
- [ ] Frontend automated testing
- [ ] End-to-end testing

### Infrastructure

- [x] GitHub Actions workflow configured
- [ ] Remote V3 CI validation
- [ ] Docker build validation
- [ ] Isolated staging deployment
- [ ] Production configuration review
- [ ] Monitoring and observability
- [ ] Database backup validation
- [ ] Recovery procedure validation
- [ ] Production email delivery validation
- [ ] Production release approval

## 29. Known Limitations

The current implementation is not yet production-certified.

The following limitations remain:

- Mocked persistence tests do not establish transactional correctness.
- Standalone MVC tests do not validate the complete Spring Security filter chain.
- PostgreSQL concurrency behavior requires dedicated integration testing.
- Database migrations require production preparation.
- General reminder content restrictions are not a complete content moderation mechanism.
- Prompt instructions cannot guarantee perfect AI response accuracy.
- External email provider acceptance does not prove actual recipient delivery.
- Persistent delivery reservations do not guarantee exactly-once external delivery.
- Uncertain delivery outcomes require reconciliation procedures.
- OpenAI and Anthropic integrations require independent validation.
- Automatic provider fallback remains disabled.
- Automated test coverage requires further improvement.
- Production-scale performance has not been established.
- Frontend integration remains pending.

## 30. Final Backend Verification

After completing the POTTAL_AI branding changes:

1. Stop the running backend.
2. Verify the active Git branch.
3. Verify sensitive file exclusions.
4. Review the complete Git diff.
5. Execute Maven verification.
6. Review Surefire test reports.
7. Review JaCoCo coverage reports.
8. Verify the generated executable JAR.
9. Start the backend against the isolated development database.
10. Verify Swagger branding and JWT authentication.
11. Verify the Pottal AI assistant identity.
12. Verify existing authorization behavior.
13. Stop the development backend and mock provider.
14. Review the final changes.
15. Create a local Git commit.

Final verification command:

```bash
mvn clean verify
```

Expected Maven artifact:

```text
target/pottal-ai-api-3.0.0-SNAPSHOT.jar
```

Do not push the V3 branch until deployment triggers have been reviewed.

## 31. Release Strategy

The recommended release sequence is:

```text
Backend Development
        |
Backend Validation
        |
POTTAL_AI Branding
        |
Local Git Commit
        |
React Frontend Integration
        |
End-to-End Validation
        |
Remote CI Validation
        |
Isolated Staging Deployment
        |
Security and Performance Validation
        |
Production Release Approval
        |
Controlled Production Deployment
```

V2 must remain operational until V3 is ready for a controlled production transition.

Sensitive AI actions must remain disabled by default until the production environment has been reviewed and approved.

## Maintainer

Alassane Diallo

POTTAL_AI — L'intelligence au service du collectif.