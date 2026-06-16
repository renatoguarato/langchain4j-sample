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

create table if not exists chat_session (
    id          uuid primary key,
    created_at  timestamp with time zone not null default now()
);

create table if not exists chat_message (
    id          bigserial primary key,
    session_id  uuid not null references chat_session(id) on delete cascade,
    role        varchar(16) not null,
    content     text not null,
    position    integer not null,
    created_at  timestamp with time zone not null default now()
);

create index if not exists idx_chat_message_session
    on chat_message(session_id, position);
