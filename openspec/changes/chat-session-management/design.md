## Context

A aplicação é uma API REST Spring Boot 3.5 com Java 21 que expõe um endpoint de chat completions consumindo modelos LLM via LangChain4j. Atualmente é stateless — o cliente envia o histórico completo a cada requisição. O banco PostgreSQL 16 (com pgvector) já está provisionado e o starter `spring-boot-starter-jdbc` já está no classpath. Não há framework ORM (JPA/Hibernate); o acesso a dados é feito via JDBC.

O projeto segue uma estrutura de pacotes bem definida: `controller`, `dto`, `service`, `config`, `exception`, `mapper`, `rag`.

## Goals / Non-Goals

**Goals:**
- Permitir criar, listar, obter, atualizar e deletar sessões de conversa
- Persistir mensagens (user + assistant) vinculadas a uma sessão
- Carregar histórico da sessão automaticamente quando `sessionId` for fornecido no request de completions
- Manter retrocompatibilidade total com clientes que não usam sessão
- Paginação na listagem de sessões

**Non-Goals:**
- Autenticação/autorização de usuários (multi-tenancy fica para uma futura iteração)
- Limite de mensagens por sessão ou TTL automático
- Streaming/SSE de respostas
- Busca textual no conteúdo das mensagens
- Migração de dados existentes (não há histórico a migrar)

## Decisions

### 1. Persistência com Spring JDBC (JdbcTemplate)
**Escolha**: Usar `JdbcTemplate` diretamente para as novas tabelas.
**Alternativas consideradas**:
- Spring Data JPA: adicionaria Hibernate como dependência, incompatível com o padrão atual do projeto que já usa JDBC puro.
- Spring Data JDBC: menos boilerplate que JdbcTemplate, mas o projeto já estabeleceu o padrão JdbcTemplate e não usa Spring Data.

**Rationale**: Mantém consistência com o padrão existente, zero dependências novas.

### 2. Schema das tabelas

```sql
CREATE TABLE chat_session (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title VARCHAR(255),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE TABLE chat_message (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    session_id UUID NOT NULL REFERENCES chat_session(id) ON DELETE CASCADE,
    role VARCHAR(20) NOT NULL,
    content TEXT NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);

CREATE INDEX idx_chat_message_session_id_created_at ON chat_message(session_id, created_at);
```

**Rationale**: UUID como PK evita exposição de sequenciais. `ON DELETE CASCADE` garante limpeza atômica ao deletar sessão. Índice composto acelera a query de histórico ordenado.

### 3. Estrutura de pacotes

Novo pacote `session` contendo:
- `SessionController` — endpoints REST
- `SessionService` / `DefaultSessionService` — lógica de negócio
- `SessionRepository` / `JdbcSessionRepository` — acesso a dados
- DTOs: `CreateSessionRequest`, `UpdateSessionRequest`, `SessionResponse`, `SessionPageResponse`, `SessionMessageResponse`

**Rationale**: Segue o padrão de separação já existente no projeto (controller/service/repository). Pacote próprio evita poluir os existentes.

### 4. Integração com ChatCompletionRequest

O campo `sessionId` (UUID, opcional) é adicionado ao record `ChatCompletionRequest`. No `DefaultChatService.generate()`:
1. Se `sessionId` != null, busca a sessão (404 se não encontrada)
2. Carrega mensagens da sessão e prepende ao array de mensagens do request
3. Gera a resposta normalmente
4. Persiste a mensagem do usuário (última do array original) e a resposta do assistant na sessão
5. Atualiza `updated_at` da sessão

**Alternativa considerada**: Separar em um endpoint `/sessions/{id}/completions` — descartado para manter o contrato existente de `/chat/completions` e evitar duplicação de lógica.

### 5. Migração de schema via arquivo SQL

Arquivo `schema.sql` ou Flyway. O projeto não usa Flyway atualmente, mas como a complexidade é baixa (2 tabelas), um script SQL executado via `spring.sql.init` é suficiente para o momento.

**Rationale**: Não introduz ferramenta de migração para uma mudança simples. Pode-se adotar Flyway futuramente.

### 6. Paginação na listagem

Implementação manual com LIMIT/OFFSET no SQL, retornando um DTO customizado com `content`, `page`, `size`, `totalElements`, `totalPages`.

**Alternativa**: Spring Data `Pageable` — descartado pois não usamos Spring Data.

## Risks / Trade-offs

- **[Crescimento ilimitado de mensagens por sessão]** → Mitigação: documentar que limite pode ser adicionado futuramente; por ora o LLM tem limite de contexto natural que impede envio de históricos extremamente longos (o client pode paginar).
- **[Carga de histórico completo em memória]** → Mitigação: para sessões muito longas, considerar limit nos N últimos mensagens. Inicialmente aceitável para o caso de uso previsto.
- **[Sem autenticação — qualquer client acessa qualquer sessão]** → Mitigação: aceito como non-goal desta iteração; próxima mudança pode adicionar ownership.
- **[Schema migration manual]** → Mitigação: script SQL idempotente (CREATE IF NOT EXISTS) para evitar falhas em redeploy.

## Open Questions

- Definir se o título da sessão deve ser auto-gerado a partir da primeira mensagem caso não fornecido (nice-to-have, pode ser iteração futura).
