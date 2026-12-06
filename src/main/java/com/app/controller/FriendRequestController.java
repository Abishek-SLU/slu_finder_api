
package com.app.controller;

import java.security.Principal;
import java.util.UUID;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.app.response.ResponseGenerator;
import com.app.response.TransactionContext;
import com.app.service.IFriendRequestService;

@RestController
@RequestMapping("/api/student/friends")
@CrossOrigin(origins = "*", maxAge = 3600)
public class FriendRequestController {

	private final IFriendRequestService friendService;
	private final ResponseGenerator responseGenerator;

	public FriendRequestController(IFriendRequestService friendService, ResponseGenerator responseGenerator) {

		this.friendService = friendService;
		this.responseGenerator = responseGenerator;
	}

	private String authenticatedUser(Principal principal) {

		if (principal == null) {
			throw new org.springframework.web.server.ResponseStatusException(HttpStatus.UNAUTHORIZED,
					"Please login first");
		}

		return principal.getName();
	}

	
	@PostMapping("/request/{receiverId}")
	public ResponseEntity<?> sendRequest(@PathVariable UUID receiverId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				friendService.sendRequest(authenticatedUser(principal), receiverId), HttpStatus.OK);
	}

	
	@GetMapping("/incoming")
	public ResponseEntity<?> getIncoming(Principal principal, @RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				friendService.getIncomingRequests(authenticatedUser(principal)), HttpStatus.OK);
	}

	
	@GetMapping("/outgoing")
	public ResponseEntity<?> getOutgoing(Principal principal, @RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				friendService.getOutgoingRequests(authenticatedUser(principal)), HttpStatus.OK);
	}

	
	@GetMapping("/connections")
	public ResponseEntity<?> getConnections(Principal principal, @RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context, friendService.getConnections(authenticatedUser(principal)),
				HttpStatus.OK);
	}

	
	@PutMapping("/{requestId}/accept")
	public ResponseEntity<?> acceptRequest(@PathVariable UUID requestId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				friendService.acceptRequest(authenticatedUser(principal), requestId), HttpStatus.OK);
	}

	
	@PutMapping("/{requestId}/reject")
	public ResponseEntity<?> rejectRequest(@PathVariable UUID requestId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				friendService.rejectRequest(authenticatedUser(principal), requestId), HttpStatus.OK);
	}

	
	@PutMapping("/{requestId}/cancel")
	public ResponseEntity<?> cancelRequest(@PathVariable UUID requestId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				friendService.cancelRequest(authenticatedUser(principal), requestId), HttpStatus.OK);
	}

	
	@PutMapping("/{requestId}/remove")
	public ResponseEntity<?> removeConnection(@PathVariable UUID requestId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context,
				friendService.removeConnection(authenticatedUser(principal), requestId), HttpStatus.OK);
	}
}
