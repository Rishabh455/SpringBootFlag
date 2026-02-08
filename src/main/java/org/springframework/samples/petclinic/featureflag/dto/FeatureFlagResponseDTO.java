package org.springframework.samples.petclinic.featureflag.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.samples.petclinic.featureflag.domain.FeatureFlag;
import java.time.LocalDateTime;
import java.util.Set;

@Schema(description = "Response object containing feature flag details")
public class FeatureFlagResponseDTO {

	@Schema(description = "Unique identifier of the feature flag", example = "1")
	private Long id;

	@Schema(description = "Unique name of the feature flag", example = "new-ui-feature")
	private String name;

	@Schema(description = "Whether the feature flag is enabled", example = "true")
	private boolean enabled;

	@Schema(description = "Global kill switch status", example = "false")
	private boolean globallyDisabled;

	@Schema(description = "Percentage of users who will see this feature (0-100)", example = "50")
	private int rolloutPercentage;

	@Schema(description = "Human-readable description of the feature flag",
			example = "Enables the new dashboard UI for users")
	private String description;

	@Schema(description = "List of whitelisted user identifiers", example = "[\"user1\", \"user2\"]")
	private Set<String> whitelistUsers;

	@Schema(description = "List of blacklisted user identifiers", example = "[\"blocked-user\"]")
	private Set<String> blacklistUsers;

	@Schema(description = "Timestamp when the feature flag was created", example = "2026-02-08T16:30:00")
	private LocalDateTime createdAt;

	@Schema(description = "Timestamp when the feature flag was last updated", example = "2026-02-08T16:35:00")
	private LocalDateTime updatedAt;

	public static FeatureFlagResponseDTO fromEntity(FeatureFlag flag) {
		FeatureFlagResponseDTO dto = new FeatureFlagResponseDTO();
		dto.setId(flag.getId());
		dto.setName(flag.getName());
		dto.setEnabled(flag.isEnabled());
		dto.setGloballyDisabled(flag.isGloballyDisabled());
		dto.setRolloutPercentage(flag.getRolloutPercentage());
		dto.setDescription(flag.getDescription());
		dto.setWhitelistUsers(flag.getWhitelistUsers());
		dto.setBlacklistUsers(flag.getBlacklistUsers());
		dto.setCreatedAt(flag.getCreatedAt());
		dto.setUpdatedAt(flag.getUpdatedAt());
		return dto;
	}

	// Getters and Setters

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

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

	public LocalDateTime getCreatedAt() {
		return createdAt;
	}

	public void setCreatedAt(LocalDateTime createdAt) {
		this.createdAt = createdAt;
	}

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

	public void setUpdatedAt(LocalDateTime updatedAt) {
		this.updatedAt = updatedAt;
	}

}
