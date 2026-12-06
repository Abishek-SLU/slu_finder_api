
package com.app.service;

import java.util.List;
import java.util.UUID;

import com.app.dto.ConversationDTO;
import com.app.dto.MessageDTO;
import com.app.entity.Conversation;

public interface IMessageService {

	Conversation startConversation(String userName, UUID friendRequestId);

	MessageDTO sendMessage(String userName, UUID conversationId, String messageText);

	List<MessageDTO> getMessages(String userName, UUID conversationId);

	List<ConversationDTO> getConversations(String userName);
}
