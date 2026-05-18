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

create table if not exists conversation_session (
    id uuid primary key,
    status varchar(32) not null,
    title varchar(255),
    created_at timestamp with time zone not null,
    updated_at timestamp with time zone not null
);

create table if not exists conversation_message (
    id bigserial primary key,
    session_id uuid not null references conversation_session(id),
    sequence_number integer not null,
    role varchar(32) not null,
    content text not null,
    status varchar(32) not null,
    failure_reason varchar(255),
    created_at timestamp with time zone not null,
    unique (session_id, sequence_number)
);

create table if not exists assistant_response_metadata (
    message_id bigint primary key references conversation_message(id) on delete cascade,
    provider varchar(100) not null,
    model varchar(255) not null,
    finish_reason varchar(100),
    input_tokens integer,
    output_tokens integer,
    total_tokens integer,
    retrieval_used boolean not null,
    sources jsonb not null default '[]'::jsonb,
    created_at timestamp with time zone not null
);

create index if not exists idx_conversation_message_session_order
    on conversation_message(session_id, sequence_number);
create index if not exists idx_conversation_session_updated
    on conversation_session(updated_at);
