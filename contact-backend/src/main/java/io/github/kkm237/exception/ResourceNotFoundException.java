package io.github.kkm237.exception;


public class ResourceNotFoundException extends RuntimeException {

    private ResourceNotFoundException() {}

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
