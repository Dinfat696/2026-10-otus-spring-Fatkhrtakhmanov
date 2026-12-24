package ru.otus.library.exception;

public class AuthorNotFoundException extends RuntimeException {

    public AuthorNotFoundException(long id) {
        super("Author with id " + id + " not found");
    }
}
