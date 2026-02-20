package io.github.kkm237.exception;


public class FileStorageException extends RuntimeException {

    private FileStorageException() {}

    public FileStorageException(String message) {
        super(message);
    }
}
