package org.springframework.samples.petclinic.featureflag.domain;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "feature_flags", indexes = @Index(name = "idx_feature_flag_name", columnList = "name", unique = true))
public class FeatureFlag {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, unique = true)
	private String name;

	@Column(nullable = false)
	private boolean enabled = false;

	@Column(nullable = false)
	private boolean globallyDisabled = false;

	@Column(nullable = false)
	private int rolloutPercentage = 0;

	private String description;

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "feature_flag_whitelist", joinColumns = @JoinColumn(name = "feature_flag_id"))
	@Column(name = "user_identifier")
	private Set<String> whitelistUsers = new HashSet<>();

	@ElementCollection(fetch = FetchType.EAGER)
	@CollectionTable(name = "feature_flag_blacklist", joinColumns = @JoinColumn(name = "feature_flag_id"))
	@Column(name = "user_identifier")
	private Set<String> blacklistUsers = new HashSet<>();

	@Column(nullable = false, updatable = false)
	private LocalDateTime createdAt;

	@Column(nullable = false)
	private LocalDateTime updatedAt;

	public FeatureFlag() {
	}

	@PrePersist
	protected void onCreate() {
		this.createdAt = LocalDateTime.now();
		this.updatedAt = LocalDateTime.now();
		validateState();
	}

	@PreUpdate
	protected void onUpdate() {
		this.updatedAt = LocalDateTime.now();
		validateState();
	}

	private void validateState() {
		if (this.name == null || this.name.trim().isEmpty()) {
			throw new IllegalStateException("Feature flag name cannot be null or empty");
		}
		if (this.rolloutPercentage < 0 || this.rolloutPercentage > 100) {
			throw new IllegalStateException("Rollout percentage must be between 0 and 100");
		}
		if (whitelistUsers != null && blacklistUsers != null) {
			for (String user : whitelistUsers) {
				if (blacklistUsers.contains(user)) {
					throw new IllegalStateException("User '" + user + "' cannot be in both whitelist and blacklist");
				}
			}
		}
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

	public LocalDateTime getUpdatedAt() {
		return updatedAt;
	}

}
