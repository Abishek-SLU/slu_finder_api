
package com.app.controller;

import java.security.Principal;
import java.util.Map;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import org.springframework.web.server.ResponseStatusException;

import com.app.response.ResponseGenerator;
import com.app.response.TransactionContext;
import com.app.service.IMessageService;

@RestController
@RequestMapping("/api/student/messages")
@CrossOrigin(origins = "*", maxAge = 3600)
public class MessageController {

	private final IMessageService messageService;

	private final ResponseGenerator responseGenerator;

	public MessageController(IMessageService messageService, ResponseGenerator responseGenerator) {

		this.messageService = messageService;
		this.responseGenerator = responseGenerator;
	}

	private String getUserName(Principal principal) {

		if (principal == null) {

			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login first");
		}

		return principal.getName();
	}

	@PostMapping("/start/{friendRequestId}")
	public ResponseEntity<?> startConversation(@PathVariable UUID friendRequestId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				messageService.startConversation(getUserName(principal), friendRequestId), HttpStatus.OK);
	}

	@PostMapping("/{conversationId}/send")
	public ResponseEntity<?> sendMessage(@PathVariable UUID conversationId, @RequestBody Map<String, String> request,
			Principal principal, @RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		if (request == null || request.get("messageText") == null || request.get("clientMessageId") == null) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"Message text and client message ID are required");
		}

		UUID clientMessageId;

		try {

			clientMessageId = UUID.fromString(request.get("clientMessageId"));

		} catch (IllegalArgumentException ex) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid client message ID");
		}

		return responseGenerator.successResponse(context, messageService.sendMessage(getUserName(principal),
				conversationId, request.get("messageText"), clientMessageId), HttpStatus.OK);
	}

	@GetMapping("/{conversationId}")
	public ResponseEntity<?> getMessages(@PathVariable UUID conversationId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				messageService.getMessages(getUserName(principal), conversationId), HttpStatus.OK);
	}

	@GetMapping("/conversations")
	public ResponseEntity<?> getConversations(Principal principal, @RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context, messageService.getConversations(getUserName(principal)),
				HttpStatus.OK);
	}
}
