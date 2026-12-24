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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CommentDaoJpaTest {

    @Autowired
    private CommentDao commentDao;

    @Autowired
    private BookDao bookDao;

    @Autowired
    private AuthorDao authorDao;

    @Autowired
    private GenreDao genreDao;

    @Test
    void insertAssignsGeneratedIdAndCanBeRead() {
        long id = commentDao.insert(new Comment("Nice read", persistBook("Dune")));

        Comment stored = commentDao.findById(id).orElseThrow();
        assertThat(id).isPositive();
        assertThat(stored.getText()).isEqualTo("Nice read");
        assertThat(stored.getBook().getTitle()).isEqualTo("Dune");
    }

    @Test
    void findAllContainsSeedComments() {
        assertThat(commentDao.findAll())
                .extracting(Comment::getText)
                .contains("Read it back in school and still could not stop",
                        "A must-have for every Java developer",
                        "Changed the way I write code");
    }

    @Test
    void findByBookIdReturnsOnlyCommentsOfThatBook() {
        long seedId = bookDao.findAll().stream()
                .filter(book -> book.getTitle().equals("War and Peace"))
                .findFirst()
                .orElseThrow()
                .getId();

        List<Comment> comments = commentDao.findByBookId(seedId);

        assertThat(comments)
                .extracting(Comment::getText)
                .containsExactly("Read it back in school and still could not stop");
    }

    @Test
    void findByBookIdReturnsEmptyForBookWithoutComments() {
        long id = bookDao.insert(persistBook("Book Without Comments"));

        assertThat(commentDao.findByBookId(id)).isEmpty();
    }

    @Test
    void updateChangesText() {
        long id = commentDao.insert(new Comment("Old text", persistBook("Dune")));

        Comment comment = commentDao.findById(id).orElseThrow();
        comment.setText("New text");
        commentDao.update(comment);

        assertThat(commentDao.findById(id))
                .map(Comment::getText)
                .contains("New text");
    }

    @Test
    void deleteByIdRemovesComment() {
        long id = commentDao.insert(new Comment("Temporary", persistBook("Dune")));

        assertThat(commentDao.deleteById(id)).isTrue();
        assertThat(commentDao.findById(id)).isEmpty();
    }

    @Test
    void deleteByIdReturnsFalseForMissingComment() {
        assertThat(commentDao.deleteById(9999)).isFalse();
    }

    @Test
    void findByIdReturnsEmptyForMissingComment() {
        assertThat(commentDao.findById(9999)).isEmpty();
    }

    private Book persistBook(String title) {
        long authorId = authorDao.insert(new Author("Test Author"));
        long genreId = genreDao.insert(new Genre("Test Genre"));
        long bookId = bookDao.insert(new Book(title,
                authorDao.findById(authorId).orElseThrow(),
                genreDao.findById(genreId).orElseThrow()));
        return bookDao.findById(bookId).orElseThrow();
    }
}
