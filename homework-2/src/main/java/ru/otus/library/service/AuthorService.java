package ru.otus.library.service;

import ru.otus.library.domain.Author;

import java.util.List;

public interface AuthorService {

    long add(String name);

    List<Author> findAll();

    boolean deleteById(long id);
}
