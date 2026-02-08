package org.springframework.samples.petclinic.featureflag.aspect;

import org.springframework.samples.petclinic.featureflag.annotation.FeatureToggle;
import org.springframework.samples.petclinic.featureflag.exception.FeatureDisabledException;
import org.springframework.samples.petclinic.featureflag.service.FeatureFlagService;
import jakarta.servlet.http.HttpServletRequest;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Optional;

@Aspect
@Component
public class FeatureToggleAspect {

	private final FeatureFlagService featureFlagService;

	public FeatureToggleAspect(FeatureFlagService featureFlagService) {
		this.featureFlagService = featureFlagService;
	}

	@Around("@annotation(org.springframework.samples.petclinic.featureflag.annotation.FeatureToggle)")
	public Object checkFeatureToggle(ProceedingJoinPoint joinPoint) throws Throwable {
		MethodSignature signature = (MethodSignature) joinPoint.getSignature();
		Method method = signature.getMethod();
		FeatureToggle featureToggle = method.getAnnotation(FeatureToggle.class);

		String flagName = featureToggle.value();
		String userParamName = featureToggle.userIdentifier();
		String userIdentifier = null;

		// 1. Try to resolve user from method parameter if specified
		if (StringUtils.hasText(userParamName)) {
			String[] parameterNames = signature.getParameterNames();
			Object[] args = joinPoint.getArgs();
			for (int i = 0; i < parameterNames.length; i++) {
				if (userParamName.equals(parameterNames[i])) {
					if (args[i] instanceof String) {
						userIdentifier = (String) args[i];
					}
					else if (args[i] != null) {
						userIdentifier = args[i].toString();
					}
					break;
				}
			}
		}

		// 2. If not found, try to resolve from HTTP header X-User-Id
		if (!StringUtils.hasText(userIdentifier)) {
			userIdentifier = getHeader("X-User-Id");
		}

		// 3. Evaluate flag
		boolean isEnabled = featureFlagService.evaluateFlag(flagName, userIdentifier);

		if (!isEnabled) {
			throw new FeatureDisabledException("Feature '" + flagName + "' is disabled.");
		}

		return joinPoint.proceed();
	}

	private String getHeader(String headerName) {
		return Optional.ofNullable(RequestContextHolder.getRequestAttributes())
			.filter(ServletRequestAttributes.class::isInstance)
			.map(ServletRequestAttributes.class::cast)
			.map(ServletRequestAttributes::getRequest)
			.map(request -> request.getHeader(headerName))
			.orElse(null);
	}

}
