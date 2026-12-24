package ru.otus.library.exception;

public class GenreNotFoundException extends RuntimeException {

    public GenreNotFoundException(long id) {
        super("Genre with id " + id + " not found");
    }
}
