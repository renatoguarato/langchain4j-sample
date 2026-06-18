create extension if not exists vector;

create table if not exists knowledge_document (
    id bigserial primary key,
    filename varchar(255) not null,
    content_type varchar(100) not null,
    source varchar(255) not null,
    created_at timestamp with time zone not null
);

create table if not exists knowledge_chunk (
    id bigserial primary key,
    document_id bigint not null references knowledge_document(id) on delete cascade,
    chunk_index integer not null,
    content text not null,
    embedding vector(768) not null,
    created_at timestamp with time zone not null
);

create index if not exists idx_knowledge_chunk_document on knowledge_chunk(document_id);
create index if not exists idx_knowledge_chunk_embedding_hnsw
    on knowledge_chunk using hnsw (embedding vector_cosine_ops);

-- Chat Session Tables
create table if not exists chat_sessions (
    id uuid primary key,
    title varchar(255),
    description text,
    created_at timestamp with time zone not null,
    last_activity_at timestamp with time zone not null
);

create table if not exists chat_messages (
    id uuid primary key,
    session_id uuid not null references chat_sessions(id) on delete cascade,
    role varchar(50) not null,
    content text not null,
    token_usage_json jsonb,
    created_at timestamp with time zone not null
);

create index if not exists idx_chat_messages_session_created
    on chat_messages(session_id, created_at);
