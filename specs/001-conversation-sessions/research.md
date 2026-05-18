# Research: Conversation Sessions

## Decision: Preserve Existing Completion Endpoint and Add Session-Aware Fields

`POST /api/v1/chat/completions` remains the primary completion endpoint. The request
continues to accept `messages`, `options`, and `rag`, and gains an optional `sessionId`.
When `sessionId` is omitted, the API creates a new session. When supplied, the API
continues that session.

**Rationale**: The user explicitly described the current endpoint and asked that the new
functionality allow session continuation. This keeps existing clients working while
allowing clients to opt into persisted sessions.

**Alternatives considered**:

- Create a completely separate completion endpoint for sessions: rejected because it
  duplicates completion behavior and risks diverging RAG/options semantics.
- Require clients to call a session creation endpoint before completion: rejected because
  implicit first-message session creation is already a reasonable default in the spec.

## Decision: Add Explicit Session Lifecycle and History Endpoints

Add endpoints to create a session and retrieve session history. Completion can still
create sessions implicitly, but explicit creation supports clients that need an identifier
before the first message.

**Rationale**: The spec includes "Create a New Conversation Session" and "Inspect
Conversation History" as independent user stories. Explicit endpoints make these flows
testable without invoking answer generation.

**Alternatives considered**:

- Only return session IDs from completions: rejected because clients cannot create empty
  sessions or inspect metadata independently.
- Expose write endpoints for arbitrary history editing: rejected as out of scope and risky
  for context integrity.

## Decision: Persist Sessions and Messages in PostgreSQL

Store `conversation_session` and `conversation_message` in PostgreSQL. Use ordered message
rows rather than storing an entire conversation as a single JSON blob.

**Rationale**: The project already uses PostgreSQL. Row-per-message storage supports
chronological retrieval, indexing by session, failure state tracking, source attribution,
and future retention or audit behavior without introducing another data store.

**Alternatives considered**:

- In-memory sessions: rejected because sessions would disappear on restart and fail the
  persistence requirement.
- Single JSON conversation column: rejected because ordering, partial failure state, and
  response metadata become harder to query and validate.

## Decision: Track Accepted, Completed, and Failed Message States

Persist user messages when accepted. Persist assistant responses when generation succeeds.
If generation fails after accepting a user message, mark the user message or exchange as
failed so clients can see that the exchange did not complete.

**Rationale**: The spec requires enough state for clients to understand incomplete
exchanges. This also prevents failed provider calls from corrupting prior conversation
history.

**Alternatives considered**:

- Roll back the user message when generation fails: rejected because the client already
  submitted a valid message and needs clear recovery behavior.
- Persist failed assistant placeholder messages: possible, but less clean than recording
  failure state on the accepted user message unless later UX needs explicit assistant
  failure entries.

## Decision: Bound the Context Sent to Answer Generation

History retrieval returns the visible history, but answer generation uses a bounded recent
window of conversation messages. A future summarization strategy can be added without
changing the public session contract.

**Rationale**: Long sessions must not fail solely because full history is too large. A
bounded window is deterministic, simple, and compatible with current chat model gateway
usage.

**Alternatives considered**:

- Always send full history: rejected because large sessions can exceed model limits.
- Implement automatic summarization immediately: rejected as unnecessary complexity for
  the first feature slice.

## Decision: Keep RAG Attribution Attached to Assistant Responses

Store response-level metadata indicating whether retrieval was used and which sources
were returned for that assistant response.

**Rationale**: RAG can be enabled or disabled per request. Future requests in the same
session must not imply that previous sources apply to new answers.

**Alternatives considered**:

- Store sources only at session level: rejected because source attribution is specific to
  each answer.
- Recompute sources when history is requested: rejected because it can produce different
  results than the original answer.

## Decision: Use Spring MVC Validation and MockMvc-Based Contract Tests

Use request validation on DTOs and controller tests with MockMvc for endpoint contracts.
Spring Boot documentation describes MockMvc testing for MVC endpoints in a mocked servlet
environment, which fits this project's current test style.

**Rationale**: The project already uses `@WebMvcTest`, validation annotations, and
Spring Boot Test. This keeps tests fast and aligned with existing conventions.

**Alternatives considered**:

- Full server tests for every controller case: rejected as slower and unnecessary for most
  request/response contract validation.
- Manual validation in controllers: rejected because the project already uses Spring
  validation and global exception handling.
