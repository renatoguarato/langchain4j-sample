# Implementation Plan: Conversation Sessions

**Branch**: `002-conversation-sessions` | **Date**: 2026-05-18 | **Spec**: [spec.md](./spec.md)
**Input**: Feature specification from `/specs/001-conversation-sessions/spec.md`

## Summary

Add reusable chat sessions to the existing chat API. `POST /api/v1/chat/completions`
will continue to accept the current single-turn request shape, and will also accept an
optional session identifier. If no session identifier is supplied, a new session is
created and returned. If an existing identifier is supplied, the API loads prior session
messages, appends the new user message, generates an answer with the accumulated
conversation context plus optional RAG context, persists the assistant response, and
returns session metadata.

The plan keeps session state in PostgreSQL, adds small persistence/service components for
conversation sessions and messages, exposes explicit session lifecycle/history endpoints,
and updates controller/service tests around validation, isolation, persistence, and
failure behavior.

## Technical Context

**Language/Version**: Java 21  
**Primary Dependencies**: Spring Boot 3.5.3, Spring MVC, Spring Validation, Spring JDBC,
LangChain4j 1.11.0, PostgreSQL JDBC, existing OpenAI-compatible chat gateway  
**Storage**: PostgreSQL; add conversation tables beside existing `knowledge_document`
and `knowledge_chunk`; no new database technology  
**Testing**: JUnit 5, Spring Boot Test, MockMvc/WebMvcTest for controller contracts,
Mockito/service tests, JDBC-focused integration tests where persistence behavior is
touched  
**Target Platform**: Docker Compose local stack and Linux-compatible container runtime  
**Project Type**: Single Spring Boot REST API  
**Performance Goals**: A session with up to 100 visible messages can be retrieved in
chronological order; continuation requests use a bounded message window so long sessions
do not fail solely due to history size  
**Constraints**: Preserve current `POST /api/v1/chat/completions` callers; do not expose
secrets, hidden prompts, or private document contents in history; maintain RAG source
attribution per assistant response  
**Scale/Scope**: Conversation sessions, session messages, completion continuation,
history retrieval, and not-found/validation behavior for session identifiers

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

- **Clarity and Small Units**: PASS. Boundaries are explicit:
  `ChatController` remains HTTP translation; `DefaultChatService` orchestrates chat
  generation; new conversation service/repository components own session and message
  persistence; existing RAG components stay focused on retrieval.
- **Explicit Boundaries**: PASS. Chat model, RAG retrieval, and session persistence stay
  behind service/repository interfaces. Provider-specific response shapes remain inside
  the chat gateway and response mapping.
- **Testable Behavior**: PASS. Plan requires controller contract tests, service tests for
  context assembly/isolation/failure handling, and persistence tests for ordering and
  not-found behavior.
- **Observable Failures**: PASS. Existing global exception handling is extended for
  malformed/unknown sessions and failed assistant generation without logging message
  bodies or secrets.
- **Configuration and Data Integrity**: PASS. New session tables preserve message order,
  message completion state, response-level RAG attribution, and bounded context selection.

Post-design re-check: PASS. `research.md`, `data-model.md`, `contracts/chat-sessions.openapi.yaml`,
and `quickstart.md` keep these boundaries and add no constitution violations.

## Project Structure

### Documentation (this feature)

```text
specs/001-conversation-sessions/
├── plan.md
├── research.md
├── data-model.md
├── quickstart.md
├── contracts/
│   └── chat-sessions.openapi.yaml
└── checklists/
    └── requirements.md
```

### Source Code (repository root)

```text
src/main/java/com/example/generativechat/
├── controller/
│   └── ChatController.java
├── dto/
│   ├── ChatCompletionRequest.java
│   ├── ChatCompletionResponse.java
│   ├── ChatSessionCreateResponse.java
│   ├── ChatSessionHistoryResponse.java
│   ├── ChatSessionMessageResponse.java
│   └── ChatSessionResponse.java
├── exception/
│   ├── GlobalExceptionHandler.java
│   └── ResourceNotFoundException.java
├── mapper/
│   └── ChatMessageMapper.java
├── persistence/
│   ├── ConversationMessageRepository.java
│   ├── ConversationSessionRepository.java
│   ├── JdbcConversationMessageRepository.java
│   └── JdbcConversationSessionRepository.java
├── rag/
│   └── existing RAG components
└── service/
    ├── ChatService.java
    ├── ConversationContextService.java
    ├── ConversationSessionService.java
    └── DefaultChatService.java

src/main/resources/
└── schema.sql

src/test/java/com/example/generativechat/
├── controller/
│   └── ChatControllerTest.java
├── persistence/
│   └── ConversationRepositoryTest.java
└── service/
    ├── ConversationContextServiceTest.java
    └── DefaultChatServiceTest.java
```

**Structure Decision**: Keep the existing single-project MVC structure. Add a
`persistence` package for JDBC repositories because session state is database-backed and
does not belong in controllers, DTOs, RAG components, or chat model gateway code.

## Complexity Tracking

No constitution violations.
