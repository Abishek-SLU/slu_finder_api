
package com.app.dao;

import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;
import org.springframework.web.server.ResponseStatusException;

import com.app.dto.StudentBlockDTO;

@Repository
public class StudentSafetyDAO {

	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;

	public void lockActiveUser(UUID userId) {

		String sql = "SELECT id FROM tb_users " + "WHERE id = :userId " + "AND status = 'ACTIVE' "
				+ "AND deleted_on IS NULL " + "FOR UPDATE";

		List<String> users = jdbcTemplate.queryForList(sql, new MapSqlParameterSource("userId", userId.toString()),
				String.class);

		if (users.isEmpty()) {
			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Student account is unavailable");
		}
	}

	public void lockUsers(UUID first, UUID second) {

		if (first.equals(second)) {
			lockActiveUser(first);
			return;
		}

		if (first.toString().compareTo(second.toString()) < 0) {

			lockActiveUser(first);
			lockActiveUser(second);

		} else {

			lockActiveUser(second);
			lockActiveUser(first);
		}
	}

	public boolean isBlocked(UUID first, UUID second) {

		String sql = "SELECT COUNT(*) " + "FROM tb_student_blocks " + "WHERE " + "(blocker_id = :first "
				+ "AND blocked_id = :second) " + "OR " + "(blocker_id = :second " + "AND blocked_id = :first)";

		MapSqlParameterSource params = pairParams(first, second);

		Integer count = jdbcTemplate.queryForObject(sql, params, Integer.class);

		return count != null && count > 0;
	}

	public void requireNotBlocked(UUID first, UUID second) {

		if (isBlocked(first, second)) {

			throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Interaction is unavailable");
		}
	}

	public boolean isProfileVisible(UUID userId) {

		String sql = "SELECT COUNT(*) " + "FROM tb_student_profile " + "WHERE user_id = :userId "
				+ "AND profile_visible = TRUE";

		Integer count = jdbcTemplate.queryForObject(sql, new MapSqlParameterSource("userId", userId.toString()),
				Integer.class);

		return count != null && count > 0;
	}

	public void closeRelationship(UUID first, UUID second) {

		String sql = "UPDATE tb_friend_requests " + "SET status = 'CANCELLED', " + "modified_on = CURRENT_TIMESTAMP "
				+ "WHERE " + "((sender_id = :first " + "AND receiver_id = :second) " + "OR (sender_id = :second "
				+ "AND receiver_id = :first)) " + "AND status IN ('PENDING', 'ACCEPTED')";

		jdbcTemplate.update(sql, pairParams(first, second));
	}

	public List<StudentBlockDTO> getBlockedStudents(UUID userId) {

		String sql = "SELECT " + "b.id AS blockId, " + "b.blocked_id AS blockedUserId, " + "b.created_on AS createdOn, "
				+ "u.full_name AS fullName, " + "u.user_name AS userName " + "FROM tb_student_blocks b "
				+ "JOIN tb_users u " + "ON u.id = b.blocked_id " + "WHERE b.blocker_id = :userId "
				+ "AND u.deleted_on IS NULL " + "ORDER BY b.created_on DESC";

		return jdbcTemplate.query(sql, new MapSqlParameterSource("userId", userId.toString()), (rs, rowNum) -> {

			StudentBlockDTO dto = new StudentBlockDTO();

			dto.setBlockId(UUID.fromString(rs.getString("blockId")));

			dto.setBlockedUserId(UUID.fromString(rs.getString("blockedUserId")));

			dto.setFullName(rs.getString("fullName"));

			dto.setUserName(rs.getString("userName"));

			dto.setCreatedOn(rs.getTimestamp("createdOn"));

			return dto;
		});
	}

	public void deleteAccountData(UUID userId, String email) {

		MapSqlParameterSource params = new MapSqlParameterSource().addValue("userId", userId.toString())
				.addValue("email", email);

		// Delete messages from all affected conversations
		jdbcTemplate.update("DELETE m FROM tb_messages m " + "JOIN tb_conversations c " + "ON c.id = m.conversation_id "
				+ "JOIN tb_friend_requests f " + "ON f.id = c.friend_request_id " + "WHERE f.sender_id = :userId "
				+ "OR f.receiver_id = :userId", params);

		// Remove conversations
		jdbcTemplate.update("DELETE c FROM tb_conversations c " + "JOIN tb_friend_requests f "
				+ "ON f.id = c.friend_request_id " + "WHERE f.sender_id = :userId " + "OR f.receiver_id = :userId",
				params);

		// Remove friend requests
		jdbcTemplate.update(
				"DELETE FROM tb_friend_requests " + "WHERE sender_id = :userId " + "OR receiver_id = :userId", params);

		// Remove interest selections
		jdbcTemplate.update("DELETE FROM tb_student_interests " + "WHERE user_id = :userId", params);

		// Remove profile
		jdbcTemplate.update("DELETE FROM tb_student_profile " + "WHERE user_id = :userId", params);

		// Remove blocks
		jdbcTemplate.update(
				"DELETE FROM tb_student_blocks " + "WHERE blocker_id = :userId " + "OR blocked_id = :userId", params);

		// Anonymize associated reports
		jdbcTemplate.update("UPDATE tb_student_reports " + "SET reporter_id = NULL, " + "reported_id = NULL, "
				+ "description = NULL " + "WHERE reporter_id = :userId " + "OR reported_id = :userId", params);

		// Remove email verification record
		jdbcTemplate.update("DELETE FROM tb_otp_register " + "WHERE email = :email", params);
	}

	private MapSqlParameterSource pairParams(UUID first, UUID second) {

		return new MapSqlParameterSource().addValue("first", first.toString()).addValue("second", second.toString());
	}
}
