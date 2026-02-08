package org.springframework.samples.petclinic.featureflag.repository;

import org.springframework.samples.petclinic.featureflag.domain.FeatureFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, Long> {

	Optional<FeatureFlag> findByName(String name);

}
