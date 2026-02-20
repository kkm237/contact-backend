package io.github.kkm237.exception;


public class AccessDeniedException extends RuntimeException {

    private AccessDeniedException() {}

    public AccessDeniedException(String message) {
        super(message);
    }
}
