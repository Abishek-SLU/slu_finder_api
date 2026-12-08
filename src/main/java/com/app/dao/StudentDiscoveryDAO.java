
package com.app.dao;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

import com.app.dto.StudentDiscoveryDTO;

@Repository
public class StudentDiscoveryDAO {

	@Autowired
	private NamedParameterJdbcTemplate jdbcTemplate;

	public List<StudentDiscoveryDTO> findStudents(String currentUserId) {

		String sql = "SELECT DISTINCT " + "u.id AS userId, " + "u.user_name AS userName, " + "u.full_name AS fullName, "
				+ "p.program AS program, " + "p.major AS major, " + "p.academic_year AS academicYear, "
				+ "p.bio AS bio, " + "p.profile_image_url AS profileImageUrl " + "FROM tb_users u "
				+ "INNER JOIN tb_student_profile p " + "ON p.user_id = u.id " + "WHERE u.id <> :currentUserId "
				+ "AND u.deleted_on IS NULL " + "AND p.profile_visible = TRUE " + "AND UPPER(u.status) = 'ACTIVE' "

				// Bidirectional block filtering
				+ "AND NOT EXISTS (" + "SELECT 1 FROM tb_student_blocks b " + "WHERE "
				+ "(b.blocker_id = :currentUserId " + "AND b.blocked_id = u.id) " + "OR " + "(b.blocker_id = u.id "
				+ "AND b.blocked_id = :currentUserId)" + ")";

		MapSqlParameterSource parameters = new MapSqlParameterSource().addValue("currentUserId", currentUserId);

		return jdbcTemplate.query(sql, parameters, (rs, rowNum) -> {

			StudentDiscoveryDTO dto = new StudentDiscoveryDTO();

			dto.setUserId(rs.getString("userId"));
			dto.setUserName(rs.getString("userName"));
			dto.setFullName(rs.getString("fullName"));
			dto.setProgram(rs.getString("program"));
			dto.setMajor(rs.getString("major"));

			dto.setAcademicYear(rs.getString("academicYear"));

			dto.setBio(rs.getString("bio"));

			dto.setProfileImageUrl(rs.getString("profileImageUrl"));

			return dto;
		});
	}

	public Map<String, Set<String>> findAllStudentInterests() {

		String sql = "SELECT DISTINCT " + "u.id AS userId, " + "si.interest_id AS interestId " + "FROM tb_users u "
				+ "INNER JOIN tb_student_profile p " + "ON p.user_id = u.id " + "LEFT JOIN tb_student_interests si "
				+ "ON si.user_id = u.id " + "WHERE u.deleted_on IS NULL " + "AND UPPER(u.status) = 'ACTIVE'";

		Map<String, Set<String>> result = new HashMap<>();

		jdbcTemplate.query(sql, new MapSqlParameterSource(), rs -> {

			String userId = rs.getString("userId");

			String interestId = rs.getString("interestId");

			Set<String> interests = result.computeIfAbsent(userId, key -> new HashSet<>());

			if (interestId != null) {
				interests.add(interestId);
			}
		});

		return result;
	}

	public Map<String, String> findInterestNames() {

		String sql = "SELECT id, name " + "FROM tb_interests";

		Map<String, String> result = new HashMap<>();

		jdbcTemplate.query(sql, new MapSqlParameterSource(), rs -> {

			result.put(rs.getString("id"), rs.getString("name"));
		});

		return result;
	}
}
