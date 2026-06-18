## Why

The current chat API requires clients to send all conversation messages with each request, preventing true session-based conversations. Users cannot continue a previous conversation without re-sending the entire history, creating poor UX and wasting API resources. Chat session persistence enables stateful conversations where context is maintained server-side.

## What Changes

- Add chat session management endpoints to create, retrieve, and list sessions
- Persist chat messages (both user and assistant) in the database associated with sessions
- Modify the chat completion endpoint to accept an optional session ID for continuing conversations
- Add database schema to store sessions and messages with timestamps
- Enable conversation continuity without requiring clients to maintain message history

## Capabilities

### New Capabilities

- `chat-sessions`: Create, retrieve, list, and delete chat sessions with full conversation history persistence
- `message-persistence`: Store and retrieve chat messages (user and assistant) associated with sessions

### Modified Capabilities

<!-- Existing capabilities whose REQUIREMENTS are changing (not just implementation).
     Only list here if spec-level behavior changes. Each needs a delta spec file.
     Use existing spec names from openspec/specs/. Leave empty if no requirement changes. -->

## Impact

- **API**: New endpoints for session management (`/api/v1/chat/sessions`), modified `/api/v1/chat/completions` to accept session ID
- **Database**: New tables `chat_sessions` and `chat_messages` in PostgreSQL
- **DTO Changes**: New request/response objects for session management
- **Service Layer**: New `ChatSessionService` and updated `ChatService` to work with sessions
- **No breaking changes**: Existing endpoint behavior preserved when session ID not provided
