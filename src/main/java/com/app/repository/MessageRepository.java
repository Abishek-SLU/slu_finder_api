
package com.app.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.app.config.WriteableRepository;
import com.app.entity.Message;

public interface MessageRepository
        extends WriteableRepository<Message, UUID> {

    List<Message>
        findByConversationIdOrderByCreatedOnAscIdAsc(
            UUID conversationId);

    Optional<Message>
        findByConversationIdAndSenderIdAndClientMessageId(
            UUID conversationId,
            UUID senderId,
            UUID clientMessageId);
}
