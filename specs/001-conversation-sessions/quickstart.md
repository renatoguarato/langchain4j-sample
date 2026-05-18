# Quickstart: Conversation Sessions

## Prerequisites

- Docker Compose is available.
- `GROQ_API_KEY` or another compatible provider key is configured.

## Start the Stack

```bash
export GROQ_API_KEY="your-key"
docker compose up --build
```

The API is available at `http://localhost:8080`.

## Create an Empty Session

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/sessions' \
  --header 'Content-Type: application/json' \
  --data '{"title":"Support conversation"}'
```

Expected outcome:

- HTTP `201`
- Response includes `sessionId`, `status`, `createdAt`, `updatedAt`, and `messageCount`.

## Start a Session Implicitly Through Completion

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "messages": [
      { "role": "USER", "content": "Meu nome e Ana. Lembre disso." }
    ],
    "options": {
      "temperature": 0.2,
      "maxTokens": 200
    }
  }'
```

Expected outcome:

- HTTP `200`
- Response includes the generated answer and `session.sessionId`.

## Continue the Session

Replace `<SESSION_ID>` with the identifier returned above.

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "sessionId": "<SESSION_ID>",
    "messages": [
      { "role": "USER", "content": "Qual e meu nome?" }
    ],
    "options": {
      "temperature": 0.2,
      "maxTokens": 200
    }
  }'
```

Expected outcome:

- HTTP `200`
- Response uses prior messages from the same session.
- Response returns the same `session.sessionId`.

## Retrieve Session History

```bash
curl 'http://localhost:8080/api/v1/chat/sessions/<SESSION_ID>/messages'
```

Expected outcome:

- HTTP `200`
- Messages are returned in chronological order.
- Assistant messages include response-level `retrievalUsed` and `sources` metadata when available.

## Validate Isolation

Create a second session and ask the same follow-up without first telling it the name.

```bash
curl --request POST 'http://localhost:8080/api/v1/chat/completions' \
  --header 'Content-Type: application/json' \
  --data '{
    "messages": [
      { "role": "USER", "content": "Qual e meu nome?" }
    ],
    "options": {
      "temperature": 0.2,
      "maxTokens": 200
    }
  }'
```

Expected outcome:

- The second session does not reuse the first session's name or messages.

## Validate Not Found

```bash
curl 'http://localhost:8080/api/v1/chat/sessions/11111111-1111-4111-8111-111111111111/messages'
```

Expected outcome:

- HTTP `404`
- Response uses the standard error response shape.
