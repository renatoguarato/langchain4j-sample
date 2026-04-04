package com.example.generativechat.rag;

import com.example.generativechat.exception.DocumentIngestionException;
import com.example.generativechat.exception.ResourceNotFoundException;
import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class PgVectorStore {

    private static final RowMapper<StoredDocument> DOCUMENT_ROW_MAPPER = (rs, rowNum) -> new StoredDocument(
            rs.getLong("id"),
            rs.getString("filename"),
            rs.getString("content_type"),
            rs.getString("source"),
            rs.getInt("chunk_count"),
            rs.getTimestamp("created_at").toInstant()
    );

    private final JdbcTemplate jdbcTemplate;

    public PgVectorStore(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Transactional
    public StoredDocument saveDocument(String filename, String contentType, String source, List<String> chunks, List<List<Float>> embeddings) {
        if (chunks.isEmpty()) {
            throw new DocumentIngestionException("Nenhum conteudo textual foi extraido para indexacao.");
        }

        Instant createdAt = Instant.now();
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    "insert into knowledge_document(filename, content_type, source, created_at) values (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS
            );
            statement.setString(1, filename);
            statement.setString(2, contentType);
            statement.setString(3, source);
            statement.setTimestamp(4, Timestamp.from(createdAt));
            return statement;
        }, keyHolder);

        Number key = keyHolder.getKey();
        if (key == null) {
            throw new DocumentIngestionException("Falha ao persistir o documento indexado.");
        }

        long documentId = key.longValue();
        for (int i = 0; i < chunks.size(); i++) {
            String chunk = chunks.get(i);
            String embedding = toVectorLiteral(embeddings.get(i));
            jdbcTemplate.update(
                    "insert into knowledge_chunk(document_id, chunk_index, content, embedding, created_at) values (?, ?, ?, CAST(? AS vector), ?)",
                    documentId,
                    i,
                    chunk,
                    embedding,
                    Timestamp.from(createdAt)
            );
        }

        return new StoredDocument(documentId, filename, contentType, source, chunks.size(), createdAt);
    }

    public List<StoredDocument> listDocuments() {
        return jdbcTemplate.query("""
                select kd.id,
                       kd.filename,
                       kd.content_type,
                       kd.source,
                       count(kc.id) as chunk_count,
                       kd.created_at
                from knowledge_document kd
                left join knowledge_chunk kc on kc.document_id = kd.id
                group by kd.id, kd.filename, kd.content_type, kd.source, kd.created_at
                order by kd.created_at desc
                """, DOCUMENT_ROW_MAPPER);
    }

    @Transactional
    public void deleteDocument(long id) {
        int deleted = jdbcTemplate.update("delete from knowledge_document where id = ?", id);
        if (deleted == 0) {
            throw new ResourceNotFoundException("Documento nao encontrado para exclusao: " + id);
        }
    }

    public List<RagChunk> searchSimilar(List<Float> embedding, int topK, double minScore) {
        String vector = toVectorLiteral(embedding);
        return jdbcTemplate.query("""
                select kd.id as document_id,
                       kd.filename,
                       kc.chunk_index,
                       kc.content,
                       1 - (kc.embedding <=> CAST(? AS vector)) as score
                from knowledge_chunk kc
                join knowledge_document kd on kd.id = kc.document_id
                where 1 - (kc.embedding <=> CAST(? AS vector)) >= ?
                order by kc.embedding <=> CAST(? AS vector)
                limit ?
                """,
                (rs, rowNum) -> new RagChunk(
                        rs.getLong("document_id"),
                        rs.getString("filename"),
                        rs.getInt("chunk_index"),
                        rs.getString("content"),
                        rs.getDouble("score")
                ),
                vector,
                vector,
                minScore,
                vector,
                topK
        );
    }

    public boolean isVectorExtensionReady() {
        Integer count = jdbcTemplate.queryForObject(
                "select count(*) from pg_extension where extname = 'vector'",
                Integer.class
        );
        return count != null && count > 0;
    }

    public boolean isDatabaseReady() {
        Integer value = jdbcTemplate.queryForObject("select 1", Integer.class);
        return value != null && value == 1;
    }

    private String toVectorLiteral(List<Float> values) {
        StringBuilder builder = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(values.get(i));
        }
        return builder.append(']').toString();
    }
}
