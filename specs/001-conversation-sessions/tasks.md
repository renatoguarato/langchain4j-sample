# Tasks: Conversation Session Continuation

**Input**: Design documents from `/specs/001-conversation-sessions/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Extend the existing chat API and establish persistence paths for session state.

- [ ] T001 [P] Create `ConversationSession` and `ChatMessage` persistence schema in `src/main/resources/schema.sql`
- [ ] T002 [P] Add new DTO field `sessionId` to `src/main/java/com/example/generativechat/dto/ChatCompletionRequest.java`
- [ ] T003 [P] Add new DTO field `sessionId` to `src/main/java/com/example/generativechat/dto/ChatCompletionResponse.java`
- [ ] T004 [P] Create session persistence entities `ConversationSession` and `ChatMessage` in `src/main/java/com/example/generativechat/rag/` or a new package `src/main/java/com/example/generativechat/session/`
- [ ] T005 [P] Add a repository or DAO layer for session and message persistence in `src/main/java/com/example/generativechat/session/`
- [ ] T006 [P] Update `README.md` or quickstart notes to mention new session continuation behavior in `specs/001-conversation-sessions/quickstart.md`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Implement session lifecycle logic and ensure request validation is explicit.

- [ ] T007 Implement session creation and lookup service in `src/main/java/com/example/generativechat/session/SessionService.java`
- [ ] T008 Add validation for optional `sessionId` and invalid-session handling in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [ ] T009 Persist incoming chat request messages and generated responses in session history using `SessionService`
- [ ] T010 Update exception handling in `src/main/java/com/example/generativechat/exception/GlobalExceptionHandler.java` to return clear validation errors for invalid `sessionId`
- [ ] T011 Create integration test support for session persistence in `src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java`

---

## Phase 3: User Story 1 - Continuar conversa existente (Priority: P1) 🎯 MVP

**Goal**: Create a session on first chat request and continue the conversation with context on subsequent requests.

**Independent Test**: Send a first chat request without `sessionId`, receive `sessionId`, then send a follow-up request with the same `sessionId` and verify the response uses prior context.

### Implementation for User Story 1

- [ ] T012 [US1] Add session lookup logic in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [ ] T013 [US1] Persist new session metadata and the first user message in `src/main/java/com/example/generativechat/session/SessionService.java`
- [ ] T014 [US1] Persist assistant response content as part of session history in `src/main/java/com/example/generativechat/session/SessionService.java`
- [ ] T015 [US1] Load session message history and rebuild prompt context when `sessionId` is provided in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [ ] T016 [US1] Return `sessionId` in `src/main/java/com/example/generativechat/dto/ChatCompletionResponse.java`

---

## Phase 4: User Story 2 - Reusar sessão por ID (Priority: P2)

**Goal**: Accept an existing `sessionId` and continue the prior conversation without creating a new session.

**Independent Test**: Use the same `sessionId` twice and verify that the second request does not create a new session and still uses the prior history.

### Implementation for User Story 2

- [ ] T017 [US2] Add a persistence query to verify `sessionId` exists and retrieve session metadata in `src/main/java/com/example/generativechat/session/SessionService.java`
- [ ] T018 [US2] Update `ChatController` or `DefaultChatService` to reuse `sessionId` and update `lastUsedAt` on each valid continuation request
- [ ] T019 [US2] Ensure response contains the same `sessionId` for resumed sessions in `src/main/java/com/example/generativechat/service/DefaultChatService.java`
- [ ] T020 [US2] Add a test case for session continuation in `src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java`

---

## Phase 5: User Story 3 - Rejeitar sessão inválida com mensagem clara (Priority: P3)

**Goal**: Detect invalid or unknown session identifiers and return a clear validation error.

**Independent Test**: Send a request with an unknown `sessionId` and verify the API returns a 400-level validation response without persisting new session history.

### Implementation for User Story 3

- [ ] T021 [US3] Implement invalid session detection in `src/main/java/com/example/generativechat/session/SessionService.java`
- [ ] T022 [US3] Throw a domain-specific exception for invalid `sessionId` in `src/main/java/com/example/generativechat/exception/`
- [ ] T023 [US3] Map the exception to a 400 response in `src/main/java/com/example/generativechat/exception/GlobalExceptionHandler.java`
- [ ] T024 [US3] Add a controller/service test for invalid session handling in `src/test/java/com/example/generativechat/controller/ChatControllerTest.java`

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Clean up session history handling, docs, and cross-component consistency.

- [ ] T025 [P] Review `src/main/java/com/example/generativechat/service/DefaultChatService.java` to ensure session history handling is isolated from RAG retrieval logic
- [ ] T026 [P] Add or update documentation in `README.md` and `specs/001-conversation-sessions/quickstart.md`
- [ ] T027 [P] Add unit tests for session DTO serialization and validation in `src/test/java/com/example/generativechat/dto/`
- [ ] T028 [P] Ensure session persistence schema changes are compatible with existing database initialization in `src/main/resources/schema.sql`
- [ ] T029 [P] Add a regression test for the full create-and-continue session flow in `src/test/java/com/example/generativechat/service/DefaultChatServiceTest.java`

---

## Dependencies & Execution Order

### Phase Dependencies
- **Setup (Phase 1)**: No dependencies - can be executed immediately
- **Foundational (Phase 2)**: Depends on Setup completion and blocks user story work
- **User Stories (Phase 3+)**: Depend on Foundational phase completion
- **Polish (Final Phase)**: Depends on all user stories completed

### User Story Dependencies
- **User Story 1 (P1)**: Requires session persistence and response contract changes
- **User Story 2 (P2)**: Requires User Story 1 plus session lookup and reuse behavior
- **User Story 3 (P3)**: Requires session lifecycle support and robust validation handling

### Parallel Opportunities
- Setup tasks `T001-T006` can be worked in parallel
- Foundational tasks `T007-T011` can be parallelized where no shared file conflict exists
- User story implementation tasks can be developed concurrently once foundational session support is in place
- Polish tasks are parallelizable across docs, tests, and cleanup work

## Implementation Strategy

### MVP First
1. Complete Phase 1 setup and Phase 2 foundational session persistence.
2. Implement User Story 1 end-to-end to create and continue a session.
3. Validate with a quickstart request flow.
4. Add User Story 2 reuse behavior and User Story 3 invalid-session handling.
5. Finish with polish tasks and documentation.

### Incremental Delivery
1. Setup schema + DTOs + persistence layer
2. Add session creation and message persistence logic
3. Add session reuse logic and update responses
4. Harden invalid `sessionId` handling
5. Add regression tests and docs
