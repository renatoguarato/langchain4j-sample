package com.example.generativechat.persistence;

import java.util.Optional;
import java.util.UUID;

public interface ConversationSessionRepository {

    ConversationSessionRecord create(String title);

    Optional<ConversationSessionRecord> findById(UUID id);

    ConversationSessionRecord touch(UUID id);
}
