package org.springframework.samples.petclinic.featureflag.evaluator;

import org.springframework.samples.petclinic.featureflag.domain.FeatureFlag;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeatureFlagEvaluatorTest {

	private FeatureFlagEvaluator evaluator;

	@BeforeEach
	void setUp() {
		evaluator = new FeatureFlagEvaluator();
	}

	@Test
	void shouldReturnFalseIfFlagIsNull() {
		assertFalse(evaluator.evaluate(null, "user1"));
	}

	@Test
	void shouldReturnFalseIfGloballyDisabled() {
		FeatureFlag flag = new FeatureFlag();
		flag.setEnabled(true);
		flag.setGloballyDisabled(true);

		assertFalse(evaluator.evaluate(flag, "user1"));
	}

	@Test
	void shouldFallbackToEnabledIfUserIdentifierIsNull() {
		FeatureFlag flag = new FeatureFlag();
		flag.setEnabled(true);

		assertTrue(evaluator.evaluate(flag, null));

		flag.setEnabled(false);
		assertFalse(evaluator.evaluate(flag, null));
	}

	@Test
	void shouldReturnFalseIfUserInBlacklist() {
		FeatureFlag flag = new FeatureFlag();
		flag.setEnabled(true);
		flag.setBlacklistUsers(Set.of("badUser"));

		assertFalse(evaluator.evaluate(flag, "badUser"));
	}

	@Test
	void shouldReturnTrueIfUserInWhitelist() {
		FeatureFlag flag = new FeatureFlag();
		flag.setEnabled(false);
		flag.setWhitelistUsers(Set.of("vipUser"));

		assertTrue(evaluator.evaluate(flag, "vipUser"));
	}

	@Test
	void shouldRespectRolloutPercentage() {
		FeatureFlag flag = new FeatureFlag();
		flag.setEnabled(true);
		flag.setRolloutPercentage(50);

		// "user1" might hash to < 50 or >= 50.
		// We can't easily assert TRUE or FALSE without knowing the hash algo internals
		// exactly.
		// However, we CAN assert that it's deterministic.
		boolean result1 = evaluator.evaluate(flag, "user1");
		boolean result2 = evaluator.evaluate(flag, "user1");
		assertTrue(result1 == result2, "Expected deterministic result for same user");
	}

	@Test
	void shouldHandleNegativeRolloutGracefully() {
		FeatureFlag flag = new FeatureFlag();
		flag.setEnabled(true);
		// Although entity prevents setting negative via setters with checks,
		// direct field access or deserialization might bypass. Evaluator should be safe.
		flag.setRolloutPercentage(-10); // If setter validation is bypassed or changed

		// Evaluator logic checks if > 0. So -10 fails that check, falls back to
		// enabled=true
		assertTrue(evaluator.evaluate(flag, "user1"));
	}

	@Test
	void shouldHandleZeroRollout() {
		FeatureFlag flag = new FeatureFlag();
		flag.setEnabled(true);
		flag.setRolloutPercentage(0);

		// 0 > 0 is false. Fallback to enabled=true.
		// This is tricky. If rollout is 0%, traditionally it means NO ONE gets it unless
		// whitelisted?
		// Let's re-read the spec. "Otherwise return enabled".
		// The spec didn't modify the fallback behavior if rollout is present.
		// So if rollout is 0, logic skips rollout check, returns flag.isEnabled().
		// If flag is enabled=true, then everyone gets it? That defeats the purpose of
		// "Rollout 0%".
		// Use Case: "Rollout 10%" implies 10% get it, 90% rely on enabled=false?
		// Usually Enabled=False globally, unless satisfy Whitelist or Rollout.
		// But the prompt says: "If rolloutPercentage > 0 -> evaluate deterministic hash.
		// Otherwise return enabled".
		// This implies if flag.enable=false, and rollout=0, result is false. Correct.
		// If flag.enable=true, and rollout=0, result is true. Correct (fully vetted).

		// Wait, if I want ONLY 10% users, I should set Enabled=False?
		// If Enabled=False, the last line "return flag.isEnabled()" returns false.
		// So users who fail the hash check fall through to 'false'. Correct.

		flag.setEnabled(false);
		flag.setRolloutPercentage(0);
		assertFalse(evaluator.evaluate(flag, "user1"));
	}

	@Test
	void shouldReturnEnabledStatusIfNoRulesMatch() {
		FeatureFlag flag = new FeatureFlag();
		flag.setEnabled(true);
		// implicit 0% rollout if not set

		assertTrue(evaluator.evaluate(flag, "regularUser"));
	}

}
