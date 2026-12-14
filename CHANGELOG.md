# Changelog

All notable changes to POTTAL_AI are documented in this file.

The project follows Semantic Versioning.

## [3.0.0] - Unreleased

### Branding

- Introduce POTTAL_AI as the new platform identity.
- Introduce Pottal AI as the integrated intelligent assistant.
- Adopt the slogan: "L'intelligence au service du collectif."
- Rename the Maven artifact to pottal-ai-api.
- Update the Spring Boot application name to pottal-ai-api.
- Update the project version to 3.0.0-SNAPSHOT.
- Update the AI assistant identity in the system prompt.
- Update Swagger and OpenAPI documentation.
- Consolidate duplicate Swagger configurations.
- Update project documentation.

### Artificial Intelligence

- Integrate Spring AI into the existing association management platform.
- Introduce a multi-provider AI architecture.
- Add support for Groq, OpenAI and Anthropic providers.
- Introduce configurable AI model routing.
- Introduce configurable provider fallback.
- Implement AI agent orchestration.
- Implement iterative tool calling.
- Introduce a centralized AI tool registry.
- Register 23 AI business tools.
- Integrate AI tools with existing business services.
- Implement association-scoped AI execution.
- Add contextual system prompt generation.
- Add configurable conversation context limits.

### Conversation Management

- Introduce persistent AI conversations.
- Introduce persistent AI messages.
- Add conversation creation and retrieval.
- Add conversation renaming.
- Add conversation archiving and restoration.
- Add conversation history retrieval.
- Implement contextual multi-turn conversations.
- Enforce conversation ownership.
- Enforce association-level conversation isolation.
- Persist AI provider and model metadata.
- Persist token usage and response time metadata.

### AI Business Capabilities

- Add association information retrieval.
- Add member directory analysis.
- Add personal profile assistance.
- Add personal contribution analysis.
- Add association financial analysis.
- Add outstanding contribution analysis.
- Add overdue member identification.
- Add financial risk analysis.
- Add project information retrieval.
- Add project budget analysis.
- Add project expense analysis.
- Add general reminder preparation.
- Add payment reminder preparation.

### Security and Authorization

- Integrate AI authorization with Spring Security and Keycloak.
- Introduce AI-specific business permissions.
- Enforce association membership validation.
- Enforce association-level administrative authorization.
- Introduce permission-based AI tool registration.
- Filter available AI tools according to user permissions.
- Revalidate authorization before tool execution.
- Prevent unauthorized cross-association access.
- Restrict financial information according to user permissions.
- Enforce user-specific conversation ownership.
- Prevent unauthorized administrative actions.
- Check AI_CHAT permission before conversation and message persistence.
- Restrict USER access to authorized personal and association-level data.
- Preserve SUPER_ADMIN platform-level authorization.
- Keep sensitive AI action execution disabled by default.

### Human-in-the-Loop

- Introduce persistent action confirmations.
- Separate action preparation from action execution.
- Implement action approval and rejection.
- Implement action cancellation.
- Implement confirmation expiration.
- Add confirmation ownership validation.
- Validate approved action payloads before execution.
- Revalidate permissions before executing approved actions.
- Prevent repeated execution of processed confirmations.
- Prevent execution of rejected, cancelled or expired actions.
- Add dedicated REST endpoints for action confirmations.
- Prevent conversational responses from replacing official approval.

### Tool Execution Tracking

- Introduce persistent AI tool execution records.
- Track tool execution lifecycle and status.
- Persist tool arguments and execution results.
- Track execution start and completion timestamps.
- Track execution duration.
- Introduce execution conflict handling.
- Add scoped tool execution retrieval endpoints.
- Improve traceability of AI administrative operations.

### General Reminder Authorization

- Allow authorized association members to prepare general reminders.
- Require GENERAL_REMINDER_SEND and MEMBER_READ permissions.
- Restrict general reminders to collective association activities.
- Preserve administrator scope for payment reminders.
- Prevent general reminders from being used for targeted debt collection.
- Enforce action-specific authorization during confirmation and execution.
- Validate recipient eligibility before preparing reminders.
- Revalidate approved recipients before execution.
- Preserve explicitly provided email subjects and content.

### Reminder Delivery Reliability

