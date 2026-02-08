package org.springframework.samples.petclinic.featureflag.exception;

public class InvalidFeatureFlagStateException extends FeatureFlagException {

	public InvalidFeatureFlagStateException(String message) {
		super(message);
	}

}
