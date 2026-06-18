## Context

The current chat API (`POST /api/v1/chat/completions`) operates in a stateless manner—clients must include the entire conversation history in each request. This creates several challenges:
- Poor user experience: clients must maintain message history locally
- Inefficient: re-sending entire conversation history with each message wastes bandwidth and API tokens
- No server-side conversation continuity: the API cannot directly continue a previous conversation

The application currently has:
- Spring Boot API with `/api/v1/chat/completions` endpoint
- PostgreSQL database with support for complex data models
- DTOs and service layer for chat operations
- Groq and Ollama model integrations

The goal is to add session-based conversations where the server maintains conversation context, allowing clients to continue conversations by session ID.

## Goals / Non-Goals

**Goals:**
- Enable stateful chat conversations via session identifiers
- Persist user and assistant messages in PostgreSQL for full conversation continuity
- Modify `/api/v1/chat/completions` to accept optional `sessionId` parameter
- Provide REST endpoints for session management (create, retrieve, list, delete)
- Maintain backward compatibility: requests without session ID work as before
- Support conversation history retrieval for UI/UX purposes
- Ensure message immutability (no editing/deletion of individual messages, only session deletion)

**Non-Goals:**
- Real-time message streaming or WebSocket connections
- Message search/filtering within conversations
- Conversation tagging or organization by folders
- Rate limiting per session
- Multi-user collaboration on sessions
- Export conversations in various formats (CSV, PDF, etc.)

## Decisions

### Decision 1: Database Design - Separate Tables for Sessions and Messages

**Choice**: Create two new database tables:
- `chat_sessions` (id, created_at, last_activity_at, title, description)
- `chat_messages` (id, session_id, role, content, created_at, token_usage_json)

**Rationale**: 
- Separates concerns: sessions are metadata containers, messages are the actual content
- Foreign key relationship ensures data integrity and enables cascade deletion
- Allows efficient querying (get all messages for a session via index on session_id)

**Alternatives considered**:
- Single table with session info embedded: harder to query and less flexible
- NoSQL document store: would require infrastructure change; PostgreSQL is already in use
- EAV pattern: overly complex for this use case

### Decision 2: Backward Compatibility - Optional Session ID Parameter

**Choice**: The `/api/v1/chat/completions` endpoint accepts both:
- Legacy behavior: `messages` array in request body (stateless, like today)
- New behavior: `sessionId` in request body (uses stored message history)

If both `sessionId` and `messages` are provided, use `messages` (explicit input takes precedence).

**Rationale**:
- Existing clients continue to work without changes
- New clients can opt-in to session-based conversations
- Gradual migration path for users

**Alternatives considered**:
- New endpoint `/api/v1/chat/sessions/{id}/completions`: adds API surface complexity
- Always require sessions: breaks backward compatibility

### Decision 3: Message History Context Window

**Choice**: When using `sessionId` without providing message history:
- Retrieve the last N messages (default 50, configurable) from the session
- Include all messages if history is smaller than N

**Rationale**:
- Prevents sending extremely long conversations (would hit token limits)
- Allows control of context window size via configuration
- Typical conversations won't exceed 50 messages, keeping costs reasonable

**Alternatives considered**:
- Always send entire history: could exceed token limits for long conversations
- No limit: unpredictable token usage and costs
- Token-based limit: more complex, requires token counting

### Decision 4: Session Identification Strategy

**Choice**: Use UUID v4 for session IDs (generated server-side).

**Rationale**:
- Guaranteed uniqueness without database coordination
- Unguessable (security advantage over sequential IDs)
- Standard Java support via `UUID.randomUUID()`
- Consistent with API identifier conventions

**Alternatives considered**:
- Sequential integers: require ID generation strategy, guessable
- Nanoid/short codes: adds dependency, less Java-idiomatic

### Decision 5: Message Ordering and Timestamps

**Choice**: Store messages in creation order (chronological) with ISO 8601 timestamps.

**Rationale**:
- Natural conversation order matches user expectations
- ISO 8601 timestamps are standardized and timezone-safe
- Database indexes on timestamp enable efficient range queries

**Alternatives considered**:
- Logical sequence numbers: redundant with timestamps
- Server timestamp vs. client timestamp: use server timestamp for consistency

### Decision 6: REST API Structure for Sessions

**Choice**: RESTful endpoints:
- `POST /api/v1/chat/sessions` - Create session
- `GET /api/v1/chat/sessions/{sessionId}` - Get session details
- `GET /api/v1/chat/sessions` - List sessions (with pagination)
- `DELETE /api/v1/chat/sessions/{sessionId}` - Delete session
- `GET /api/v1/chat/sessions/{sessionId}/messages` - Get messages

**Rationale**:
- Follows REST conventions
- Matches existing API style (`/api/v1/chat/*`)
- Clear resource hierarchy (sessions as parent, messages as children)

**Alternatives considered**:
- GraphQL: overkill for this use case
- RPC-style endpoints: less discoverable

## Risks / Trade-offs

**Risk**: Message history retrieval could be slow for very long conversations
→ **Mitigation**: Implement database indexes on (session_id, created_at); use pagination; configure context window size

**Risk**: Storage cost grows with number of conversations
→ **Mitigation**: Implement session TTL/auto-deletion policy (future work); monitor database size

**Risk**: Concurrent requests to same session could interleave messages
→ **Mitigation**: Use database transactions; messages are append-only (no conflicts); each message includes unique timestamp

**Risk**: Token usage unpredictability when loading history
→ **Mitigation**: Implement token counting before API call; allow clients to specify max history messages in request

**Risk**: User privacy: sessions and messages could be sensitive
→ **Mitigation**: Future work: add authentication/authorization per session; encrypt sensitive fields at rest

## Migration Plan

**Phase 1 - Infrastructure**:
- Create `chat_sessions` and `chat_messages` tables in PostgreSQL
- Add migration scripts (Flyway or native)

**Phase 2 - Core Implementation**:
- Create `ChatSession` entity and repository
- Create `ChatMessage` entity and repository  
- Create `ChatSessionService` for session management
- Update `ChatService` to support sessionId parameter
- Create session management DTOs and endpoints

**Phase 3 - Integration**:
- Modify `/api/v1/chat/completions` to accept `sessionId`
- Add logic to load message history when sessionId is provided
- Update integration tests

**Phase 4 - Testing & Rollout**:
- Add unit and integration tests for new functionality
- Deploy with feature flag (optional)
- Monitor message retrieval performance and error rates

**Rollback Strategy**:
- Feature flag to disable session endpoints if issues arise
- Database migration is backward compatible (no schema changes to existing tables)
- Can disable new chat/completions behavior by not using sessionId parameter

## Open Questions

1. **Authentication & Authorization**: Should sessions be tied to a user/tenant? Current app appears to be single-user. Do we need multi-user support?
2. **Session expiration**: Should sessions auto-expire after inactivity? (Not in initial scope)
3. **Message limit per session**: Should we enforce a maximum number of messages per session?
4. **Token usage tracking**: Should we store token counts for messages (for billing/monitoring)?
5. **Audit trail**: Should we log who created/deleted sessions (for audit compliance)?
