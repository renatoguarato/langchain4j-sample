## ADDED Requirements

### Requirement: Create a chat session
The system SHALL allow a client to create a new chat session by providing an optional title. The system SHALL generate a unique UUID identifier for the session and persist it in the database. The system SHALL record the creation timestamp.

#### Scenario: Create session with title
- **WHEN** a client sends POST /api/v1/chat/sessions with body `{"title": "My conversation"}`
- **THEN** the system returns HTTP 201 with the session object containing a generated `id` (UUID), the provided `title`, `createdAt` timestamp, and `updatedAt` timestamp

#### Scenario: Create session without title
- **WHEN** a client sends POST /api/v1/chat/sessions with an empty body or without a `title` field
- **THEN** the system returns HTTP 201 with the session object containing a generated `id`, a null `title`, `createdAt`, and `updatedAt`

### Requirement: List chat sessions
The system SHALL allow a client to list all existing chat sessions ordered by most recently updated first. The system SHALL support pagination via `page` and `size` query parameters with defaults of page=0 and size=20.

#### Scenario: List sessions with default pagination
- **WHEN** a client sends GET /api/v1/chat/sessions without query parameters
- **THEN** the system returns HTTP 200 with a paginated response containing up to 20 sessions ordered by `updatedAt` descending

#### Scenario: List sessions with custom pagination
- **WHEN** a client sends GET /api/v1/chat/sessions?page=1&size=5
- **THEN** the system returns HTTP 200 with the second page of results containing up to 5 sessions

#### Scenario: List sessions when none exist
- **WHEN** a client sends GET /api/v1/chat/sessions and no sessions exist
- **THEN** the system returns HTTP 200 with an empty `content` list and `totalElements` of 0

### Requirement: Get a chat session by ID
The system SHALL allow a client to retrieve a specific chat session by its UUID, including metadata but not the full message history.

#### Scenario: Get existing session
- **WHEN** a client sends GET /api/v1/chat/sessions/{sessionId} with a valid existing session ID
- **THEN** the system returns HTTP 200 with the session object including `id`, `title`, `createdAt`, `updatedAt`, and `messageCount`

#### Scenario: Get non-existing session
- **WHEN** a client sends GET /api/v1/chat/sessions/{sessionId} with an ID that does not exist
- **THEN** the system returns HTTP 404 with an error response

### Requirement: Delete a chat session
The system SHALL allow a client to delete a chat session and all its associated messages.

#### Scenario: Delete existing session
- **WHEN** a client sends DELETE /api/v1/chat/sessions/{sessionId} with a valid existing session ID
- **THEN** the system deletes the session and all associated messages and returns HTTP 204

#### Scenario: Delete non-existing session
- **WHEN** a client sends DELETE /api/v1/chat/sessions/{sessionId} with an ID that does not exist
- **THEN** the system returns HTTP 404 with an error response

### Requirement: Get message history of a session
The system SHALL allow a client to retrieve the full ordered message history of a session. Messages SHALL be returned in chronological order (oldest first).

#### Scenario: Get messages of a session with history
- **WHEN** a client sends GET /api/v1/chat/sessions/{sessionId}/messages for a session that has messages
- **THEN** the system returns HTTP 200 with a list of messages in chronological order, each containing `id`, `role`, `content`, and `createdAt`

#### Scenario: Get messages of a session with no messages
- **WHEN** a client sends GET /api/v1/chat/sessions/{sessionId}/messages for a session with no messages
- **THEN** the system returns HTTP 200 with an empty list

#### Scenario: Get messages for non-existing session
- **WHEN** a client sends GET /api/v1/chat/sessions/{sessionId}/messages with an ID that does not exist
- **THEN** the system returns HTTP 404

### Requirement: Chat completion with session context
The system SHALL allow the client to send a `sessionId` field in the chat completion request. When provided, the system SHALL load the session's message history, append it as context before the current messages, persist the new user message and the assistant response to the session, and update the session's `updatedAt` timestamp.

#### Scenario: Completion with valid sessionId
- **WHEN** a client sends POST /api/v1/chat/completions with `sessionId` set to an existing session ID and a `messages` array containing a new user message
- **THEN** the system loads prior messages from the session, generates a response using full history as context, persists both the user message and assistant response to the session, and returns the completion response with the `sessionId` included

#### Scenario: Completion with non-existing sessionId
- **WHEN** a client sends POST /api/v1/chat/completions with a `sessionId` that does not exist
- **THEN** the system returns HTTP 404 with an error response

#### Scenario: Completion without sessionId (backward compatible)
- **WHEN** a client sends POST /api/v1/chat/completions without a `sessionId` field
- **THEN** the system behaves exactly as it does today — stateless, no message persistence — and the response does NOT include a `sessionId`

### Requirement: Update session title
The system SHALL allow a client to update the title of an existing chat session.

#### Scenario: Update title of existing session
- **WHEN** a client sends PATCH /api/v1/chat/sessions/{sessionId} with body `{"title": "New Title"}`
- **THEN** the system updates the session title and `updatedAt`, and returns HTTP 200 with the updated session object

#### Scenario: Update title of non-existing session
- **WHEN** a client sends PATCH /api/v1/chat/sessions/{sessionId} with a non-existing ID
- **THEN** the system returns HTTP 404
