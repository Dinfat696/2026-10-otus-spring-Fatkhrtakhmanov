package ru.otus.library.service;

import ru.otus.library.domain.Book;

import java.util.List;
import java.util.Optional;

public interface BookService {

    long add(String title, long authorId, long genreId);

    Optional<Book> findById(long id);

    List<Book> findAll();

    void update(long id, String title, long authorId, long genreId);

    boolean deleteById(long id);
}
