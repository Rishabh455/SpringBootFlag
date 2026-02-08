package org.springframework.samples.petclinic.featureflag.exception;

public class FeatureFlagException extends RuntimeException {

	public FeatureFlagException(String message) {
		super(message);
	}

}
