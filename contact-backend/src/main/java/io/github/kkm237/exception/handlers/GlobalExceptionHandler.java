package io.github.kkm237.exception.handlers;



import io.github.kkm237.exception.*;
import org.apache.coyote.BadRequestException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;


/**
 * @author maximilien kengne kongne
 * email : maximiliendenver@gmail.com
 */

@RestControllerAdvice
public class GlobalExceptionHandler {






        @ExceptionHandler(ResourceNotFoundException.class)
        public ResponseEntity<ErrorResponse> handleNotFound(ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        }

        @ExceptionHandler(BadRequestException.class)
        public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        }

        @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ErrorResponse> handleAccessDenied(AccessDeniedException ex) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(new ErrorResponse(HttpStatus.FORBIDDEN.value(), ex.getMessage()));
        }

        @ExceptionHandler(BadCredentialsException.class)
        public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(new ErrorResponse(HttpStatus.UNAUTHORIZED.value(), "Invalid username or password"));
        }

        @ExceptionHandler(MethodArgumentNotValidException.class)
        public ResponseEntity<ValidationErrorResponse> handleValidationErrors(MethodArgumentNotValidException ex) {
            Map<String, String> errors = new HashMap<>();
            ex.getBindingResult().getAllErrors().forEach(error -> {
                String fieldName = ((FieldError) error).getField();
                String errorMessage = error.getDefaultMessage();
                errors.put(fieldName, errorMessage);
            });
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(new ValidationErrorResponse(HttpStatus.BAD_REQUEST.value(), "Validation failed", errors));
        }

        @ExceptionHandler(Exception.class)
        public ResponseEntity<ErrorResponse> handleGenericException(Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal server error"));
        }


    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ErrorResponse> handleGenericRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Internal server error"));
    }

        public record ErrorResponse(int status, String message, LocalDateTime timestamp) {
            public ErrorResponse(int status, String message) {
                this(status, message, LocalDateTime.now());
            }
        }

        public record ValidationErrorResponse(int status, String message,
                                              Map<String, String> errors, LocalDateTime timestamp) {
            public ValidationErrorResponse(int status, String message, Map<String, String> errors) {
                this(status, message, errors, LocalDateTime.now());
            }
        }
    }

















/*    @ExceptionHandler({BusinessLogicException.class})
    public ResponseEntity<ExceptionDetails> handleBusinessLogicException(BusinessLogicException exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.BAD_REQUEST.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return ResponseEntity.badRequest().body(details);
    }

    @ExceptionHandler({ResourceNotFoundException.class})
    public ResponseEntity<ExceptionDetails> handleResourceNotFoundException(ResourceNotFoundException exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.NOT_FOUND.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.NOT_FOUND);
    }



    @ExceptionHandler({ResourceDisabledException.class})
    public ResponseEntity<ExceptionDetails> handleExpiredJwtException(ResourceDisabledException exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.UNAUTHORIZED.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.UNAUTHORIZED);
    }*/

/*    @ExceptionHandler(FileStorageException.class)
    public ResponseEntity<ExceptionDetails> handleFileStorageException(FileStorageException exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.INTERNAL_SERVER_ERROR);
    }


    @ExceptionHandler({MethodArgumentNotValidException.class})
    public ResponseEntity<ExceptionDetails> handleMethodArgumentNotValidException(MethodArgumentNotValidException exception) {
        Map<String, String> errors = new HashMap<>();

        exception.getBindingResult().getAllErrors().forEach(objectError -> {
            if (objectError instanceof FieldError error) {
                errors.put(error.getField(), error.getDefaultMessage());
            }
        });

        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.BAD_REQUEST.value())
                .message("input data are not valid")
                .error("Validation Failed")
                .validationErrors(errors)
                .build();
        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }*/



/*    @ExceptionHandler({ConstraintViolationException.class})
    public ResponseEntity<ExceptionDetails> handleConstraintViolationException(ConstraintViolationException exception) {

         Map<String, String> errors = exception.getConstraintViolations()
                 .stream().collect(Collectors.toMap(cv -> cv.getPropertyPath().toString(), ConstraintViolation::getMessage));

        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .error("Validation Failed")
                .status(HttpStatus.BAD_REQUEST.value())
                .message("input data are not valid")
                .validationErrors(errors)
                .build();
        return new ResponseEntity<>(details, HttpStatus.BAD_REQUEST);
    }


    @ExceptionHandler(RateLimitException.class)
    public ResponseEntity<ExceptionDetails> handleInvalidFieldsInValidJson(final RateLimitException exception, final WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.TOO_MANY_REQUESTS.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.TOO_MANY_REQUESTS);
    }*/


/*    @ExceptionHandler({ExpiredJwtException.class})
    public ResponseEntity<ExceptionDetails> handleExpiredJwtException(ExpiredJwtException exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.UNAUTHORIZED.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.UNAUTHORIZED);
    }


    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public ResponseEntity<ExceptionDetails> handleMaxSizeException(MaxUploadSizeExceededException exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.CONTENT_TOO_LARGE.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.CONTENT_TOO_LARGE);
    }*/

  /*  @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ExceptionDetails> handleRedisConnectionFailure(AccessDeniedException exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.FORBIDDEN.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.FORBIDDEN);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ExceptionDetails> handleException(Exception exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.INTERNAL_SERVER_ERROR);
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ExceptionDetails> handleRuntimeException(RuntimeException exception, WebRequest request) {
        ExceptionDetails details = ExceptionDetails.builder()
                .timestamp(UtilsApp.getCurrentDate())
                .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
                .message(exception.getMessage())
                .error(" ")
                .build();
        return new ResponseEntity<>(details, HttpStatus.INTERNAL_SERVER_ERROR);
    }*/


