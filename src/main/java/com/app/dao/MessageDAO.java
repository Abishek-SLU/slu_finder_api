
package com.app.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.app.dto.ConversationDTO;
import com.app.dto.MessageDTO;

@Repository
public class MessageDAO {

	private final NamedParameterJdbcTemplate jdbcTemplate;

	public MessageDAO(NamedParameterJdbcTemplate jdbcTemplate) {
		this.jdbcTemplate = jdbcTemplate;
	}

	private final RowMapper<MessageDTO> messageMapper = new RowMapper<MessageDTO>() {

		@Override
		public MessageDTO mapRow(ResultSet rs, int rowNum) throws SQLException {

			MessageDTO dto = new MessageDTO();

			dto.setMessageId(UUID.fromString(rs.getString("id")));

			dto.setConversationId(UUID.fromString(rs.getString("conversation_id")));

			dto.setSenderId(UUID.fromString(rs.getString("sender_id")));

			dto.setSenderName(rs.getString("sender_name"));

			dto.setSenderUserName(rs.getString("sender_user_name"));

			dto.setMessageText(rs.getString("message_text"));

			dto.setCreatedOn(rs.getTimestamp("created_on"));

			return dto;
		}
	};

	// Fetch message history in chronological order
	public List<MessageDTO> getMessages(UUID conversationId) {

		String sql = "SELECT m.id, m.conversation_id, m.sender_id, " + "m.message_text, m.created_on, "
				+ "u.full_name AS sender_name, " + "u.user_name AS sender_user_name " + "FROM tb_messages m "
				+ "JOIN tb_users u ON u.id = m.sender_id " + "WHERE m.conversation_id = :conversationId "
				+ "ORDER BY m.created_on ASC, m.id ASC";

		MapSqlParameterSource params = new MapSqlParameterSource("conversationId", conversationId.toString());

		return jdbcTemplate.query(sql, params, messageMapper);
	}

	// Fetch accepted conversations for a student
	public List<ConversationDTO> getConversations(UUID userId) {

		String sql = "SELECT c.id AS conversation_id, " + "fr.id AS friend_request_id, " + "u.id AS other_student_id, "
				+ "u.full_name AS other_student_name, " + "u.user_name AS other_student_user_name, "
				+ "(SELECT m.message_text FROM tb_messages m " + " WHERE m.conversation_id = c.id "
				+ " ORDER BY m.created_on DESC, m.id DESC LIMIT 1) " + "AS last_message, "
				+ "(SELECT m.created_on FROM tb_messages m " + " WHERE m.conversation_id = c.id "
				+ " ORDER BY m.created_on DESC, m.id DESC LIMIT 1) " + "AS last_message_on "
				+ "FROM tb_conversations c " + "JOIN tb_friend_requests fr " + "ON fr.id = c.friend_request_id "
				+ "JOIN tb_users u ON u.id = CASE " + "WHEN fr.sender_id = :userId THEN fr.receiver_id "
				+ "ELSE fr.sender_id END " + "WHERE (fr.sender_id = :userId " + "OR fr.receiver_id = :userId) "
				+ "AND fr.status = 'ACCEPTED' " + "AND u.deleted_on IS NULL " + "AND u.status = 'ACTIVE' "
				+ "ORDER BY last_message_on DESC, c.created_on DESC";

		MapSqlParameterSource params = new MapSqlParameterSource("userId", userId.toString());

		return jdbcTemplate.query(sql, params, (rs, rowNum) -> {

			ConversationDTO dto = new ConversationDTO();

			dto.setConversationId(UUID.fromString(rs.getString("conversation_id")));

			dto.setFriendRequestId(UUID.fromString(rs.getString("friend_request_id")));

			dto.setOtherStudentId(UUID.fromString(rs.getString("other_student_id")));

			dto.setOtherStudentName(rs.getString("other_student_name"));

			dto.setOtherStudentUserName(rs.getString("other_student_user_name"));

			dto.setLastMessage(rs.getString("last_message"));

			dto.setLastMessageOn(rs.getTimestamp("last_message_on"));

			return dto;
		});
	}
}
