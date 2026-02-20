package io.github.kkm237.exception;


public class BusinessLogicException extends RuntimeException {

    private BusinessLogicException() {}

    public BusinessLogicException(String message) {
        super(message);
    }
}
