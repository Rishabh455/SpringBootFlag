package org.springframework.samples.petclinic.featureflag.evaluator;

import org.springframework.samples.petclinic.featureflag.domain.FeatureFlag;
import org.springframework.stereotype.Component;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

@Component
public class FeatureFlagEvaluator {

	public boolean evaluate(FeatureFlag flag, String userIdentifier) {
		if (flag == null) {
			return false;
		}

		// 1. Global Disable Override
		if (flag.isGloballyDisabled()) {
			return false;
		}

		// 2. User Identifier Null Check -> Fallback to basic enabled state
		if (userIdentifier == null) {
			return flag.isEnabled();
		}

		// 3. Blacklist Check
		if (flag.getBlacklistUsers().contains(userIdentifier)) {
			return false;
		}

		// 4. Whitelist Check
		if (flag.getWhitelistUsers().contains(userIdentifier)) {
			return true;
		}

		// 5. Rollout Percentage Check
		if (flag.getRolloutPercentage() > 0) {
			return computeHashPercentage(userIdentifier) < flag.getRolloutPercentage();
		}

		// 6. Default Fallback
		return flag.isEnabled();
	}

	/**
	 * Computes a deterministic percentage (0-99) for a user identifier. Uses SHA-256 to
	 * ensure distribution is uniform and consistent.
	 */
	private int computeHashPercentage(String userIdentifier) {
		try {
			MessageDigest digest = MessageDigest.getInstance("SHA-256");
			byte[] hash = digest.digest(userIdentifier.getBytes(StandardCharsets.UTF_8));
			// Use the last byte (0-255) and map it to 0-99 range
			// Absolute value to handle negative bytes
			int val = Math.abs(hash[hash.length - 1]);
			return val % 100;
		}
		catch (NoSuchAlgorithmException e) {
			// Fallback to simpler hash if SHA-256 is somehow missing (unlikely in
			// standard JDK)
			return Math.abs(userIdentifier.hashCode()) % 100;
		}
	}

}
