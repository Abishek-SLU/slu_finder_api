
package com.app.controller;

import java.security.Principal;
import java.util.Collections;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import com.app.dto.DeleteAccountDTO;
import com.app.dto.StudentReportDTO;
import com.app.response.ResponseGenerator;
import com.app.response.TransactionContext;
import com.app.service.IStudentSafetyService;

@RestController
@RequestMapping("/api/student/safety")
@CrossOrigin(origins = "*", maxAge = 3600)
@PreAuthorize("hasRole('STUDENT')")
public class StudentSafetyController {

	@Autowired
	private IStudentSafetyService safetyService;

	@Autowired
	private ResponseGenerator responseGenerator;

	private String getUsername(Principal principal) {

		if (principal == null) {

			throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Please login first");
		}

		return principal.getName();
	}

	@PostMapping("/block/{studentId}")
	public ResponseEntity<?> blockStudent(@PathVariable UUID studentId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		safetyService.blockStudent(getUsername(principal), studentId);

		return responseGenerator.successResponse(context, "Student blocked successfully", HttpStatus.OK);
	}

	@DeleteMapping("/block/{studentId}")
	public ResponseEntity<?> unblockStudent(@PathVariable UUID studentId, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		safetyService.unblockStudent(getUsername(principal), studentId);

		return responseGenerator.successResponse(context, "Student unblocked successfully", HttpStatus.OK);
	}

	@GetMapping("/blocked-students")
	public ResponseEntity<?> getBlockedStudents(Principal principal, @RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		return responseGenerator.successResponse(context, safetyService.getBlockedStudents(getUsername(principal)),
				HttpStatus.OK);
	}

	@PostMapping("/report")
	public ResponseEntity<?> reportStudent(@RequestBody StudentReportDTO request, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		UUID reportId = safetyService.reportStudent(getUsername(principal), request);

		return responseGenerator.successResponse(context, Collections.singletonMap("reportId", reportId),
				HttpStatus.CREATED);
	}

	@DeleteMapping("/account")
	public ResponseEntity<?> deleteAccount(@RequestBody DeleteAccountDTO request, Principal principal,
			@RequestHeader HttpHeaders headers) {

		TransactionContext context = responseGenerator.generateTransationContext(headers);

		safetyService.deleteAccount(getUsername(principal), request);

		return responseGenerator.successResponse(context, "Account deleted successfully", HttpStatus.OK);
	}
}
