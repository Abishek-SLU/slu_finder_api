
package com.app.test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.app.util.MatchingAlgorithmUtil;

public class MatchingAlgorithmTest {

	private Set<String> interests(String... values) {

		return new HashSet<>(Arrays.asList(values));
	}

	@Test
	public void testSharedInterestCount() {

		Set<String> first = interests("Java", "Music", "Cricket");

		Set<String> second = interests("Java", "Cricket");

		assertEquals(2, MatchingAlgorithmUtil.sharedInterestCount(first, second));
	}

	@Test
	public void testJaccardSimilarity() {

		Set<String> first = interests("Java", "Music", "Cricket");

		Set<String> second = interests("Java", "Cricket");

		double score = MatchingAlgorithmUtil.calculateJaccard(first, second);

		assertEquals(2.0 / 3.0, score, 0.0001);
	}

	@Test
	public void testIdenticalInterests() {

		Set<String> first = interests("Java", "Music");

		Set<String> second = interests("Java", "Music");

		assertEquals(1.0, MatchingAlgorithmUtil.calculateJaccard(first, second), 0.0001);
	}

	@Test
	public void testNoCommonInterests() {

		Set<String> first = interests("Java", "Music");

		Set<String> second = interests("Python", "Cricket");

		assertEquals(0.0, MatchingAlgorithmUtil.calculateJaccard(first, second), 0.0001);
	}

	@Test
	public void testEmptyInterests() {

		assertEquals(0.0, MatchingAlgorithmUtil.calculateJaccard(Collections.emptySet(), Collections.emptySet()),
				0.0001);
	}

	@Test
	public void testWeightedJaccard() {

		Set<String> first = interests("Java", "Music", "Cricket");

		Set<String> second = interests("Java", "Cricket");

		Map<String, Double> weights = new HashMap<>();

		weights.put("Java", 3.0);
		weights.put("Music", 1.0);
		weights.put("Cricket", 2.0);

		double score = MatchingAlgorithmUtil.calculateWeightedJaccard(first, second, weights);

		assertEquals(5.0 / 6.0, score, 0.0001);
	}

	@Test
	public void testWeightedEmptyInterests() {

		assertEquals(0.0, MatchingAlgorithmUtil.calculateWeightedJaccard(Collections.emptySet(), Collections.emptySet(),
				Collections.emptyMap()), 0.0001);
	}

	@Test
	public void testRareInterestHasHigherWeight() {

		double rareWeight = MatchingAlgorithmUtil.calculateInterestWeight(100, 5);

		double commonWeight = MatchingAlgorithmUtil.calculateInterestWeight(100, 80);

		assertTrue(rareWeight > commonWeight);
	}

	@Test
	public void testPercentageConversion() {

		assertEquals(66.67, MatchingAlgorithmUtil.toPercentage(2.0 / 3.0), 0.0001);
	}

	@Test
	public void testStudentRanking() {

		Set<String> currentStudent = interests("Java", "Music", "Cricket");

		Set<String> studentB = interests("Java", "Cricket");

		Set<String> studentC = interests("Java", "Cricket", "Python", "Gaming", "Travel");

		double scoreB = MatchingAlgorithmUtil.calculateJaccard(currentStudent, studentB);

		double scoreC = MatchingAlgorithmUtil.calculateJaccard(currentStudent, studentC);

		assertTrue(scoreB > scoreC);
	}
}
