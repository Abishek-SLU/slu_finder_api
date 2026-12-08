
package com.app.service;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.app.dao.StudentDiscoveryDAO;
import com.app.dto.StudentDiscoveryDTO;
import com.app.entity.User;
import com.app.enumeration.Status;
import com.app.repository.UserRepository;
import com.app.util.MatchingAlgorithmUtil;

@Service
public class StudentDiscoveryService implements IStudentDiscoveryService {

	@Autowired
	private StudentDiscoveryDAO discoveryDAO;

	@Autowired
	private UserRepository userRepository;

	@Override
	@Transactional(readOnly = true)
	public List<StudentDiscoveryDTO> discoverStudents(String userName) {

		User user = userRepository.findByUserName(userName)
				.orElseThrow(() -> new IllegalArgumentException("Student not found"));

		if (user.getDeletedOn() != null || user.getStatus() != Status.ACTIVE) {

			throw new IllegalArgumentException("Student account is not active");
		}

		String currentUserId = user.getId().toString();

		List<StudentDiscoveryDTO> students = discoveryDAO.findStudents(currentUserId);

		Map<String, Set<String>> allStudentInterests = discoveryDAO.findAllStudentInterests();

		Map<String, String> interestNames = discoveryDAO.findInterestNames();

		Set<String> myInterests = allStudentInterests.getOrDefault(currentUserId, Collections.emptySet());

		Map<String, Double> weights = calculateWeights(allStudentInterests);

		for (StudentDiscoveryDTO student : students) {

			Set<String> studentInterests = allStudentInterests.getOrDefault(student.getUserId(),
					Collections.emptySet());

			Set<String> sharedInterests = new HashSet<>(myInterests);

			sharedInterests.retainAll(studentInterests);

			List<String> sharedInterestNames = sharedInterests.stream().map(id -> interestNames.getOrDefault(id, id))
					.sorted().collect(Collectors.toList());

			double jaccardScore = MatchingAlgorithmUtil.calculateJaccard(myInterests, studentInterests);

			double weightedScore = MatchingAlgorithmUtil.calculateWeightedJaccard(myInterests, studentInterests,
					weights);

			student.setSharedInterestCount(sharedInterests.size());

			student.setSharedInterests(sharedInterestNames);

			student.setTotalInterestCount(studentInterests.size());

			student.setJaccardScore(jaccardScore);

			student.setWeightedJaccardScore(weightedScore);

			student.setMatchPercentage(MatchingAlgorithmUtil.toPercentage(weightedScore));
		}

		students.sort(Comparator.comparingDouble(StudentDiscoveryDTO::getWeightedJaccardScore).reversed()
				.thenComparing(StudentDiscoveryDTO::getUserId));

		return students.stream().limit(50).collect(Collectors.toList());
	}

	private Map<String, Double> calculateWeights(Map<String, Set<String>> allStudentInterests) {

		Map<String, Integer> frequency = new HashMap<>();

		int totalStudents = allStudentInterests.size();

		for (Set<String> interests : allStudentInterests.values()) {

			for (String interestId : interests) {

				frequency.merge(interestId, 1, Integer::sum);
			}
		}

		Map<String, Double> weights = new HashMap<>();

		for (Map.Entry<String, Integer> entry : frequency.entrySet()) {

			double weight = MatchingAlgorithmUtil.calculateInterestWeight(totalStudents, entry.getValue());

			weights.put(entry.getKey(), weight);
		}

		return weights;
	}
}
