---
description: "Task list for conversation sessions implementation"
---

# Tasks: Conversation Sessions

**Input**: Design documents from `/specs/001-conversation-sessions/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/chat-sessions.openapi.yaml, quickstart.md

**Tests**: Required for this feature because it changes externally visible API behavior, persistence, message isolation, failure handling, and session history contracts.

**Organization**: Tasks are grouped by user story to enable independent implementation and testing of each story.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: Which user story this task belongs to (US1, US2, US3)
- Include exact file paths in descriptions

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Establish shared DTO/domain/persistence scaffolding used by all stories.

- [x] T001 Update conversation schema tables and indexes in `src/main/resources/schema.sql`
- [x] T002 [P] Create conversation session domain record in `src/main/java/com/example/generativechat/persistence/ConversationSessionRecord.java`
- [x] T003 [P] Create conversation message domain record in `src/main/java/com/example/generativechat/persistence/ConversationMessageRecord.java`
- [x] T004 [P] Create assistant response metadata record in `src/main/java/com/example/generativechat/persistence/AssistantResponseMetadataRecord.java`
- [x] T005 [P] Create conversation status enum in `src/main/java/com/example/generativechat/persistence/ConversationSessionStatus.java`
- [x] T006 [P] Create conversation message status enum in `src/main/java/com/example/generativechat/persistence/ConversationMessageStatus.java`
- [x] T007 [P] Create chat session DTOs in `src/main/java/com/example/generativechat/dto/ChatSessionResponse.java`
- [x] T008 [P] Create chat session create request DTO in `src/main/java/com/example/generativechat/dto/CreateChatSessionRequest.java`
- [x] T009 [P] Create chat session history DTOs in `src/main/java/com/example/generativechat/dto/ChatSessionHistoryResponse.java`
- [x] T010 [P] Create chat session message DTO in `src/main/java/com/example/generativechat/dto/ChatSessionMessageResponse.java`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Implement repository and service boundaries required before any user story can work.

**CRITICAL**: No user story work can begin until this phase is complete.

- [x] T011 Create session repository interface in `src/main/java/com/example/generativechat/persistence/ConversationSessionRepository.java`
- [x] T012 Create message repository interface in `src/main/java/com/example/generativechat/persistence/ConversationMessageRepository.java`
- [x] T013 Implement JDBC session repository in `src/main/java/com/example/generativechat/persistence/JdbcConversationSessionRepository.java`
- [x] T014 Implement JDBC message repository in `src/main/java/com/example/generativechat/persistence/JdbcConversationMessageRepository.java`
- [x] T015 Add repository persistence tests for create/find/update/order behavior in `src/test/java/com/example/generativechat/persistence/ConversationRepositoryTest.java`
- [x] T016 Create session mapping component in `src/main/java/com/example/generativechat/mapper/ConversationSessionMapper.java`
- [x] T017 Create conversation session service interface in `src/main/java/com/example/generativechat/service/ConversationSessionService.java`
- [x] T018 Implement base session service methods in `src/main/java/com/example/generativechat/service/DefaultConversationSessionService.java`
- [x] T019 Create conversation context service in `src/main/java/com/example/generativechat/service/ConversationContextService.java`
- [x] T020 Add context window unit tests in `src/test/java/com/example/generativechat/service/ConversationContextServiceTest.java`
- [x] T021 Extend global exception handling for invalid UUID and session validation failures in `src/main/java/com/example/generativechat/exception/GlobalExceptionHandler.java`

**Checkpoint**: Persistence, mapping, validation, and context selection boundaries are ready.

---

## Phase 3: User Story 1 - Continue an Existing Conversation (Priority: P1)

**Goal**: A caller can pass a session identifier to `POST /api/v1/chat/completions` and receive an answer generated with the relevant prior messages from that same session.

**Independent Test**: Create a session with prior messages through repositories/services, send a follow-up completion using that session identifier, and verify the chat gateway receives only that session's prior messages plus the new message.

### Tests for User Story 1

- [x] T022 [P] [US1] Add controller contract test for completion with `sessionId` in `src/test/java/com/example/generativechat/controller/ChatControllerTest.java`
- [x] T023 [P] [US1] Add service test for continuing with prior session context in `src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java`
- [x] T024 [P] [US1] Add service test for session isolation across two sessions in `src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java`
- [x] T025 [P] [US1] Add service test for failed assistant generation marking accepted user message failed in `src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java`

### Implementation for User Story 1

- [x] T026 [US1] Add optional `sessionId` field to `src/main/java/com/example/generativechat/dto/ChatCompletionRequest.java`
- [x] T027 [US1] Add `session` metadata field to `src/main/java/com/example/generativechat/dto/ChatCompletionResponse.java`
- [x] T028 [US1] Extend `ChatService.generate` flow to resolve existing sessions in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [x] T029 [US1] Persist accepted user messages before generation in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [x] T030 [US1] Build model input from bounded session context plus current request messages in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [x] T031 [US1] Persist assistant response metadata and sources after successful generation in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [x] T032 [US1] Mark accepted user message failed when provider generation fails in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [x] T033 [US1] Ensure RAG retrieval still uses the latest current user message in `src/main/java/com/example/generativechat/service/DefaultChatService.java`

**Checkpoint**: Existing session continuation works and remains isolated from other sessions.

---

## Phase 4: User Story 2 - Create a New Conversation Session (Priority: P2)

**Goal**: A caller can create a session explicitly, or start one implicitly by calling completions without a `sessionId`.

**Independent Test**: Call the explicit create-session endpoint and call completions without `sessionId`; both flows return reusable session metadata and allow a later completion to reuse the same identifier.

### Tests for User Story 2

- [x] T034 [P] [US2] Add controller contract test for `POST /api/v1/chat/sessions` returning 201 in `src/test/java/com/example/generativechat/controller/ChatControllerTest.java`
- [x] T035 [P] [US2] Add controller contract test for implicit session creation through completions in `src/test/java/com/example/generativechat/controller/ChatControllerTest.java`
- [x] T036 [P] [US2] Add service test for explicit empty session creation in `src/test/java/com/example/generativechat/service/DefaultConversationSessionServiceTest.java`
- [x] T037 [P] [US2] Add service test for completion without `sessionId` creating and returning a new session in `src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java`

### Implementation for User Story 2

- [x] T038 [US2] Add `POST /api/v1/chat/sessions` endpoint to `src/main/java/com/example/generativechat/controller/ChatController.java`
- [x] T039 [US2] Implement explicit session creation in `src/main/java/com/example/generativechat/service/DefaultConversationSessionService.java`
- [x] T040 [US2] Update `DefaultChatService.generate` to create a session when `sessionId` is absent in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [x] T041 [US2] Validate optional session title length in `src/main/java/com/example/generativechat/dto/CreateChatSessionRequest.java`
- [x] T042 [US2] Return session metadata in all successful completion responses in `src/main/java/com/example/generativechat/service/DefaultChatService.java`

**Checkpoint**: Clients can obtain reusable session identifiers explicitly or implicitly.

---

## Phase 5: User Story 3 - Inspect Conversation History (Priority: P3)

**Goal**: A caller can retrieve session metadata and chronological visible message history for a session.

**Independent Test**: Create a session, store multiple exchanges, retrieve history, and verify message order, metadata, source attribution, empty-session behavior, and not-found behavior.

### Tests for User Story 3

- [x] T043 [P] [US3] Add controller contract test for `GET /api/v1/chat/sessions/{sessionId}` in `src/test/java/com/example/generativechat/controller/ChatControllerTest.java`
- [x] T044 [P] [US3] Add controller contract test for `GET /api/v1/chat/sessions/{sessionId}/messages` chronological response in `src/test/java/com/example/generativechat/controller/ChatControllerTest.java`
- [x] T045 [P] [US3] Add controller contract test for unknown session returning 404 in `src/test/java/com/example/generativechat/controller/ChatControllerTest.java`
- [x] T046 [P] [US3] Add service test for empty session history in `src/test/java/com/example/generativechat/service/DefaultConversationSessionServiceTest.java`
- [x] T047 [P] [US3] Add service test for assistant message source attribution in history in `src/test/java/com/example/generativechat/service/DefaultConversationSessionServiceTest.java`

### Implementation for User Story 3

- [x] T048 [US3] Add `GET /api/v1/chat/sessions/{sessionId}` endpoint to `src/main/java/com/example/generativechat/controller/ChatController.java`
- [x] T049 [US3] Add `GET /api/v1/chat/sessions/{sessionId}/messages` endpoint to `src/main/java/com/example/generativechat/controller/ChatController.java`
- [x] T050 [US3] Implement session metadata lookup in `src/main/java/com/example/generativechat/service/DefaultConversationSessionService.java`
- [x] T051 [US3] Implement chronological history retrieval in `src/main/java/com/example/generativechat/service/DefaultConversationSessionService.java`
- [x] T052 [US3] Map stored messages and assistant metadata to history DTOs in `src/main/java/com/example/generativechat/mapper/ConversationSessionMapper.java`
- [x] T053 [US3] Throw `ResourceNotFoundException` for unknown sessions in `src/main/java/com/example/generativechat/service/DefaultConversationSessionService.java`

**Checkpoint**: Session metadata and visible history can be inspected independently.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Validate end-to-end behavior, documentation, and operational safety.

- [x] T054 [P] Update README session examples in `README.md`
- [x] T055 [P] Align quickstart examples with final response fields in `specs/001-conversation-sessions/quickstart.md`
- [x] T056 [P] Verify OpenAPI contract matches final DTO field names in `specs/001-conversation-sessions/contracts/chat-sessions.openapi.yaml`
- [x] T057 Add safe logging around session continuation failures in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [ ] T058 Run controller and service tests defined by `build.gradle` with `./gradlew test` or local Gradle equivalent
- [ ] T059 Run Docker Compose quickstart validation from `specs/001-conversation-sessions/quickstart.md`

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies.
- **Foundational (Phase 2)**: Depends on Phase 1; blocks all user stories.
- **US1 Continue Existing Conversation (Phase 3)**: Depends on Phase 2; MVP scope.
- **US2 Create New Conversation Session (Phase 4)**: Depends on Phase 2; can run after or alongside US1 once shared service contracts are stable, but implicit completion creation touches `DefaultChatService.java` and should be coordinated with US1.
- **US3 Inspect Conversation History (Phase 5)**: Depends on Phase 2; can run after US2 for explicit create-session flows, but history service work can start once repositories exist.
- **Polish (Phase 6)**: Depends on desired user stories being complete.

### User Story Dependencies

- **US1**: Requires existing session records; can be tested by seeding repositories directly.
- **US2**: Independent for explicit session creation; implicit completion creation shares `DefaultChatService.java` with US1.
- **US3**: Requires session/message repositories; history behavior is independently testable with seeded data.

### Within Each User Story

- Tests are written before implementation tasks.
- DTO updates precede controller/service response assertions.
- Repository/service boundaries precede controller endpoints.
- Completion response/session metadata changes must be coordinated before quickstart validation.

---

## Parallel Opportunities

- T002-T010 can run in parallel after T001 is understood because they create separate DTO/domain files.
- T011 and T012 can run in parallel, followed by T013 and T014 in parallel.
- US1 tests T022-T025 can run in parallel before implementation.
- US2 tests T034-T037 can run in parallel before implementation.
- US3 tests T043-T047 can run in parallel before implementation.
- Polish documentation tasks T054-T056 can run in parallel after API fields stabilize.

## Parallel Example: User Story 1

```bash
Task: "Add controller contract test for completion with sessionId in src/test/java/com/example/generativechat/controller/ChatControllerTest.java"
Task: "Add service test for continuing with prior session context in src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java"
Task: "Add service test for session isolation across two sessions in src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java"
Task: "Add service test for failed assistant generation marking accepted user message failed in src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java"
```

## Parallel Example: User Story 2

```bash
Task: "Add controller contract test for POST /api/v1/chat/sessions returning 201 in src/test/java/com/example/generativechat/controller/ChatControllerTest.java"
Task: "Add service test for explicit empty session creation in src/test/java/com/example/generativechat/service/DefaultConversationSessionServiceTest.java"
Task: "Add service test for completion without sessionId creating and returning a new session in src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java"
```

## Parallel Example: User Story 3

```bash
Task: "Add controller contract test for GET /api/v1/chat/sessions/{sessionId} in src/test/java/com/example/generativechat/controller/ChatControllerTest.java"
Task: "Add service test for empty session history in src/test/java/com/example/generativechat/service/DefaultConversationSessionServiceTest.java"
Task: "Add service test for assistant message source attribution in history in src/test/java/com/example/generativechat/service/DefaultConversationSessionServiceTest.java"
```

---

## Implementation Strategy

### MVP First (US1 Only)

1. Complete Phase 1 and Phase 2.
2. Implement Phase 3 so existing sessions can be continued with persisted context.
3. Validate session isolation, bounded context selection, RAG behavior, and provider failure handling.

### Incremental Delivery

1. Add persistence and context foundation.
2. Deliver US1 continuation behavior.
3. Add US2 session creation flows.
4. Add US3 history inspection.
5. Validate docs, contract, tests, and Docker quickstart.

### Notes

- Keep `POST /api/v1/chat/completions` backward-compatible for callers that still send all messages manually.
- Do not store secrets, hidden prompts, or provider credentials in session history.
- Keep source attribution attached to the assistant response where retrieval was used.
- Coordinate edits to `DefaultChatService.java`; it is touched by US1 and US2.
