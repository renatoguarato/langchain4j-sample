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

-- Chat session management
create table if not exists chat_session (
    id uuid primary key default gen_random_uuid(),
    title varchar(255),
    created_at timestamp with time zone not null default now(),
    updated_at timestamp with time zone not null default now()
);

create table if not exists chat_message (
    id uuid primary key default gen_random_uuid(),
    session_id uuid not null references chat_session(id) on delete cascade,
    role varchar(20) not null,
    content text not null,
    created_at timestamp with time zone not null default now()
);

create index if not exists idx_chat_message_session_id_created_at on chat_message(session_id, created_at);
