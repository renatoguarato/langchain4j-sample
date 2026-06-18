## 1. Database Schema & Migration

- [x] 1.1 Create database migration script to add `chat_sessions` table (id, created_at, last_activity_at, title, description)
- [x] 1.2 Create database migration script to add `chat_messages` table (id, session_id, role, content, created_at, token_usage_json)
- [x] 1.3 Add foreign key constraint from `chat_messages.session_id` to `chat_sessions.id` with cascade delete
- [x] 1.4 Add database indexes on `chat_messages(session_id, created_at)` for efficient message retrieval
- [x] 1.5 Run migration scripts and verify schema in development database

## 2. Entity & Repository Layer

- [x] 2.1 Create `ChatSession` JPA entity with appropriate columns and relationships
- [x] 2.2 Create `ChatMessage` JPA entity with foreign key relationship to ChatSession
- [x] 2.3 Create `ChatSessionRepository` interface extending JpaRepository
- [x] 2.4 Create `ChatMessageRepository` interface with custom query methods:
  - Find messages by session ID with pagination
  - Find messages by session ID and date range
  - Delete all messages by session ID

## 3. Data Transfer Objects (DTOs)

- [x] 3.1 Create `CreateChatSessionRequest` DTO with optional title and description
- [x] 3.2 Create `ChatSessionResponse` DTO with session id, created_at, last_activity_at, title
- [x] 3.3 Create `ChatSessionListResponse` DTO for paginated session list responses
- [x] 3.4 Create `ChatMessageResponse` DTO with id, role, content, created_at, token_usage
- [x] 3.5 Create `ChatMessageHistoryResponse` DTO containing list of ChatMessageResponse
- [x] 3.6 Update `ChatCompletionRequest` DTO to add optional `sessionId` field
- [x] 3.7 Create mapper methods in `ChatMessageMapper` for ChatMessage entity conversions

## 4. Service Layer - Chat Session Management

- [x] 4.1 Create `ChatSessionService` interface with methods for session CRUD operations
- [x] 4.2 Create `DefaultChatSessionService` implementation:
  - Create session (generate UUID, set timestamps)
  - Get session by ID (throw ResourceNotFoundException if not found)
  - List all sessions with pagination
  - Delete session (cascades to messages)
  - Update last_activity_at timestamp on session

- [x] 4.3 Create `ChatMessageService` interface for message persistence
- [x] 4.4 Create `DefaultChatMessageService` implementation:
  - Save message to session
  - Get message history for session with limit
  - Get all messages for session
  - Delete all messages for session (already cascaded)

## 5. Service Layer - Chat Integration

- [x] 5.1 Update `ChatService` or `DefaultChatService` to:
  - Accept optional `sessionId` in chat completion method
  - Load message history from database when sessionId is provided
  - Append user message to retrieved history
  - Send combined message list to chat model
  - Persist user message and assistant response after API call
  - Update session's last_activity_at timestamp

- [x] 5.2 Implement message history context window logic:
  - Retrieve last N messages (default 50)
  - Include all messages if fewer than N exist
  - Order messages chronologically

## 6. REST Controller - Session Endpoints

- [x] 6.1 Create or update `ChatController` to add session management endpoints:
  - POST `/api/v1/chat/sessions` - Create new session
  - GET `/api/v1/chat/sessions/{sessionId}` - Retrieve session details
  - GET `/api/v1/chat/sessions` - List sessions with pagination
  - DELETE `/api/v1/chat/sessions/{sessionId}` - Delete session
  - GET `/api/v1/chat/sessions/{sessionId}/messages` - Get message history

- [x] 6.2 Implement proper HTTP status codes:
  - 201 for POST (create)
  - 200 for GET
  - 204 for DELETE
  - 404 for not found
  - 400 for bad request

- [x] 6.3 Add error handling for invalid session IDs (ResourceNotFoundException)

## 7. Update Existing Chat Endpoint

- [x] 7.1 Modify POST `/api/v1/chat/completions` endpoint to:
  - Accept optional `sessionId` in request body
  - Load message history if sessionId is provided and messages array is empty
  - Maintain backward compatibility: if messages array provided, use it (explicit input takes precedence)
  - Call updated ChatService with sessionId

- [x] 7.2 Update `ChatCompletionRequest` parsing in controller
- [x] 7.3 Ensure response format remains unchanged (backward compatible)

## 8. Configuration & Properties

- [x] 8.1 Add application properties for chat session configuration:
  - Message history window size (default 50)
  - Session TTL/expiration (future feature, can be placeholder)
  - Max messages per session (optional limit)

- [x] 8.2 Update `AiProperties` or create `ChatSessionProperties` to hold configurations

## 9. Exception Handling

- [x] 9.1 Ensure `ResourceNotFoundException` is thrown when session not found
- [x] 9.2 Add validation in GlobalExceptionHandler for session-related errors
- [x] 9.3 Return appropriate error responses with meaningful messages

## 10. Testing

- [x] 10.1 Create unit tests for `ChatSessionService`:
  - Create session returns unique IDs
  - Get session returns correct data
  - Delete session removes data
  - List sessions with pagination

- [x] 10.2 Create unit tests for `ChatMessageService`:
  - Save message persists to database
  - Get message history returns messages in order
  - Message history respects window size limit

- [x] 10.3 Create integration tests for session endpoints:
  - POST `/api/v1/chat/sessions` creates session
  - GET `/api/v1/chat/sessions/{id}` retrieves session
  - DELETE `/api/v1/chat/sessions/{id}` removes session

- [x] 10.4 Create integration tests for chat completion with sessions:
  - Chat completion with sessionId loads history
  - Chat completion without messages but with sessionId uses stored messages
  - Messages are persisted after chat completion
  - Backward compatibility: requests without sessionId still work

- [x] 10.5 Create tests for edge cases:
  - Empty message history
  - Very long conversation (context window truncation)
  - Non-existent session ID (404 error)
  - Concurrent messages to same session

## 11. Documentation

- [x] 11.1 Update REST API documentation or README with new session endpoints
- [x] 11.2 Add API examples for:
  - Creating a session
  - Continuing conversation with session ID
  - Retrieving message history
  - Listing all sessions

- [x] 11.3 Document backward compatibility behavior
- [x] 11.4 Document message history context window behavior

## 12. Code Review & Quality Assurance

- [x] 12.1 Run existing test suite to ensure no regressions
- [x] 12.2 Run code linting and formatting checks
- [x] 12.3 Verify database migrations run cleanly
- [x] 12.4 Manual testing of session workflows end-to-end
- [x] 12.5 Verify message persistence and history retrieval
- [x] 12.6 Test backward compatibility with legacy chat endpoint calls
