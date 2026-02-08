package org.springframework.samples.petclinic.featureflag.service;

import org.springframework.samples.petclinic.featureflag.domain.FeatureFlag;
import org.springframework.samples.petclinic.featureflag.dto.FeatureFlagRequestDTO;
import org.springframework.samples.petclinic.featureflag.evaluator.FeatureFlagEvaluator;
import org.springframework.samples.petclinic.featureflag.exception.InvalidFeatureFlagStateException;
import org.springframework.samples.petclinic.featureflag.repository.FeatureFlagRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class FeatureFlagService {

	private static final Logger logger = LoggerFactory.getLogger(FeatureFlagService.class);

	private final FeatureFlagRepository repository;

	private final FeatureFlagEvaluator evaluator;

	public FeatureFlagService(FeatureFlagRepository repository, FeatureFlagEvaluator evaluator) {
		this.repository = repository;
		this.evaluator = evaluator;
	}

	public FeatureFlag createFlag(FeatureFlagRequestDTO dto) {
		if (repository.findByName(dto.getName()).isPresent()) {
			throw new InvalidFeatureFlagStateException("Feature flag with name '" + dto.getName() + "' already exists");
		}
		FeatureFlag flag = new FeatureFlag();
		updateFlagFromDto(flag, dto);
		return repository.save(flag);
	}

	public FeatureFlag updateFlag(Long id, FeatureFlagRequestDTO dto) {
		FeatureFlag flag = repository.findById(id)
			.orElseThrow(() -> new InvalidFeatureFlagStateException("Feature flag not found with id: " + id));
		// If name is changing, check uniqueness
		if (!flag.getName().equals(dto.getName()) && repository.findByName(dto.getName()).isPresent()) {
			throw new InvalidFeatureFlagStateException("Feature flag with name '" + dto.getName() + "' already exists");
		}
		updateFlagFromDto(flag, dto);
		return repository.save(flag);
	}

	public void deleteFlag(Long id) {
		if (!repository.existsById(id)) {
			throw new InvalidFeatureFlagStateException("Feature flag not found with id: " + id);
		}
		repository.deleteById(id);
	}

	@Transactional(readOnly = true)
	public List<FeatureFlag> getAllFlags() {
		return repository.findAll();
	}

	@Transactional(readOnly = true)
	public FeatureFlag getFlagByName(String name) {
		return repository.findByName(name)
			.orElseThrow(() -> new InvalidFeatureFlagStateException("Feature flag not found with name: " + name));
	}

	@Transactional(readOnly = true)
	public FeatureFlag getFlagById(Long id) {
		return repository.findById(id)
			.orElseThrow(() -> new InvalidFeatureFlagStateException("Feature flag not found with id: " + id));
	}

	public boolean evaluateFlag(String name, String userIdentifier) {
		Optional<FeatureFlag> flagOpt = repository.findByName(name);
		if (flagOpt.isEmpty()) {
			logger.warn("Feature flag '{}' not found. Defaulting to FALSE.", name);
			return false;
		}
		boolean result = evaluator.evaluate(flagOpt.get(), userIdentifier);
		logger.debug("Evaluated flag '{}' for user '{}': {}", name, userIdentifier, result);
		return result;
	}

	private void updateFlagFromDto(FeatureFlag flag, FeatureFlagRequestDTO dto) {
		flag.setName(dto.getName());
		flag.setEnabled(dto.isEnabled());
		flag.setGloballyDisabled(dto.isGloballyDisabled());
		flag.setRolloutPercentage(dto.getRolloutPercentage());
		flag.setDescription(dto.getDescription());
		flag.setWhitelistUsers(dto.getWhitelistUsers());
		flag.setBlacklistUsers(dto.getBlacklistUsers());
	}

}
