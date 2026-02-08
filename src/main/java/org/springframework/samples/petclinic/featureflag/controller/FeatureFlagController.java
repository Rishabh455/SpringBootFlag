package org.springframework.samples.petclinic.featureflag.controller;

import org.springframework.samples.petclinic.featureflag.domain.FeatureFlag;
import org.springframework.samples.petclinic.featureflag.dto.FeatureFlagRequestDTO;
import org.springframework.samples.petclinic.featureflag.dto.FeatureFlagResponseDTO;
import org.springframework.samples.petclinic.featureflag.service.FeatureFlagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/feature-flags")
@Tag(name = "Feature Flags",
		description = "API for managing feature flags. Use these endpoints to create, update, delete, and evaluate feature flags for gradual rollouts and A/B testing.")
public class FeatureFlagController {

	private final FeatureFlagService service;

	public FeatureFlagController(FeatureFlagService service) {
		this.service = service;
	}

	@PostMapping
	@Operation(summary = "Create a new feature flag",
			description = "Creates a new feature flag with the specified configuration. Use this to define a new feature that can be toggled on/off or rolled out gradually to users.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "201", description = "Feature flag created successfully",
					content = @Content(mediaType = "application/json",
							schema = @Schema(implementation = FeatureFlagResponseDTO.class))),
			@ApiResponse(responseCode = "400",
					description = "Invalid input - validation failed or feature flag with this name already exists",
					content = @Content),
			@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content) })
	public ResponseEntity<FeatureFlagResponseDTO> createFlag(@Parameter(description = "Feature flag details to create",
			required = true) @Valid @RequestBody FeatureFlagRequestDTO dto) {
		FeatureFlag flag = service.createFlag(dto);
		return new ResponseEntity<>(FeatureFlagResponseDTO.fromEntity(flag), HttpStatus.CREATED);
	}

	@PutMapping("/{id}")
	@Operation(summary = "Update an existing feature flag",
			description = "Updates an existing feature flag. Use this to enable/disable features, adjust rollout percentages, or modify whitelist/blacklist users.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Feature flag updated successfully",
					content = @Content(mediaType = "application/json",
							schema = @Schema(implementation = FeatureFlagResponseDTO.class))),
			@ApiResponse(responseCode = "400", description = "Invalid input - validation failed", content = @Content),
			@ApiResponse(responseCode = "404", description = "Feature flag not found with the specified ID",
					content = @Content),
			@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content) })
	public ResponseEntity<FeatureFlagResponseDTO> updateFlag(
			@Parameter(description = "ID of the feature flag to update", required = true,
					example = "1") @PathVariable Long id,
			@Parameter(description = "Updated feature flag details",
					required = true) @Valid @RequestBody FeatureFlagRequestDTO dto) {
		FeatureFlag flag = service.updateFlag(id, dto);
		return ResponseEntity.ok(FeatureFlagResponseDTO.fromEntity(flag));
	}

	@DeleteMapping("/{id}")
	@Operation(summary = "Delete a feature flag",
			description = "Permanently deletes a feature flag. Use with caution as this cannot be undone.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "204", description = "Feature flag deleted successfully", content = @Content),
			@ApiResponse(responseCode = "404", description = "Feature flag not found with the specified ID",
					content = @Content),
			@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content) })
	public ResponseEntity<Void> deleteFlag(@Parameter(description = "ID of the feature flag to delete", required = true,
			example = "1") @PathVariable Long id) {
		service.deleteFlag(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping
	@Operation(summary = "Get all feature flags",
			description = "Retrieves a list of all feature flags in the system with their current configurations.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Successfully retrieved list of feature flags",
					content = @Content(mediaType = "application/json",
							schema = @Schema(implementation = FeatureFlagResponseDTO.class))),
			@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content) })
	public ResponseEntity<List<FeatureFlagResponseDTO>> getAllFlags() {
		List<FeatureFlagResponseDTO> flags = service.getAllFlags()
			.stream()
			.map(FeatureFlagResponseDTO::fromEntity)
			.collect(Collectors.toList());
		return ResponseEntity.ok(flags);
	}

	@GetMapping("/name/{name}")
	@Operation(summary = "Get a feature flag by name",
			description = "Retrieves a specific feature flag by its unique name.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Feature flag found",
					content = @Content(mediaType = "application/json",
							schema = @Schema(implementation = FeatureFlagResponseDTO.class))),
			@ApiResponse(responseCode = "404", description = "Feature flag not found with the specified name",
					content = @Content),
			@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content) })
	public ResponseEntity<FeatureFlagResponseDTO> getFlagByName(
			@Parameter(description = "Name of the feature flag to retrieve", required = true,
					example = "new-ui-feature") @PathVariable String name) {
		FeatureFlag flag = service.getFlagByName(name);
		return ResponseEntity.ok(FeatureFlagResponseDTO.fromEntity(flag));
	}

	@GetMapping("/evaluate")
	@Operation(summary = "Evaluate a feature flag for a specific user",
			description = "Evaluates whether a feature should be enabled for a specific user based on the flag's configuration (enabled status, rollout percentage, whitelist/blacklist). Returns true if the user should see the feature, false otherwise.")
	@ApiResponses(value = {
			@ApiResponse(responseCode = "200", description = "Feature flag evaluated successfully",
					content = @Content(mediaType = "application/json")),
			@ApiResponse(responseCode = "400", description = "Invalid input - missing required parameters",
					content = @Content),
			@ApiResponse(responseCode = "500", description = "Internal server error", content = @Content) })
	public ResponseEntity<Map<String, Object>> evaluateFlag(
			@Parameter(description = "Name of the feature flag to evaluate", required = true,
					example = "new-ui-feature") @RequestParam String name,
			@Parameter(description = "User identifier (email, username, or user ID) to evaluate the flag for",
					required = true, example = "user@example.com") @RequestParam String user) {
		boolean enabled = service.evaluateFlag(name, user);
		return ResponseEntity.ok(Map.of("flagName", name, "user", user, "enabled", enabled));
	}

}
