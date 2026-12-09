
package com.app.service;

import java.util.Arrays;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.app.dao.StudentSafetyDAO;
import com.app.dto.DeleteAccountDTO;
import com.app.dto.StudentBlockDTO;
import com.app.dto.StudentReportDTO;
import com.app.entity.StudentBlock;
import com.app.entity.StudentReport;
import com.app.entity.User;
import com.app.enumeration.Status;
import com.app.repository.StudentBlockRepository;
import com.app.repository.StudentReportRepository;
import com.app.repository.UserRepository;

@Service
@Transactional(isolation = Isolation.READ_COMMITTED)
public class StudentSafetyService implements IStudentSafetyService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private StudentBlockRepository blockRepository;

	@Autowired
	private StudentReportRepository reportRepository;

	@Autowired
	private StudentSafetyDAO safetyDAO;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private static final Set<String> REPORT_CATEGORIES = new HashSet<>(
			Arrays.asList("HARASSMENT", "SPAM", "FAKE_PROFILE", "INAPPROPRIATE_CONTENT", "OTHER"));

	private User getUser(String username) {

		User user = userRepository.findByUserName(username)
				.orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Student account not found"));

		if (user.getStatus() != Status.ACTIVE || user.getDeletedOn() != null) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Account is inactive");
		}

		return user;
	}

	private void validateTarget(UUID currentUserId, UUID targetUserId) {

		if (targetUserId == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Student ID is required");
		}

		if (currentUserId.equals(targetUserId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "You cannot perform this action on yourself");
		}
	}

	@Override
	public void blockStudent(String username, UUID blockedUserId) {

		User user = getUser(username);

		validateTarget(user.getId(), blockedUserId);

		safetyDAO.lockUsers(user.getId(), blockedUserId);

		Optional<StudentBlock> existing = blockRepository.findByBlockerIdAndBlockedId(user.getId(), blockedUserId);

		if (!existing.isPresent()) {

			StudentBlock block = new StudentBlock();

			block.setBlockerId(user.getId());
			block.setBlockedId(blockedUserId);

			blockRepository.saveAndFlush(block);
		}

		// Close pending requests and accepted friendships
		safetyDAO.closeRelationship(user.getId(), blockedUserId);
	}

	@Override
	public void unblockStudent(String username, UUID blockedUserId) {

		User user = getUser(username);

		validateTarget(user.getId(), blockedUserId);

		safetyDAO.lockUsers(user.getId(), blockedUserId);

		blockRepository.findByBlockerIdAndBlockedId(user.getId(), blockedUserId).ifPresent(blockRepository::delete);

		// Previous friendship is not automatically restored
	}

	@Override
	@Transactional(readOnly = true, isolation = Isolation.READ_COMMITTED)
	public List<StudentBlockDTO> getBlockedStudents(String username) {

		User user = getUser(username);

		return safetyDAO.getBlockedStudents(user.getId());
	}

	@Override
	public UUID reportStudent(String username, StudentReportDTO request) {

		User user = getUser(username);

		if (request == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Report details are required");
		}

		validateTarget(user.getId(), request.getReportedUserId());

		safetyDAO.lockUsers(user.getId(), request.getReportedUserId());

		String category = request.getCategory() == null ? "" : request.getCategory().trim().toUpperCase(Locale.ROOT);

		if (!REPORT_CATEGORIES.contains(category)) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid report category");
		}

		String description = request.getDescription() == null ? "" : request.getDescription().trim();

		if (description.length() > 1000) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Description cannot exceed 1000 characters");
		}

		StudentReport report = new StudentReport();

		report.setReporterId(user.getId());

		report.setReportedId(request.getReportedUserId());

		report.setCategory(category);
		report.setDescription(description);
		report.setStatus("PENDING");

		StudentReport saved = reportRepository.saveAndFlush(report);

		return saved.getId();
	}

	@Override
	public void deleteAccount(String username, DeleteAccountDTO request) {

		User user = getUser(username);

		if (request == null || !Boolean.TRUE.equals(request.getConfirmed())) {

			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Account deletion must be confirmed");
		}

		safetyDAO.lockActiveUser(user.getId());

		if (request.getPassword() == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Incorrect password");
		}

		String originalEmail = user.getEmail();

		// Retain an anonymous inactive account record
		user.setStatus(Status.INACTIVE);
		user.setDeletedOn(new Date());
		user.setDeletedBy("SELF_DELETED");

		user.setFullName("Deleted Student");
		user.setEmail(user.getId().toString() + "@deleted.invalid");

		user.setPhoneNo(null);
		user.setAddress(null);

		user.setPassword(passwordEncoder.encode(UUID.randomUUID().toString()));

		user.setModifiedBy("SELF_DELETED");
		user.setModifiedOn(new Date());

		userRepository.saveAndFlush(user);

		safetyDAO.deleteAccountData(user.getId(), originalEmail);
	}
}
