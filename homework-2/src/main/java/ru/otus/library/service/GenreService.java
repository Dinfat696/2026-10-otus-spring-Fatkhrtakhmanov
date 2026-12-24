package ru.otus.library.service;

import ru.otus.library.domain.Genre;

import java.util.List;

public interface GenreService {

    long add(String name);

    List<Genre> findAll();

    boolean deleteById(long id);
}