- Introduce persistent reminder delivery records.
- Introduce individual recipient delivery tracking.
- Introduce deterministic idempotency keys.
- Reserve reminder deliveries before external provider submission.
- Prevent duplicate delivery execution for the same action and recipient.
- Track external email provider responses.
- Distinguish accepted, rejected and uncertain delivery outcomes.
- Preserve provider message identifiers when available.
- Handle interrupted and uncertain delivery operations.
- Prevent automatic retries of uncertain sensitive actions.
- Distinguish provider acceptance from actual inbox delivery.
- Preserve compatibility with existing email services.

### Financial Analysis

- Preserve monetary amounts in their original currencies.
- Prevent unsupported aggregation across different currencies.
- Distinguish expected contributions from actual payments.
- Distinguish payment completion rates from collection rates.
- Distinguish unpaid contributions from overdue contributions.
- Distinguish remaining project budgets from available cash.
- Prevent unsupported financial risk thresholds.
- Prevent unsupported assumptions about financial penalties.
- Prevent unsupported claims about penalty cancellation.
- Improve reporting of incomplete financial information.

### AI Prompt Improvements

- Strengthen authorization and association isolation instructions.
- Prevent unauthorized tool usage and authorization workarounds.
- Prevent fabricated business data and execution results.
- Improve sensitive action preparation instructions.
- Improve human confirmation instructions.
- Prevent disclosure of private recipient email addresses.
- Prevent unsupported claims about email delivery.
- Improve partial execution result reporting.
- Improve multi-currency financial reporting.
- Prevent invented application pages, dashboards and interfaces.
- Prevent unsupported promises of future or scheduled actions.
- Improve communication of authorization limitations.
- Preserve professional and context-aware responses.

### Fixed

- Fix MapStruct confirmation payload mapping.
- Restrict public payload transformation to the confirmation payload field.
- Preserve confirmation action names, descriptions and decision reasons.
- Prevent internal recipient information from being exposed in public confirmation payloads.
- Fix approved reminder recipient comparison across numeric JSON representations.
- Fix reminder authorization validation against internal confirmation payloads.
- Prevent comparisons between redacted public payloads and internal execution arguments.
- Fix reminder execution authorization for permitted USER operations.
- Map already-processed confirmation and execution conflicts to HTTP 409.
- Improve AI provider exception handling.
- Replace temporary exception stack traces with controlled diagnostic logging.
- Remove temporary reminder authorization diagnostic details.
- Correct Maven parent relative path configuration.

### API Documentation

- Update OpenAPI metadata for POTTAL_AI.
- Preserve JWT bearer authentication in Swagger.
- Document AI chat endpoints.
- Document conversation management endpoints.
- Document action confirmation endpoints.
- Document tool execution retrieval endpoints.
- Preserve existing REST API endpoint paths.

### Testing

- Add automated AI module unit tests.
- Add AI controller tests using standalone MVC.
- Add AI authorization tests.
- Add conversation memory tests.
- Add system prompt tests.
- Add AI provider registry tests.
- Add AI tool registry tests.
- Add reminder tool tests.
- Add action confirmation service tests.
- Add confirmation payload mapper regression tests.
- Add AI chat service tests.
- Add reminder delivery service tests.
- Add local HTTP simulation tests for Brevo.
- Preserve the full application context test as explicit opt-in.
- Avoid external service connections during standard Maven verification.
- Integrate JaCoCo code coverage reporting.

### Continuous Integration

- Configure GitHub Actions for backend validation.
- Enable automated tests in the CI workflow.
- Configure Java 17 and Maven.
- Execute Maven verification in CI.
- Generate JaCoCo coverage reports.
- Remove configuration generation from database secrets in CI.
- Prepare CI validation for main and v3 branches.

Remote V3 workflow execution remains pending.

### Configuration

- Externalize sensitive credentials through environment variables.
- Preserve existing Keycloak realm and client identifiers.
- Preserve the existing Java package namespace.
- Preserve existing database table names.
- Preserve existing REST API paths.
- Preserve existing reminder idempotency key namespace.
- Configure Groq as the default AI provider.
- Keep OpenAI and Anthropic disabled by default.
- Keep automatic provider fallback disabled by default.
- Keep sensitive AI actions disabled by default.
- Exclude local environment files and uploaded documents from version control.

### Documentation

