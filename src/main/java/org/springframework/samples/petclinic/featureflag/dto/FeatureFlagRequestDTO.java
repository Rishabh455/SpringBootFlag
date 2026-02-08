package org.springframework.samples.petclinic.featureflag.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import java.util.HashSet;
import java.util.Set;

@Schema(description = "Request object for creating or updating a feature flag")
public class FeatureFlagRequestDTO {

	@Schema(description = "Unique name of the feature flag", example = "new-ui-feature", required = true)
	@NotBlank(message = "Name is required")
	private String name;

	@Schema(description = "Whether the feature flag is enabled. When false, the feature is disabled for all users regardless of other settings.",
			example = "true", defaultValue = "false")
	private boolean enabled;

	@Schema(description = "Global kill switch. When true, the feature is disabled for all users regardless of enabled status or rollout percentage.",
			example = "false", defaultValue = "false")
	private boolean globallyDisabled;

	@Schema(description = "Percentage of users who will see this feature (0-100). Used for gradual rollout.",
			example = "50", minimum = "0", maximum = "100", defaultValue = "0")
	@Min(value = 0, message = "Rollout percentage cannot be less than 0")
	@Max(value = 100, message = "Rollout percentage cannot be more than 100")
	private int rolloutPercentage;

	@Schema(description = "Human-readable description of what this feature flag controls",
			example = "Enables the new dashboard UI for users")
	private String description;

	@Schema(description = "List of user identifiers who will always see this feature, regardless of rollout percentage",
			example = "[\"user1\", \"user2\", \"admin@example.com\"]")
	private Set<String> whitelistUsers = new HashSet<>();

	@Schema(description = "List of user identifiers who will never see this feature, regardless of rollout percentage",
			example = "[\"blocked-user\"]")
	private Set<String> blacklistUsers = new HashSet<>();

	// Getters and Setters

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isGloballyDisabled() {
		return globallyDisabled;
	}

	public void setGloballyDisabled(boolean globallyDisabled) {
		this.globallyDisabled = globallyDisabled;
	}

	public int getRolloutPercentage() {
		return rolloutPercentage;
	}

	public void setRolloutPercentage(int rolloutPercentage) {
		this.rolloutPercentage = rolloutPercentage;
	}

	public String getDescription() {
		return description;
	}

	public void setDescription(String description) {
		this.description = description;
	}

	public Set<String> getWhitelistUsers() {
		return whitelistUsers;
	}

	public void setWhitelistUsers(Set<String> whitelistUsers) {
		this.whitelistUsers = whitelistUsers;
	}

	public Set<String> getBlacklistUsers() {
		return blacklistUsers;
	}

	public void setBlacklistUsers(Set<String> blacklistUsers) {
		this.blacklistUsers = blacklistUsers;
	}

}
