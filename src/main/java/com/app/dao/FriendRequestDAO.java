
package com.app.dao;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.app.dto.FriendRequestDTO;

@Repository
public class FriendRequestDAO {

	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;

	private final RowMapper<FriendRequestDTO> rowMapper = new RowMapper<FriendRequestDTO>() {

		@Override
		public FriendRequestDTO mapRow(ResultSet rs, int rowNum) throws SQLException {

			FriendRequestDTO dto = new FriendRequestDTO();

			dto.setRequestId(UUID.fromString(rs.getString("id")));

			dto.setSenderId(UUID.fromString(rs.getString("sender_id")));

			dto.setSenderName(rs.getString("sender_name"));
			dto.setSenderUserName(rs.getString("sender_user_name"));

			dto.setReceiverId(UUID.fromString(rs.getString("receiver_id")));

			dto.setReceiverName(rs.getString("receiver_name"));
			dto.setReceiverUserName(rs.getString("receiver_user_name"));

			dto.setStatus(rs.getString("status"));

			dto.setCreatedOn(rs.getTimestamp("created_on"));

			dto.setModifiedOn(rs.getTimestamp("modified_on"));

			return dto;
		}
	};

	private static final String BASE_QUERY = "SELECT fr.id, fr.sender_id, fr.receiver_id, "
			+ "fr.status, fr.created_on, fr.modified_on, " + "sender.full_name AS sender_name, "
			+ "sender.user_name AS sender_user_name, " + "receiver.full_name AS receiver_name, "
			+ "receiver.user_name AS receiver_user_name " + "FROM tb_friend_requests fr "
			+ "JOIN tb_users sender ON sender.id = fr.sender_id "
			+ "JOIN tb_users receiver ON receiver.id = fr.receiver_id ";

	public List<FriendRequestDTO> getIncomingRequests(UUID userId) {

		String sql = BASE_QUERY + "WHERE fr.receiver_id = :userId " + "AND fr.status = 'PENDING' "
				+ "ORDER BY fr.created_on DESC";

		return jdbcTemplate.query(sql, new MapSqlParameterSource("userId", userId.toString()), rowMapper);
	}

	public List<FriendRequestDTO> getOutgoingRequests(UUID userId) {

		String sql = BASE_QUERY + "WHERE fr.sender_id = :userId " + "AND fr.status = 'PENDING' "
				+ "ORDER BY fr.created_on DESC";

		return jdbcTemplate.query(sql, new MapSqlParameterSource("userId", userId.toString()), rowMapper);
	}

	public List<FriendRequestDTO> getConnections(UUID userId) {

		String sql = BASE_QUERY + "WHERE (fr.sender_id = :userId " + "OR fr.receiver_id = :userId) "
				+ "AND fr.status = 'ACCEPTED' " + "ORDER BY fr.modified_on DESC";

		return jdbcTemplate.query(sql, new MapSqlParameterSource("userId", userId.toString()), rowMapper);
	}
}
