
package com.app.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.dao.FriendRequestDAO;
import com.app.dao.StudentSafetyDAO;
import com.app.dto.FriendRequestDTO;
import com.app.entity.FriendRequest;
import com.app.entity.User;
import com.app.enumeration.Status;
import com.app.repository.FriendRequestRepository;
import com.app.repository.UserRepository;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class FriendRequestService implements IFriendRequestService {

	@Autowired
	private FriendRequestRepository friendRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private FriendRequestDAO friendDAO;

	@Autowired
	private StudentSafetyDAO safetyDAO;

	@javax.persistence.PersistenceContext(unitName = "entityManagerFactory")
	private javax.persistence.EntityManager entityManager;

	private User getLoggedInUser(String username) {

		User user = userRepository.findByUserName(username)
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

	private FriendRequest lockRequest(UUID requestId, UUID actorId) {

		FriendRequest request = getRequest(requestId);

		if (!actorId.equals(request.getSenderId()) && !actorId.equals(request.getReceiverId())) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not part of this relationship");
		}

		safetyDAO.lockUsers(request.getSenderId(), request.getReceiverId());

		entityManager.refresh(request);

		if (!actorId.equals(request.getSenderId()) && !actorId.equals(request.getReceiverId())) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You are not part of this relationship");
		}

		safetyDAO.requireNotBlocked(request.getSenderId(), request.getReceiverId());

		return request;
	}

	@Override
	public FriendRequest sendRequest(String username, UUID receiverId) {

		User sender = getLoggedInUser(username);

		if (receiverId == null || sender.getId().equals(receiverId)) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid receiver");
		}

		safetyDAO.lockUsers(sender.getId(), receiverId);

		safetyDAO.requireNotBlocked(sender.getId(), receiverId);

		if (!safetyDAO.isProfileVisible(receiverId)) {

			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Student is unavailable");
		}

		UUID lowId;
		UUID highId;

		if (sender.getId().toString().compareTo(receiverId.toString()) < 0) {

			lowId = sender.getId();
			highId = receiverId;

		} else {

			lowId = receiverId;
			highId = sender.getId();
		}

		Optional<FriendRequest> existing = friendRepository.findByUserLowIdAndUserHighId(lowId, highId);

		if (existing.isPresent()) {

			FriendRequest request = existing.get();

			if ("CANCELLED".equals(request.getStatus())) {

				request.setSenderId(sender.getId());
				request.setReceiverId(receiverId);
				request.setStatus("PENDING");

				return friendRepository.save(request);
			}

			throw new ResponseStatusException(HttpStatus.CONFLICT, "A relationship already exists");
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
	public FriendRequest acceptRequest(String username, UUID requestId) {

		User user = getLoggedInUser(username);

		FriendRequest request = lockRequest(requestId, user.getId());

		if (!request.getReceiverId().equals(user.getId())) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only receiver can accept request");
		}

		requireStatus(request, "PENDING");

		request.setStatus("ACCEPTED");

		return friendRepository.save(request);
	}

	@Override
	public FriendRequest rejectRequest(String username, UUID requestId) {

		User user = getLoggedInUser(username);

		FriendRequest request = lockRequest(requestId, user.getId());

		if (!request.getReceiverId().equals(user.getId())) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only receiver can reject request");
		}

		requireStatus(request, "PENDING");

		request.setStatus("REJECTED");

		return friendRepository.save(request);
	}

	@Override
	public FriendRequest cancelRequest(String username, UUID requestId) {

		User user = getLoggedInUser(username);

		FriendRequest request = lockRequest(requestId, user.getId());

		if (!request.getSenderId().equals(user.getId())) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only sender can cancel request");
		}

		requireStatus(request, "PENDING");

		request.setStatus("CANCELLED");

		return friendRepository.save(request);
	}

	@Override
	public FriendRequest removeConnection(String username, UUID requestId) {

		User user = getLoggedInUser(username);

		FriendRequest request = lockRequest(requestId, user.getId());

		requireStatus(request, "ACCEPTED");

		request.setStatus("CANCELLED");

		return friendRepository.save(request);
	}

	@Override
	@Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
	public List<FriendRequestDTO> getIncomingRequests(String username) {

		User user = getLoggedInUser(username);

		return friendDAO.getIncomingRequests(user.getId());
	}

	@Override
	@Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
	public List<FriendRequestDTO> getOutgoingRequests(String username) {

		User user = getLoggedInUser(username);

		return friendDAO.getOutgoingRequests(user.getId());
	}

	@Override
	@Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
	public List<FriendRequestDTO> getConnections(String username) {

		User user = getLoggedInUser(username);

		return friendDAO.getConnections(user.getId());
	}
}
