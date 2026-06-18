## ADDED Requirements

### Requirement: Create a new chat session
The system SHALL provide an API endpoint to create a new chat session with a unique identifier.

#### Scenario: User creates a session
- **WHEN** a POST request is sent to `/api/v1/chat/sessions` with optional metadata
- **THEN** the system creates a new session and returns HTTP 201 with the session ID and creation timestamp

### Requirement: Retrieve session details
The system SHALL allow clients to retrieve details of a specific chat session including metadata and creation time.

#### Scenario: User retrieves session information
- **WHEN** a GET request is sent to `/api/v1/chat/sessions/{sessionId}`
- **THEN** the system returns HTTP 200 with session metadata, creation timestamp, and last activity timestamp

### Requirement: List all sessions for a user
The system SHALL provide an endpoint to retrieve all sessions for a user with pagination support.

#### Scenario: User lists their sessions
- **WHEN** a GET request is sent to `/api/v1/chat/sessions` with optional pagination parameters
- **THEN** the system returns HTTP 200 with a paginated list of sessions sorted by last activity (newest first)

### Requirement: Delete a chat session
The system SHALL allow users to permanently delete a session and all associated messages.

#### Scenario: User deletes a session
- **WHEN** a DELETE request is sent to `/api/v1/chat/sessions/{sessionId}`
- **THEN** the system deletes the session and all associated messages, returning HTTP 204

### Requirement: Session uniqueness and isolation
The system SHALL ensure each session has a unique identifier and messages are isolated per session.

#### Scenario: Sessions are isolated
- **WHEN** two different sessions exist with messages
- **THEN** retrieving messages for one session does not return messages from the other session

### Requirement: Session metadata storage
The system SHALL store session creation timestamp, last activity timestamp, and optional session title/description.

#### Scenario: Session metadata persists
- **WHEN** a session is created or updated
- **THEN** the system records creation timestamp, last activity timestamp, and any provided title/description
