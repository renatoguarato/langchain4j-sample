package com.example.generativechat.mapper;

import com.example.generativechat.dto.ChatSessionHistoryResponse;
import com.example.generativechat.dto.ChatSessionMessageResponse;
import com.example.generativechat.dto.ChatSessionResponse;
import com.example.generativechat.dto.RagSourceResponse;
import com.example.generativechat.persistence.AssistantResponseMetadataRecord;
import com.example.generativechat.persistence.ConversationMessageRecord;
import com.example.generativechat.persistence.ConversationSessionRecord;
import com.example.generativechat.persistence.SourceSnapshotRecord;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.stereotype.Component;

@Component
public class ConversationSessionMapper {

    public ChatSessionResponse toSessionResponse(ConversationSessionRecord session) {
        return new ChatSessionResponse(
                session.id(),
                session.status().name(),
                session.title(),
                session.createdAt(),
                session.updatedAt(),
                session.messageCount()
        );
    }

    public ChatSessionHistoryResponse toHistoryResponse(
            ConversationSessionRecord session,
            List<ConversationMessageRecord> messages,
            List<AssistantResponseMetadataRecord> metadata
    ) {
        Map<Long, AssistantResponseMetadataRecord> metadataByMessageId = metadata.stream()
                .collect(Collectors.toMap(AssistantResponseMetadataRecord::messageId, Function.identity()));
        return new ChatSessionHistoryResponse(
                toSessionResponse(session),
                messages.stream()
                        .map(message -> toMessageResponse(message, metadataByMessageId.get(message.id())))
                        .toList()
        );
    }

    private ChatSessionMessageResponse toMessageResponse(
            ConversationMessageRecord message,
            AssistantResponseMetadataRecord metadata
    ) {
        return new ChatSessionMessageResponse(
                message.role(),
                message.content(),
                message.sequenceNumber(),
                message.status().name(),
                message.failureReason(),
                message.createdAt(),
                metadata != null ? metadata.retrievalUsed() : null,
                metadata != null ? toSources(metadata.sources()) : List.of()
        );
    }

    public List<SourceSnapshotRecord> toSourceSnapshots(List<RagSourceResponse> sources) {
        if (sources == null) {
            return List.of();
        }
        return sources.stream()
                .map(source -> new SourceSnapshotRecord(
                        source.documentId(),
                        source.filename(),
                        source.chunkIndex(),
                        source.score(),
                        source.contentPreview()
                ))
                .toList();
    }

    private List<RagSourceResponse> toSources(List<SourceSnapshotRecord> sources) {
        if (sources == null) {
            return List.of();
        }
        return sources.stream()
                .map(source -> new RagSourceResponse(
                        source.documentId(),
                        source.filename(),
                        source.chunkIndex(),
                        source.score(),
                        source.contentPreview()
                ))
                .toList();
    }
}
