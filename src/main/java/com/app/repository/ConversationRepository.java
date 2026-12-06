
package com.app.repository;

import java.util.Optional;
import java.util.UUID;

import com.app.config.WriteableRepository;
import com.app.entity.Conversation;

public interface ConversationRepository extends WriteableRepository<Conversation, UUID> {

	Optional<Conversation> findByFriendRequestId(UUID friendRequestId);
}
