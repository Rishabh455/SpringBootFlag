package org.springframework.samples.petclinic.featureflag.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(FeatureDisabledException.class)
	public ResponseEntity<Object> handleFeatureDisabled(FeatureDisabledException ex, WebRequest request) {
		return buildErrorResponse(ex, HttpStatus.FORBIDDEN, request);
	}

	@ExceptionHandler(InvalidFeatureFlagStateException.class)
	public ResponseEntity<Object> handleInvalidState(InvalidFeatureFlagStateException ex, WebRequest request) {
		// If it's a "not found" type error in disguise, we might want 404, but for
		// generic invalid state (like duplicates), 400 or 409 is appropriate.
		// For simplicity, checking message for "not found" logic
		HttpStatus status = HttpStatus.BAD_REQUEST;
		if (ex.getMessage().contains("not found")) {
			status = HttpStatus.NOT_FOUND;
		}
		else if (ex.getMessage().contains("already exists")) {
			status = HttpStatus.CONFLICT;
		}

		return buildErrorResponse(ex, status, request);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<Object> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
		String errors = ex.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(error -> error.getField() + ": " + error.getDefaultMessage())
			.collect(Collectors.joining(", "));

		Map<String, Object> body = new LinkedHashMap<>();
		body.put("timestamp", LocalDateTime.now());
		body.put("status", HttpStatus.BAD_REQUEST.value());
		body.put("error", "Validation Failed");
		body.put("message", errors);
		body.put("path", request.getDescription(false).replace("uri=", ""));

		return new ResponseEntity<>(body, HttpStatus.BAD_REQUEST);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<Object> handleGlobalException(Exception ex, WebRequest request) {
		return buildErrorResponse(ex, HttpStatus.INTERNAL_SERVER_ERROR, request);
	}

	private ResponseEntity<Object> buildErrorResponse(Exception ex, HttpStatus status, WebRequest request) {
		Map<String, Object> body = new LinkedHashMap<>();
		body.put("timestamp", LocalDateTime.now());
		body.put("status", status.value());
		body.put("error", status.getReasonPhrase());
		body.put("message", ex.getMessage());
		body.put("path", request.getDescription(false).replace("uri=", ""));

		return new ResponseEntity<>(body, status);
	}

}
