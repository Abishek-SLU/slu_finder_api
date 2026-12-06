
package com.app.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.dao.FriendRequestDAO;
import com.app.dto.FriendRequestDTO;
import com.app.entity.FriendRequest;
import com.app.entity.User;
import com.app.enumeration.Status;
import com.app.repository.FriendRequestRepository;
import com.app.repository.UserRepository;

@Service
public class FriendRequestService implements IFriendRequestService {

	private final FriendRequestRepository friendRepository;
	private final UserRepository userRepository;
	private final FriendRequestDAO friendDAO;

	public FriendRequestService(FriendRequestRepository friendRepository, UserRepository userRepository,
			FriendRequestDAO friendDAO) {

		this.friendRepository = friendRepository;
		this.userRepository = userRepository;
		this.friendDAO = friendDAO;
	}

	private User getLoggedInUser(String userName) {

		if (userName == null || userName.trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login first");
		}

		User user = userRepository.findByUserName(userName)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

		if (user.getDeletedOn() != null || user.getStatus() != Status.ACTIVE) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is not active");
		}

		return user;
	}

	private FriendRequest getRequest(UUID requestId) {

		return friendRepository.findById(requestId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Friend request not found"));
	}

	private void requireStatus(FriendRequest request, String expectedStatus) {

		if (!expectedStatus.equals(request.getStatus())) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "Invalid friend request status");
		}
	}

	@Override
	@Transactional
	public FriendRequest sendRequest(String userName, UUID receiverId) {

		User sender = getLoggedInUser(userName);

		if (receiverId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Receiver ID is required");
		}

		if (sender.getId().equals(receiverId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot send a request to yourself");
		}

		User receiver = userRepository.findById(receiverId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not found"));

		if (receiver.getDeletedOn() != null || receiver.getStatus() != Status.ACTIVE) {

			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student not available");
		}

		String senderText = sender.getId().toString();
		String receiverText = receiverId.toString();

		// Match MySQL LEAST/GREATEST UUID string ordering
		UUID lowId;
		UUID highId;

		if (senderText.compareTo(receiverText) < 0) {
			lowId = sender.getId();
			highId = receiverId;
		} else {
			lowId = receiverId;
			highId = sender.getId();
		}

		Optional<FriendRequest> existing = friendRepository.findByUserLowIdAndUserHighId(lowId, highId);

		if (existing.isPresent()) {

			FriendRequest request = existing.get();

			// Allow a new request after a cancellation.
			if ("CANCELLED".equals(request.getStatus())) {

				request.setSenderId(sender.getId());
				request.setReceiverId(receiverId);
				request.setStatus("PENDING");

				return friendRepository.save(request);
			}

			// Rejected requests remain closed to avoid
			// repeated unwanted requests.
			throw new ResponseStatusException(HttpStatus.CONFLICT,
					"A relationship already exists between these students");
		}

		FriendRequest request = new FriendRequest();

		request.setSenderId(sender.getId());
		request.setReceiverId(receiverId);
		request.setUserLowId(lowId);
		request.setUserHighId(highId);
		request.setStatus("PENDING");

		return friendRepository.save(request);
	}

	@Override
	@Transactional
	public FriendRequest acceptRequest(String userName, UUID requestId) {

		User user = getLoggedInUser(userName);
		FriendRequest request = getRequest(requestId);

		if (!request.getReceiverId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only receiver can accept request");
		}

		requireStatus(request, "PENDING");

		request.setStatus("ACCEPTED");

		return friendRepository.save(request);
	}

	@Override
	@Transactional
	public FriendRequest rejectRequest(String userName, UUID requestId) {

		User user = getLoggedInUser(userName);
		FriendRequest request = getRequest(requestId);

		if (!request.getReceiverId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only receiver can reject request");
		}

		requireStatus(request, "PENDING");

		request.setStatus("REJECTED");

		return friendRepository.save(request);
	}

	@Override
	@Transactional
	public FriendRequest cancelRequest(String userName, UUID requestId) {

		User user = getLoggedInUser(userName);
		FriendRequest request = getRequest(requestId);

		if (!request.getSenderId().equals(user.getId())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only sender can cancel request");
		}

		requireStatus(request, "PENDING");

		request.setStatus("CANCELLED");

		return friendRepository.save(request);
	}

	@Override
	@Transactional
	public FriendRequest removeConnection(String userName, UUID requestId) {

		User user = getLoggedInUser(userName);
		FriendRequest request = getRequest(requestId);

		boolean participant = request.getSenderId().equals(user.getId())
				|| request.getReceiverId().equals(user.getId());

		if (!participant) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not part of this connection");
		}

		requireStatus(request, "ACCEPTED");

		request.setStatus("CANCELLED");

		return friendRepository.save(request);
	}

	@Override
	@Transactional(readOnly = true)
	public List<FriendRequestDTO> getIncomingRequests(String userName) {

		User user = getLoggedInUser(userName);

		return friendDAO.getIncomingRequests(user.getId());
	}

	@Override
	@Transactional(readOnly = true)
	public List<FriendRequestDTO> getOutgoingRequests(String userName) {

		User user = getLoggedInUser(userName);

		return friendDAO.getOutgoingRequests(user.getId());
	}

	@Override
	@Transactional(readOnly = true)
	public List<FriendRequestDTO> getConnections(String userName) {

		User user = getLoggedInUser(userName);

		return friendDAO.getConnections(user.getId());
	}
}
