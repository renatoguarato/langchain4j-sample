<!--
Sync Impact Report
Version change: N/A → 1.0.0
Modified principles:
- [PRINCIPLE_1_NAME] → I. Domain-Driven Simplicity
- [PRINCIPLE_2_NAME] → II. Explicit Contracts
- [PRINCIPLE_3_NAME] → III. Test-First Responsibility
- [PRINCIPLE_4_NAME] → IV. Observability and Safety
- [PRINCIPLE_5_NAME] → V. Maintainable Integration
Added sections:
- Additional Constraints
- Development Workflow
Removed sections:
- none
Templates requiring updates:
- .specify/templates/plan-template.md ✅ aligned
- .specify/templates/spec-template.md ✅ aligned
- .specify/templates/tasks-template.md ✅ aligned
Follow-up TODOs:
- none
-->

# Generative Chat API Constitution

## Core Principles

### I. Domain-Driven Simplicity
Every service, controller, and RAG component must model a single responsibility clearly. Avoid hidden side effects and work only in the project’s explicit domain of chat API, embeddings, retrieval, and prompt orchestration.

### II. Explicit Contracts
All input/output boundaries must be explicit, validated, and documented. DTOs, REST endpoints, database schemas, and RAG payloads must declare their shape clearly so behavior is predictable and refactor-safe.

### III. Test-First Responsibility
Critical behavior must be covered by automated tests before it is relied on. Unit tests verify local logic, integration tests verify cross-component flow, and contract tests verify endpoint/response consistency.

### IV. Observability and Safety
Every request path must surface enough context to debug failures without exposing secrets. Errors must be explicit, logs structured, and data retrieval decisions must be safe, auditable, and tolerant of missing or malformed inputs.

### V. Maintainable Integration
External dependencies and pipeline integration points must be isolated behind adapters and configuration. Providers, embedding clients, and persistence layers must be replaceable without changing core domain logic.

## Additional Constraints
- Must use Spring Boot conventions for dependency injection, configuration, and exception handling.
- Must keep LangChain4j/RAG logic separate from HTTP controller flow and persistence concerns.
- Must prefer immutability and stateless components where practical for request handling and retrieval.
- Must preserve database compatibility with PostgreSQL/pgvector and avoid provider-specific schema assumptions in core logic.

## Development Workflow
- All changes must be reviewed against this constitution in PR descriptions.
- New features and refactors must include a brief rationale for why they preserve clean code and single-responsibility goals.
- Refactors that cross-cut controllers, services, adapters, or persistence must be accompanied by regression tests.
- Complexity increases require explicit justification and should include a simpler alternative that was rejected.

## Governance
This constitution supersedes informal conventions for this repository. Every PR must verify compliance with the principles above. Architectural changes that affect core request handling, RAG integration, or persistence must document the impact and migration path.

- Amendments require a documented change summary and a review by the repository maintainer.
- Versioning follows semantic release intent: major for incompatible governance or principle changes, minor for new principles or workflow expansions, patch for wording and clarity refinements.
- Compliance reviews must verify that new code is testable, explicit, and isolated from unrelated concerns.

**Version**: 1.0.0 | **Ratified**: 2026-06-17 | **Last Amended**: 2026-06-17