- Update README.md for POTTAL_AI.
- Document the AI agent architecture.
- Document supported AI providers.
- Document conversation memory and tool calling.
- Document AI authorization and human confirmation.
- Document reminder delivery reliability.
- Document development environment configuration.
- Document AI API endpoints.
- Document testing and validation results.
- Distinguish the V2 production environment from V3 development.
- Update the project roadmap.

### Validation

The latest successful local Maven verification before the branding changes reported:

| Metric | Result |
|--------|--------|
| Tests discovered | 30 |
| Tests passed | 29 |
| Tests skipped | 1 |
| Failures | 0 |
| Errors | 0 |
| Maven build | SUCCESS |

The full application context test remains opt-in.

### Manual Integration Validation

The following scenarios were validated in a development environment:

- AI conversation creation.
- Personal contribution analysis.
- Association financial analysis.
- Multi-currency financial reporting.
- USER-level AI authorization.
- ADMIN-level AI authorization.
- Unauthorized financial access denial.
- Cross-association access denial.
- General reminder preparation.
- Payment reminder preparation.
- Action approval.
- Action cancellation.
- Duplicate confirmation rejection with HTTP 409.
- Simulated general reminder execution.
- Simulated payment reminder execution.
- Individual reminder delivery tracking.
- Email provider acceptance reporting.

Email execution tests were performed using a mock Brevo provider.

No real email delivery was validated during these simulated execution tests.

### Pending Validation

- Final Maven verification after branding changes.
- Swagger configuration validation at application startup.
- Docker build compatibility with the renamed Maven artifact.
- Remote GitHub Actions execution.
- OpenAI provider integration testing.
- Anthropic provider integration testing.
- Automatic provider fallback testing.
- Production email delivery validation.
- Extended automated test coverage.
- Performance and load testing.
- Database migration validation.
- React AI interface integration.
- End-to-end application validation.
- Isolated staging deployment.
- Production release validation.

### Compatibility

The V3 development branch preserves existing application infrastructure identifiers.

The commercial renaming does not require immediate changes to:

- The GitHub repository name.
- The Java package namespace.
- The Keycloak realm.
- The Keycloak client identifier.
- Existing database table names.
- Existing REST API endpoint paths.
- Existing production URLs.
- Existing reminder idempotency keys.

V2 remains the production version.

V3 must complete staging and integration validation before production deployment.

## [2.0.0] - Production

### Identity and Security

- Integrate Keycloak as the centralized identity provider.
- Introduce OAuth2 Resource Server authentication.
- Introduce OpenID Connect authentication.
- Validate JWT access tokens through Spring Security.
- Introduce centralized user identity management.
- Support USER, ADMIN and SUPER_ADMIN roles.
- Improve association-level authorization.
- Introduce association-specific role and permission management.

### Infrastructure

- Deploy the backend to Render.
- Deploy the React frontend to Vercel.
- Use Neon-hosted PostgreSQL.
- Integrate Brevo for email communication.
- Preserve Swagger and OpenAPI documentation.

## [1.0.0] - Initial Release

### Core Platform

- Introduce the association management REST API.
- Implement association management.
- Implement member management.
- Implement membership history.
- Implement contribution management.
- Implement payment tracking.
- Implement executive committee management.
- Implement project management.
- Implement project expense management.
- Implement project partner management.
- Implement document management.
- Implement event and activity management.
- Implement email communication.
- Implement notification management.
- Implement dashboard and reporting capabilities.

### Technical Foundation

- Introduce Java and Spring Boot.
- Integrate PostgreSQL.
- Introduce Spring Data JPA and Hibernate.
- Introduce Spring Security and JWT authentication.
- Implement role-based access control.
- Introduce DTO-based API communication.
- Integrate MapStruct.
- Integrate QueryDSL.
- Integrate Lombok.
- Introduce centralized exception handling.
- Introduce Swagger and OpenAPI documentation.
- Introduce Maven build configuration.
- Introduce Docker support.

## Historical Development Notes

The initial V3 hardening baseline was delivered after static source review and Maven XML validation.

Automated compilation and test execution were initially unavailable because the Maven wrapper download failed in the delivery environment.

Subsequent local Maven verification successfully validated the backend before the POTTAL_AI branding changes.

## Versioning

- MAJOR: Significant architectural or platform changes.
- MINOR: Backward-compatible features and improvements.
- PATCH: Backward-compatible bug fixes and security corrections.

## Maintainer

Alassane Diallo

POTTAL_AI — L'intelligence au service du collectif.