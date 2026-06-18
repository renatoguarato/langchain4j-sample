## Why

Hoje o endpoint `POST /api/v1/chat/completions` é stateless — o cliente precisa enviar todas as mensagens da conversa em cada requisição. Isso gera payload desnecessariamente grande conforme a conversa cresce, não permite retomar interações anteriores sem que o front-end persista o histórico localmente, e impossibilita recursos como listagem de conversas passadas. Sessões de chat persistentes resolvem esses problemas, centralizando o histórico no servidor e oferecendo continuidade real da conversa.

## What Changes

- Novo recurso de **sessão de chat** (`session`): criar, listar, obter e deletar sessões.
- Persistência automática de cada mensagem enviada (user) e recebida (assistant) no banco PostgreSQL já existente.
- Endpoint de completions aceita um `sessionId` opcional: quando fornecido, carrega o histórico da sessão e anexa a nova interação automaticamente.
- Manutenção de retrocompatibilidade: requisições sem `sessionId` continuam funcionando como hoje (stateless).
- Novos endpoints REST para gerenciar sessões e consultar histórico de mensagens.

## Capabilities

### New Capabilities
- `chat-sessions`: Gerenciamento de sessões de conversa (CRUD) e persistência de mensagens vinculadas à sessão.

### Modified Capabilities
<!-- Nenhuma capability existente tem requisitos alterados. O endpoint de completions ganha comportamento adicional (sessionId opcional), mas a interface stateless permanece inalterada. -->

## Impact

- **Banco de dados**: novas tabelas `chat_session` e `chat_message` no PostgreSQL (`generative_chat`).
- **API**: novos endpoints sob `/api/v1/chat/sessions`; campo opcional `sessionId` adicionado ao request body de `/api/v1/chat/completions`.
- **Código**: nova camada de serviço e repositório para sessões/mensagens; alteração no `ChatController` e `DefaultChatService` para integração com sessão.
- **Dependências**: nenhuma dependência adicional necessária (Spring JDBC já está no classpath).
