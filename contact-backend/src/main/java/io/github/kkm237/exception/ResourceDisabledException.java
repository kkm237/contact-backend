package io.github.kkm237.exception;


public class ResourceDisabledException extends RuntimeException {

    private ResourceDisabledException() {}

    public ResourceDisabledException(String message) {
        super(message);
    }
}
