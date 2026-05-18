<!--
Sync Impact Report
Version change: template -> 1.0.0
Modified principles:
- Template principle 1 -> I. Clarity and Small Units
- Template principle 2 -> II. Explicit Boundaries
- Template principle 3 -> III. Testable Behavior
- Template principle 4 -> IV. Observable Failures
- Template principle 5 -> V. Configuration and Data Integrity
Added sections:
- Technology Constraints
- Development Workflow
Removed sections:
- None
Templates requiring updates:
- Updated: .specify/templates/plan-template.md
- Updated: .specify/templates/spec-template.md
- Updated: .specify/templates/tasks-template.md
- Checked: .specify/templates/commands/*.md (directory not present)
Follow-up TODOs:
- None
-->
# Generative Chat API Constitution

## Core Principles

### I. Clarity and Small Units
Production code MUST express one clear responsibility per class, method, and package.
Controllers handle HTTP translation, services coordinate use cases, configuration wires
dependencies, exception handlers normalize failures, and RAG components own retrieval
concerns. Methods MUST stay small enough to read without hidden side effects; duplication
MUST be removed when it represents the same domain rule. Names MUST describe intent in
the language of chat completion, document ingestion, retrieval, embeddings, and sources.

Rationale: this API combines LLM calls, retrieval, storage, and HTTP concerns. Clean
separation keeps behavior reviewable and prevents integration code from becoming the
place where business rules hide.

### II. Explicit Boundaries
External boundaries MUST be isolated behind narrow interfaces or adapter classes:
LLM provider calls, LangChain4j orchestration, Ollama embeddings, PostgreSQL/pgvector,
file parsing, and HTTP contracts. Domain and service logic MUST NOT depend on request
payloads, environment lookups, static globals, or provider-specific response shapes.
Any provider-specific behavior MUST be named and contained where it can be replaced or
tested independently.

Rationale: RAG systems fail most often at integration boundaries. Explicit adapters keep
provider changes, vector-store details, and API contracts from leaking through the codebase.

### III. Testable Behavior
Every feature MUST define independently testable behavior before implementation. Changes
to chat completion, document ingestion, retrieval ranking, source attribution, error
handling, or database schema MUST include focused tests at the lowest useful level plus
integration or contract coverage for externally visible behavior. Tests MUST cover
failure modes such as unavailable providers, empty retrieval results, invalid uploads,
malformed requests, and persistence errors.

Rationale: generative output can vary, so tests must focus on deterministic contracts,
state transitions, retrieval decisions, and error handling rather than brittle text
completion snapshots.

### IV. Observable Failures
The API MUST expose useful operational signals without leaking secrets or document
contents. Errors MUST map to consistent response bodies and appropriate HTTP statuses.
Logs MUST include correlation-friendly context for provider calls, ingestion, retrieval,
and vector-store operations. Health endpoints MUST report readiness of critical runtime
dependencies at the right level of detail for local Docker Compose and production-like
deployments.

Rationale: LLM and RAG failures often occur outside application code. Operators need
clear failure location and impact without exposing API keys, prompts, or sensitive data.

### V. Configuration and Data Integrity
Runtime configuration MUST be explicit, validated, and documented for LLM providers,
embedding models, vector dimensions, retrieval limits, score thresholds, and database
connection settings. Database schema changes MUST be repeatable and compatible with
pgvector requirements. Document metadata, source attribution, embedding dimensions, and
retrieval filters MUST remain consistent from ingestion through chat response generation.

Rationale: mismatched embedding dimensions, implicit defaults, and unvalidated provider
settings create failures that are hard to diagnose after deployment.

## Technology Constraints

The project is a Java 21 REST API using Spring Boot 3, LangChain4j, PostgreSQL with
pgvector, local embeddings through Ollama, and an OpenAI-compatible external chat
provider such as Groq. New implementation work MUST follow the existing MVC-oriented
structure: controller, service, config, exception handling, persistence, and RAG
components.

New dependencies MUST have a specific purpose, be compatible with the Docker Compose
runtime, and not duplicate capabilities already available through Spring Boot,
LangChain4j, PostgreSQL, pgvector, or the Java standard library. Generated or
framework-driven code MUST still satisfy the boundary, testing, and observability
principles above.

## Development Workflow

Feature specifications MUST describe user-visible behavior, edge cases, measurable
success criteria, and any assumptions about models, embeddings, retrieval, persistence,
or provider availability. Implementation plans MUST document the real source layout,
configuration changes, testing strategy, and any justified complexity.

Tasks MUST be grouped by independently demonstrable user story. For each story, tests
for public contracts and important failure modes MUST be scheduled before implementation
tasks when behavior is externally visible or crosses a boundary. Refactoring is part of
delivery when code violates these principles; it MUST remain scoped to the feature unless
the plan explicitly justifies broader cleanup.

## Governance

This constitution supersedes conflicting project conventions, generated templates, and
ad hoc implementation preferences. Every specification, plan, task list, and code review
MUST check compliance with the core principles.

Amendments require an update to this file, a Sync Impact Report, and propagation to
affected templates or runtime guidance. Versioning follows semantic versioning:
MAJOR for removed or redefined principles that break prior governance, MINOR for new
principles or materially expanded guidance, and PATCH for clarifications that do not
change required behavior.

Compliance review is required before implementation starts and before a feature is
considered complete. Any approved violation MUST be recorded in the implementation
plan with the reason, rejected simpler alternative, expected risk, and follow-up owner.

**Version**: 1.0.0 | **Ratified**: 2026-05-18 | **Last Amended**: 2026-05-18
