
package com.app.service;

import java.util.List;
import java.util.UUID;

import com.app.dto.ConversationDTO;
import com.app.dto.MessageDTO;
import com.app.entity.Conversation;

public interface IMessageService {

	Conversation startConversation(String username, UUID friendRequestId);

	MessageDTO sendMessage(String username, UUID conversationId, String messageText, UUID clientMessageId);

	List<MessageDTO> getMessages(String username, UUID conversationId);

	List<ConversationDTO> getConversations(String username);
}
