package ru.otus.library.dao;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.library.domain.Author;
import ru.otus.library.domain.Book;
import ru.otus.library.domain.Comment;
import ru.otus.library.domain.Genre;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookDaoJpaTest {

    @Autowired
    private BookDao bookDao;

    @Autowired
    private AuthorDao authorDao;

    @Autowired
    private GenreDao genreDao;

    @Autowired
    private CommentDao commentDao;

    @Test
    void findByIdReturnsBookWithAuthorGenreAndComments() {
        long seedId = bookDao.findAll().stream()
                .filter(book -> book.getTitle().equals("War and Peace"))
                .findFirst()
                .orElseThrow()
                .getId();

        Book found = bookDao.findById(seedId).orElseThrow();

        assertThat(found.getTitle()).isEqualTo("War and Peace");
        assertThat(found.getAuthor().getName()).isEqualTo("Leo Tolstoy");
        assertThat(found.getGenre().getName()).isEqualTo("Novel");
        assertThat(found.getComments())
                .extracting(Comment::getText)
                .containsExactly("Read it back in school and still could not stop");
    }

    @Test
    void findAllContainsSeedBooks() {
        assertThat(bookDao.findAll())
                .extracting(Book::getTitle)
                .contains("War and Peace", "Effective Java", "Clean Code");
    }

    @Test
    void insertStoresBookWithAuthorAndGenre() {
        Author author = persistAuthor("Frank Herbert");
        Genre genre = persistGenre("Science Fiction");

        long id = bookDao.insert(new Book("Dune", author, genre));

        Book stored = bookDao.findById(id).orElseThrow();
        assertThat(stored.getTitle()).isEqualTo("Dune");
        assertThat(stored.getAuthor().getName()).isEqualTo("Frank Herbert");
        assertThat(stored.getGenre().getName()).isEqualTo("Science Fiction");
        assertThat(stored.getComments()).isEmpty();
    }

    @Test
    void updateChangesTitleAuthorAndGenre() {
        long id = bookDao.insert(new Book("Old Title", persistAuthor("Old Author"), persistGenre("Old Genre")));
        Book book = bookDao.findById(id).orElseThrow();
        Comment comment = new Comment("Should survive the update", book);
        book.addComment(comment);
        commentDao.insert(comment);

        book.setTitle("New Title");
        book.setAuthor(persistAuthor("New Author"));
        book.setGenre(persistGenre("New Genre"));
        bookDao.update(book);

        Book updated = bookDao.findById(id).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("New Title");
        assertThat(updated.getAuthor().getName()).isEqualTo("New Author");
        assertThat(updated.getGenre().getName()).isEqualTo("New Genre");
        assertThat(updated.getComments())
                .extracting(Comment::getText)
                .containsExactly("Should survive the update");
    }

    @Test
    void deleteByIdRemovesBookWithComments() {
        long id = bookDao.insert(new Book("Temporary", persistAuthor("Author"), persistGenre("Genre")));
        Book book = bookDao.findById(id).orElseThrow();
        Comment comment = new Comment("Gone with the book", book);
        book.addComment(comment);
        commentDao.insert(comment);

        assertThat(bookDao.deleteById(id)).isTrue();
        assertThat(bookDao.findById(id)).isEmpty();
        assertThat(commentDao.findById(comment.getId())).isEmpty();
    }

    @Test
    void deleteByIdReturnsFalseForMissingBook() {
        assertThat(bookDao.deleteById(9999)).isFalse();
    }

    @Test
    void findByIdReturnsEmptyForMissingBook() {
        assertThat(bookDao.findById(9999)).isEmpty();
    }

    private Author persistAuthor(String name) {
        long id = authorDao.insert(new Author(name));
        return authorDao.findById(id).orElseThrow();
    }

    private Genre persistGenre(String name) {
        long id = genreDao.insert(new Genre(name));
        return genreDao.findById(id).orElseThrow();
    }
}
