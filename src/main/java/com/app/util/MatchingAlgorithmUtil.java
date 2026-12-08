
package com.app.util;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class MatchingAlgorithmUtil {

	private MatchingAlgorithmUtil() {
	}

	public static int sharedInterestCount(Set<String> first, Set<String> second) {

		Set<String> intersection = new HashSet<>(first);
		intersection.retainAll(second);

		return intersection.size();
	}

	public static double calculateJaccard(Set<String> first, Set<String> second) {

		Set<String> intersection = new HashSet<>(first);
		intersection.retainAll(second);

		Set<String> union = new HashSet<>(first);
		union.addAll(second);

		if (union.isEmpty()) {
			return 0.0;
		}

		return (double) intersection.size() / union.size();
	}

	public static double calculateWeightedJaccard(Set<String> first, Set<String> second, Map<String, Double> weights) {

		Set<String> union = new HashSet<>(first);
		union.addAll(second);

		double intersectionWeight = 0.0;
		double unionWeight = 0.0;

		for (String interest : union) {

			double weight = weights.getOrDefault(interest, 1.0);

			unionWeight += weight;

			if (first.contains(interest) && second.contains(interest)) {

				intersectionWeight += weight;
			}
		}

		if (unionWeight == 0.0) {
			return 0.0;
		}

		return intersectionWeight / unionWeight;
	}

	public static double calculateInterestWeight(int totalStudents, int interestFrequency) {

		return Math.log((totalStudents + 1.0) / (interestFrequency + 1.0)) + 1.0;
	}

	public static double toPercentage(double score) {

		return Math.round(score * 10000.0) / 100.0;
	}
}
