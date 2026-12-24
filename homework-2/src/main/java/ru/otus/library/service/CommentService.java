package ru.otus.library.service;

import ru.otus.library.domain.Comment;

import java.util.List;

public interface CommentService {

    long add(long bookId, String text);

    List<Comment> findByBookId(long bookId);

    List<Comment> findAll();

    void update(long id, String text);

    boolean deleteById(long id);
}
