package io.github.kkm237.exception;

import lombok.Builder;

import java.util.Date;
import java.util.Map;

@Builder
public record ExceptionDetails(Date timestamp, Integer status, String error, String message, Map<String, String> validationErrors) { }
