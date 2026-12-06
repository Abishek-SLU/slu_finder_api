
package com.app.service;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.dao.MessageDAO;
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
public class MessageService implements IMessageService {

	private final ConversationRepository conversationRepository;
	private final FriendRequestRepository friendRequestRepository;
	private final MessageRepository messageRepository;
	private final UserRepository userRepository;
	private final MessageDAO messageDAO;

	public MessageService(ConversationRepository conversationRepository,
			FriendRequestRepository friendRequestRepository, MessageRepository messageRepository,
			UserRepository userRepository, MessageDAO messageDAO) {

		this.conversationRepository = conversationRepository;
		this.friendRequestRepository = friendRequestRepository;
		this.messageRepository = messageRepository;
		this.userRepository = userRepository;
		this.messageDAO = messageDAO;
	}

	private User getLoggedInUser(String userName) {

		if (userName == null || userName.trim().isEmpty()) {
			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login first");
		}

		User user = userRepository.findByUserName(userName)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "User not found"));

		if (user.getStatus() != Status.ACTIVE || user.getDeletedOn() != null) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is not active");
		}

		return user;
	}

	private void validateFriendship(FriendRequest friend, UUID currentUserId) {

		boolean participant = friend.getSenderId().equals(currentUserId)
				|| friend.getReceiverId().equals(currentUserId);

		if (!participant) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You cannot access this conversation");
		}

		if (!"ACCEPTED".equals(friend.getStatus())) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Friend request must be accepted first");
		}

		UUID otherUserId = friend.getSenderId().equals(currentUserId) ? friend.getReceiverId() : friend.getSenderId();

		User otherUser = userRepository.findById(otherUserId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Other student is not available"));

		if (otherUser.getStatus() != Status.ACTIVE || otherUser.getDeletedOn() != null) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Other student is not active");
		}
	}

	private Conversation getAuthorizedConversation(UUID conversationId, UUID currentUserId) {

		if (conversationId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Conversation ID is required");
		}

		Conversation conversation = conversationRepository.findById(conversationId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Conversation not found"));

		FriendRequest friend = friendRequestRepository.findById(conversation.getFriendRequestId())
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Friend relationship not found"));

		validateFriendship(friend, currentUserId);

		return conversation;
	}

	@Override
	@Transactional
	public Conversation startConversation(String userName, UUID friendRequestId) {

		User user = getLoggedInUser(userName);

		if (friendRequestId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Friend request ID is required");
		}

		FriendRequest friend = friendRequestRepository.findById(friendRequestId)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Friend request not found"));

		validateFriendship(friend, user.getId());

		// Return existing conversation if already created
		return conversationRepository.findByFriendRequestId(friendRequestId).orElseGet(() -> {

			Conversation conversation = new Conversation();

			conversation.setFriendRequestId(friendRequestId);

			return conversationRepository.save(conversation);
		});
	}

	@Override
	@Transactional
	public MessageDTO sendMessage(String userName, UUID conversationId, String messageText) {

		User user = getLoggedInUser(userName);

		getAuthorizedConversation(conversationId, user.getId());

		if (messageText == null || messageText.trim().isEmpty()) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message cannot be empty");
		}

		String cleanedMessage = messageText.trim();

		if (cleanedMessage.length() > 2000) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Message cannot exceed 2000 characters");
		}

		Message message = new Message();

		message.setConversationId(conversationId);
		message.setSenderId(user.getId());
		message.setMessageText(cleanedMessage);

		Message saved = messageRepository.save(message);

		MessageDTO dto = new MessageDTO();

		dto.setMessageId(saved.getId());
		dto.setConversationId(saved.getConversationId());
		dto.setSenderId(saved.getSenderId());
		dto.setSenderName(user.getFullName());
		dto.setSenderUserName(user.getUserName());
		dto.setMessageText(saved.getMessageText());
		dto.setCreatedOn(saved.getCreatedOn());

		return dto;
	}

	@Override
	@Transactional(readOnly = true)
	public List<MessageDTO> getMessages(String userName, UUID conversationId) {

		User user = getLoggedInUser(userName);

		getAuthorizedConversation(conversationId, user.getId());

		return messageDAO.getMessages(conversationId);
	}

	@Override
	@Transactional(readOnly = true)
	public List<ConversationDTO> getConversations(String userName) {

		User user = getLoggedInUser(userName);

		return messageDAO.getConversations(user.getId());
	}
}
