package org.springframework.samples.petclinic.featureflag.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Annotation to enforce feature flags on methods.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface FeatureToggle {

	/**
	 * The name of the feature flag to check.
	 */
	String value();

	/**
	 * Optional: The name of the method parameter that contains the user identifier. If
	 * not provided, the aspect will attempt to resolve it from the HTTP header or use
	 * null.
	 */
	String userIdentifier() default "";

}
