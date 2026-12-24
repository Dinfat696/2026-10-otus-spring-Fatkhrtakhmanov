package ru.otus.library.dao;

import ru.otus.library.domain.Comment;

import java.util.List;
import java.util.Optional;

public interface CommentDao {

    long insert(Comment comment);

    void update(Comment comment);

    boolean deleteById(long id);

    Optional<Comment> findById(long id);

    List<Comment> findByBookId(long bookId);

    List<Comment> findAll();
}
