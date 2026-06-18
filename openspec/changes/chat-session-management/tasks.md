## 1. Database Schema

- [x] 1.1 Criar script SQL com as tabelas `chat_session` e `chat_message` em `src/main/resources/db/migration/V2__chat_sessions.sql` (usar CREATE TABLE IF NOT EXISTS)
- [x] 1.2 Garantir que o script é carregado na inicialização (configurar `spring.sql.init.mode` ou adicionar ao `schema.sql` existente)

## 2. Domain & Repository Layer

- [x] 2.1 Criar record/classe `ChatSession` (id, title, createdAt, updatedAt) no pacote `session`
- [x] 2.2 Criar record/classe `ChatMessageEntity` (id, sessionId, role, content, createdAt) no pacote `session`
- [x] 2.3 Criar interface `SessionRepository` com métodos: save, findById, findAllPaged, deleteById, updateTitle, countMessages
- [x] 2.4 Implementar `JdbcSessionRepository` usando JdbcTemplate
- [x] 2.5 Criar interface `SessionMessageRepository` com métodos: saveAll, findBySessionId
- [x] 2.6 Implementar `JdbcSessionMessageRepository` usando JdbcTemplate

## 3. Service Layer

- [x] 3.1 Criar interface `SessionService` com métodos: create, getById, listAll, delete, updateTitle, getMessages
- [x] 3.2 Implementar `DefaultSessionService` com validações e orquestração dos repositories

## 4. DTOs

- [x] 4.1 Criar `CreateSessionRequest` (title opcional)
- [x] 4.2 Criar `UpdateSessionRequest` (title)
- [x] 4.3 Criar `SessionResponse` (id, title, createdAt, updatedAt, messageCount)
- [x] 4.4 Criar `SessionPageResponse` (content, page, size, totalElements, totalPages)
- [x] 4.5 Criar `SessionMessageResponse` (id, role, content, createdAt)

## 5. Session Controller

- [x] 5.1 Criar `SessionController` com endpoint POST /api/v1/chat/sessions (criar sessão)
- [x] 5.2 Adicionar endpoint GET /api/v1/chat/sessions (listar com paginação)
- [x] 5.3 Adicionar endpoint GET /api/v1/chat/sessions/{sessionId} (obter sessão)
- [x] 5.4 Adicionar endpoint PATCH /api/v1/chat/sessions/{sessionId} (atualizar título)
- [x] 5.5 Adicionar endpoint DELETE /api/v1/chat/sessions/{sessionId} (deletar sessão)
- [x] 5.6 Adicionar endpoint GET /api/v1/chat/sessions/{sessionId}/messages (histórico)

## 6. Integração com Chat Completions

- [x] 6.1 Adicionar campo opcional `sessionId` (UUID) ao record `ChatCompletionRequest`
- [x] 6.2 Adicionar campo `sessionId` ao record `ChatCompletionResponse`
- [x] 6.3 Alterar `DefaultChatService.generate()` para carregar histórico da sessão quando `sessionId` presente
- [x] 6.4 Persistir mensagem do usuário e resposta do assistant na sessão após gerar completion
- [x] 6.5 Atualizar `updatedAt` da sessão ao adicionar mensagens
- [x] 6.6 Retornar HTTP 404 quando `sessionId` fornecido não existir

## 7. Exception Handling

- [x] 7.1 Garantir que `ResourceNotFoundException` é lançada para sessão inexistente (reutilizar exceção existente)
- [x] 7.2 Verificar que `GlobalExceptionHandler` já trata `ResourceNotFoundException` com 404

## 8. Testes

- [x] 8.1 Escrever testes unitários para `DefaultSessionService`
- [x] 8.2 Escrever testes unitários para `JdbcSessionRepository` e `JdbcSessionMessageRepository` (com banco embarcado ou mocks)
- [x] 8.3 Escrever testes de integração para `SessionController` (MockMvc)
- [x] 8.4 Escrever teste de integração para `ChatController` com `sessionId` — validar persistência e carregamento de histórico
- [x] 8.5 Escrever teste de regressão para `ChatController` sem `sessionId` — garantir comportamento stateless inalterado
