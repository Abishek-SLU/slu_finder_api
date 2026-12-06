
package com.app.service;

import java.util.List;
import java.util.UUID;

import com.app.dto.FriendRequestDTO;
import com.app.entity.FriendRequest;

public interface IFriendRequestService {

	FriendRequest sendRequest(String userName, UUID receiverId);

	FriendRequest acceptRequest(String userName, UUID requestId);

	FriendRequest rejectRequest(String userName, UUID requestId);

	FriendRequest cancelRequest(String userName, UUID requestId);

	FriendRequest removeConnection(String userName, UUID requestId);

	List<FriendRequestDTO> getIncomingRequests(String userName);

	List<FriendRequestDTO> getOutgoingRequests(String userName);

	List<FriendRequestDTO> getConnections(String userName);
}
