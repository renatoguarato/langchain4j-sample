# API Contract: Chat Completion with Session Support

## Endpoint
`POST /api/v1/chat/completions`

## Request
```json
{
  "sessionId": "string (optional)",
  "messages": [
    {
      "role": "USER" | "ASSISTANT" | "SYSTEM",
      "content": "string"
    }
  ],
  "options": {
    "model": "string",
    "temperature": number,
    "topP": number,
    "maxTokens": number
  },
  "rag": {
    "enabled": boolean,
    "topK": integer
  }
}
```

### Behavior
- If `sessionId` is omitted, the server creates a new conversation session.
- If `sessionId` is provided, the server resumes the existing session and applies prior chat messages as context.
- If `sessionId` is invalid or unknown, the server returns a validation error.

## Response
```json
{
  "provider": "string",
  "model": "string",
  "message": "string",
  "finishReason": "string|null",
  "tokenUsage": {
    "inputTokenCount": integer,
    "outputTokenCount": integer,
    "totalTokenCount": integer
  },
  "createdAt": "string",
  "retrievalUsed": boolean,
  "sources": [
    {
      "documentId": integer,
      "filename": "string",
      "chunkIndex": integer,
      "score": number,
      "preview": "string"
    }
  ],
  "sessionId": "string"
}
```

### Notes
- `sessionId` in the response is returned for both newly created and resumed sessions.
- The response may include `retrievalUsed` and `sources` when RAG is enabled and retrieval results are available.

## Error Responses
- `400 Bad Request`: invalid or malformed `sessionId`, missing required fields, or validation failure.
- `422 Unprocessable Entity`: request payload failed domain validation.
- `500 Internal Server Error`: unexpected server error.

## Validation Rules
- `messages` must be a non-empty array.
- Each message must have a valid `role` and non-empty `content`.
- `sessionId`, if present, must reference an existing persisted session.
