package ru.otus.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.library.dao.BookDao;
import ru.otus.library.dao.CommentDao;
import ru.otus.library.domain.Book;
import ru.otus.library.domain.Comment;
import ru.otus.library.exception.BookNotFoundException;
import ru.otus.library.exception.CommentNotFoundException;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentDao commentDao;
    private final BookDao bookDao;

    public CommentServiceImpl(CommentDao commentDao, BookDao bookDao) {
        this.commentDao = commentDao;
        this.bookDao = bookDao;
    }

    @Override
    @Transactional
    public long add(long bookId, String text) {
        Book book = bookDao.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        Comment comment = new Comment(text, book);
        book.addComment(comment);
        return commentDao.insert(comment);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Comment> findByBookId(long bookId) {
        bookDao.findById(bookId).orElseThrow(() -> new BookNotFoundException(bookId));
        return commentDao.findByBookId(bookId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Comment> findAll() {
        return commentDao.findAll();
    }

    @Override
    @Transactional
    public void update(long id, String text) {
        Comment comment = commentDao.findById(id).orElseThrow(() -> new CommentNotFoundException(id));
        comment.setText(text);
        commentDao.update(comment);
    }

    @Override
    @Transactional
    public boolean deleteById(long id) {
        return commentDao.deleteById(id);
    }
}
