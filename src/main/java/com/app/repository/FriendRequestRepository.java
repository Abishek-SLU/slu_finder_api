
package com.app.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.app.config.WriteableRepository;
import com.app.entity.FriendRequest;

public interface FriendRequestRepository extends WriteableRepository<FriendRequest, UUID> {

	Optional<FriendRequest> findByUserLowIdAndUserHighId(UUID userLowId, UUID userHighId);

	List<FriendRequest> findByReceiverIdAndStatus(UUID receiverId, String status);

	List<FriendRequest> findBySenderIdAndStatus(UUID senderId, String status);

	List<FriendRequest> findBySenderIdOrReceiverId(UUID senderId, UUID receiverId);
}
