# Feature Specification: Conversation Sessions

**Feature Branch**: `001-conversation-sessions`

**Created**: 2026-06-17

**Status**: Draft

**Input**: User description: "Criar e reutilizar sessões de conversa, para continuar interações anteriores mantendo o contexto das mensagens já trocadas."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Continuar conversa existente (Priority: P1)

Um cliente inicia uma conversa e, em uma chamada subsequente, reutiliza a mesma sessão para manter o contexto das mensagens anteriores.

**Why this priority**: Esta funcionalidade é essencial para tornar o chat coerente entre etapas, especialmente em fluxos de RAG onde a sequência de mensagens define o contexto.

**Independent Test**: Enviar uma requisição de chat sem `sessionId`, obter `sessionId` na resposta, em seguida enviar outra requisição com o mesmo `sessionId` e verificar que a resposta leva em conta as mensagens anteriores.

**Acceptance Scenarios**:

1. **Given** que o cliente ainda não tem uma sessão ativa, **When** ele envia uma requisição de chat sem `sessionId`, **Then** o sistema cria uma nova sessão, responde à mensagem e retorna `sessionId`.
2. **Given** que existe uma sessão válida com histórico de mensagens, **When** o cliente envia nova mensagem usando esse `sessionId`, **Then** o sistema responde com base no contexto acumulado da sessão.

---

### User Story 2 - Reusar sessão por ID (Priority: P2)

Um cliente pode reusar uma sessão existente a partir de um identificador persistente para continuar uma conversa anterior.

**Why this priority**: Reutilizar sessões garante continuidade entre chamadas, reduz redundância e melhora a experiência de conversas longas.

**Independent Test**: Confirmar que uma segunda requisição com `sessionId` válido retorna o histórico anterior e não cria uma nova sessão diferente.

**Acceptance Scenarios**:

1. **Given** uma sessão existente com `sessionId`, **When** o cliente faz uma nova requisição de chat usando esse `sessionId`, **Then** o sistema não cria uma sessão nova e usa o histórico correto para gerar a resposta.

---

### User Story 3 - Rejeitar sessão inválida com mensagem clara (Priority: P3)

Se o cliente informar um `sessionId` desconhecido ou malformado, o sistema informa o erro de forma clara e sem continuar a conversa.

**Why this priority**: É importante evitar comportamentos confusos ou dados inconsistentes quando um identificador de sessão inválido é usado.

**Independent Test**: Enviar uma requisição de chat com `sessionId` inválido e verificar que retorna um erro de validação apropriado.

**Acceptance Scenarios**:

1. **Given** um `sessionId` que não existe, **When** o cliente envia uma requisição de chat, **Then** o sistema responde com erro de validação e não cria ou associa a sessão.

---

### Edge Cases

- O cliente envia `sessionId` válido, mas a sessão não possui mensagens anteriores.
- O histórico de mensagens cresce demais para o contexto do modelo; o sistema deve manter a sessão e aplicar corte estratégico ao histórico se necessário.
- O mesmo `sessionId` é enviado por múltiplos clientes simultaneamente; o sistema deve tratar cada sessão como um fluxo único e serializável.
- O `sessionId` é enviado em formato malformado ou vazio.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: O sistema MUST criar uma nova sessão de conversa quando uma requisição de chat chega sem `sessionId`.
- **FR-002**: O sistema MUST retornar um `sessionId` exclusivo junto com a primeira resposta de chat.
- **FR-003**: O sistema MUST preservar o histórico de mensagens por sessão e reaplicar esse contexto em chamadas subsequentes que forneçam o mesmo `sessionId`.
- **FR-004**: O sistema MUST aceitar um `sessionId` existente para continuar a conversa anterior sem perder o contexto acumulado.
- **FR-005**: O sistema MUST retornar informações de metadata da sessão, incluindo `sessionId`, `createdAt` e `lastUsedAt`, nas respostas de criação e reutilização.
- **FR-006**: O sistema MUST rejeitar `sessionId` inválidos ou desconhecidos com uma mensagem de erro clara e um status de falha apropriado.
- **FR-007**: O sistema MUST manter as responsabilidades de sessão separadas da lógica principal de geração de chat e de ingestão de documentos.

### Key Entities *(include if feature involves data)*

- **Conversation Session**: representa uma sessão de chat reutilizável, com atributos como `sessionId`, `createdAt`, `lastUsedAt` e histórico de mensagens.
- **Chat Message**: representa cada par `role`/`content` trocado na sessão, incluindo timestamps e relativo à mesma `Conversation Session`.
- **Session Request**: representa o payload de requisição de chat que pode incluir `messages` e um `sessionId` opcional para reuso.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: 100% das requisições de chat iniciadas sem `sessionId` criam uma nova sessão e retornam `sessionId` na resposta.
- **SC-002**: 95% das requisições subsequentes com `sessionId` válido produzem respostas que incorporam claramente o contexto das mensagens anteriores.
- **SC-003**: O tempo de resposta para criação ou reutilização de sessão permanece aceitável, idealmente abaixo de 2 segundos sob carga normal de desenvolvimento.
- **SC-004**: Requisições com `sessionId` inválido ou desconhecido retornam erro de validação imediato, sem criar sessão silenciosamente.
- **SC-005**: O recurso de sessão está documentado e testável por meio de chamadas ao endpoint de chat existentes com o mesmo `sessionId`.

## Assumptions

- O projeto irá estender o endpoint de chat existente em vez de criar um serviço de sessão separado.
- Não há autenticação de usuário ou isolamento multi-tenant explícito dentro deste recurso; sessões são identificadas apenas por `sessionId` gerado pelo servidor.
- O histórico de sessão pode ser aparado ou resumido para se ajustar aos limites do prompt do modelo sem falhar a criação ou reutilização da sessão.
- A persistência de sessão será compatível com a arquitetura atual e com PostgreSQL/pgvector, sem exigir mudanças de infraestrutura fora do reuso das tabelas existentes.
- A sessão é mantida como contexto de conversa; não é necessário suportar recuperação completa de histórico de longas sessões além do prompt ativo.
