# Research: Conversation Session Persistence

## Decision
Persist conversation session metadata and message history in PostgreSQL while keeping the existing `/api/v1/chat/completions` endpoint as the session entry point. Add an optional `sessionId` field to the chat request payload and return `sessionId` in the response for both new and resumed sessions.

## Rationale
- Minimal API change: extending the current chat completion endpoint avoids a separate session management interface.
- Clean separation: session persistence is isolated from chat generation and RAG retrieval, aligning with the repository's clean-code goals.
- Resilience: storing sessions in PostgreSQL ensures continuity across restarts and makes history auditable.
- Compatibility: existing RAG and LangChain4j logic remains unchanged for query retrieval, with session history injected only when available.

## Alternatives Considered
- Separate session management endpoints (`POST /api/v1/chat/sessions`, `GET /api/v1/chat/sessions/{id}`): rejected because the user request focuses on conversation continuation via the chat endpoint and a separate session lifecycle would introduce extra complexity.
- In-memory session store: rejected because persistence is required and in-memory state would not survive container restarts.
- Embedding full session history into the RAG prompt store: rejected because session history and document retrieval should remain distinct concerns.

## Outcome
A session-aware design that uses the existing chat endpoint, adds explicit request/response contracts for `sessionId`, and persists only the session metadata and chat messages needed to maintain context.