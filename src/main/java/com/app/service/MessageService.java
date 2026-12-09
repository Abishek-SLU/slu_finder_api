
package com.app.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.dao.MessageDAO;
import com.app.dao.StudentSafetyDAO;
import com.app.dto.ConversationDTO;
import com.app.dto.MessageDTO;
import com.app.entity.Conversation;
import com.app.entity.FriendRequest;
import com.app.entity.Message;
import com.app.entity.User;
import com.app.enumeration.Status;
import com.app.repository.ConversationRepository;
import com.app.repository.FriendRequestRepository;
import com.app.repository.MessageRepository;
import com.app.repository.UserRepository;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class MessageService implements IMessageService {

	@Autowired
	private ConversationRepository conversationRepository;

	@Autowired
	private FriendRequestRepository friendRequestRepository;

	@Autowired
	private MessageRepository messageRepository;

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private MessageDAO messageDAO;

	@Autowired
	private StudentSafetyDAO safetyDAO;

	@PersistenceContext(unitName = "entityManagerFactory")
	private EntityManager entityManager;

	private User getLoggedInUser(String username) {

		User user = userRepository.findByUserName(username)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

		if (user.getStatus() != Status.ACTIVE || user.getDeletedOn() != null) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is not active");
		}

		return user;
	}

	private void validateFriendship(FriendRequest friend, UUID currentUserId) {

		if (!friend.getSenderId().equals(currentUserId) && !friend.getReceiverId().equals(currentUserId)) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this conversation");
		}

		// Serialize message operations and blocking
		safetyDAO.lockUsers(friend.getSenderId(), friend.getReceiverId());

		entityManager.refresh(friend);

		if (!friend.getSenderId().equals(currentUserId) && !friend.getReceiverId().equals(currentUserId)) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this conversation");
		}

		safetyDAO.requireNotBlocked(friend.getSenderId(), friend.getReceiverId());

		if (!"ACCEPTED".equals(friend.getStatus())) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Friend request must be accepted first");
		}
	}

	private Conversation getAuthorizedConversation(UUID conversationId, UUID currentUserId) {

		if (conversationId == null) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conversation ID is required");
		}

		Conversation conversation = conversationRepository.findById(conversationId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));

		FriendRequest friend = friendRequestRepository.findById(conversation.getFriendRequestId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Relationship not found"));

		validateFriendship(friend, currentUserId);

		return conversation;
	}

	@Override
	public Conversation startConversation(String username, UUID friendRequestId) {

		User user = getLoggedInUser(username);

		FriendRequest friend = friendRequestRepository.findById(friendRequestId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Friend request not found"));

		validateFriendship(friend, user.getId());

		return conversationRepository.findByFriendRequestId(friendRequestId).orElseGet(() -> {

			Conversation conversation = new Conversation();

			conversation.setFriendRequestId(friendRequestId);

			return conversationRepository.saveAndFlush(conversation);
		});
	}

	@Override
	public MessageDTO sendMessage(String username, UUID conversationId, String messageText, UUID clientMessageId) {

		User user = getLoggedInUser(username);

		getAuthorizedConversation(conversationId, user.getId());

		if (clientMessageId == null) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Client message ID is required");
		}

		if (messageText == null || messageText.trim().isEmpty()) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message cannot be empty");
		}

		String cleanedMessage = messageText.trim();

		if (cleanedMessage.length() > 2000) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message cannot exceed 2000 characters");
		}

		Optional<Message> existing = messageRepository.findByConversationIdAndSenderIdAndClientMessageId(conversationId,
				user.getId(), clientMessageId);

		if (existing.isPresent()) {

			Message previous = existing.get();

			if (!previous.getMessageText().equals(cleanedMessage)) {

				throw new ResponseStatusException(HttpStatus.CONFLICT, "Message ID already used for different content");
			}

			return toDTO(previous, user);
		}

		Message message = new Message();

		message.setConversationId(conversationId);
		message.setSenderId(user.getId());
		message.setClientMessageId(clientMessageId);
		message.setMessageText(cleanedMessage);

		Message saved = messageRepository.saveAndFlush(message);

		return toDTO(saved, user);
	}

	@Override
	public List<MessageDTO> getMessages(String username, UUID conversationId) {

		User user = getLoggedInUser(username);

		getAuthorizedConversation(conversationId, user.getId());

		return messageDAO.getMessages(conversationId);
	}

	@Override
	@Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
	public List<ConversationDTO> getConversations(String username) {

		User user = getLoggedInUser(username);

		return messageDAO.getConversations(user.getId());
	}

	private MessageDTO toDTO(Message message, User user) {

		MessageDTO dto = new MessageDTO();

		dto.setMessageId(message.getId());

		dto.setConversationId(message.getConversationId());

		dto.setSenderId(message.getSenderId());

		dto.setSenderName(user.getFullName());

		dto.setSenderUserName(user.getUserName());

		dto.setMessageText(message.getMessageText());

		dto.setCreatedOn(message.getCreatedOn());

		return dto;
	}
}
