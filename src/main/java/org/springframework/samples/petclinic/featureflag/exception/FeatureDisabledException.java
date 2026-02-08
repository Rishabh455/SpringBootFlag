package org.springframework.samples.petclinic.featureflag.exception;

public class FeatureDisabledException extends FeatureFlagException {

	public FeatureDisabledException(String message) {
		super(message);
	}

}
