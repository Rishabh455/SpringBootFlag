package org.springframework.samples.petclinic.owner;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.samples.petclinic.featureflag.annotation.FeatureToggle;

@Service
public class OwnerSearchService {

	private final OwnerRepository owners;

	public OwnerSearchService(OwnerRepository owners) {
		this.owners = owners;
	}

	@Transactional(readOnly = true)
	@FeatureToggle(value = "owner-search-feature")
	public Page<Owner> findByLastNameStartingWith(String lastName, Pageable pageable) {
		return owners.findByLastNameStartingWith(lastName, pageable);
	}

}
