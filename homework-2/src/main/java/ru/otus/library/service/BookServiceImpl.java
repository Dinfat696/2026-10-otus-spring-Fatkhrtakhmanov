package ru.otus.library.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.library.dao.AuthorDao;
import ru.otus.library.dao.BookDao;
import ru.otus.library.dao.GenreDao;
import ru.otus.library.domain.Author;
import ru.otus.library.domain.Book;
import ru.otus.library.domain.Genre;
import ru.otus.library.exception.AuthorNotFoundException;
import ru.otus.library.exception.BookNotFoundException;
import ru.otus.library.exception.GenreNotFoundException;

import java.util.List;
import java.util.Optional;

@Service
public class BookServiceImpl implements BookService {

    private final BookDao bookDao;
    private final AuthorDao authorDao;
    private final GenreDao genreDao;

    public BookServiceImpl(BookDao bookDao, AuthorDao authorDao, GenreDao genreDao) {
        this.bookDao = bookDao;
        this.authorDao = authorDao;
        this.genreDao = genreDao;
    }

    @Override
    @Transactional
    public long add(String title, long authorId, long genreId) {
        Author author = authorDao.findById(authorId).orElseThrow(() -> new AuthorNotFoundException(authorId));
        Genre genre = genreDao.findById(genreId).orElseThrow(() -> new GenreNotFoundException(genreId));
        return bookDao.insert(new Book(title, author, genre));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Book> findById(long id) {
        return bookDao.findById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Book> findAll() {
        return bookDao.findAll();
    }

    @Override
    @Transactional
    public void update(long id, String title, long authorId, long genreId) {
        Book book = bookDao.findById(id).orElseThrow(() -> new BookNotFoundException(id));
        Author author = authorDao.findById(authorId).orElseThrow(() -> new AuthorNotFoundException(authorId));
        Genre genre = genreDao.findById(genreId).orElseThrow(() -> new GenreNotFoundException(genreId));
        book.setTitle(title);
        book.setAuthor(author);
        book.setGenre(genre);
        bookDao.update(book);
    }

    @Override
    @Transactional
    public boolean deleteById(long id) {
        return bookDao.deleteById(id);
    }
}
