package ru.otus.library.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.library.domain.Book;
import ru.otus.library.domain.Comment;
import ru.otus.library.exception.AuthorNotFoundException;
import ru.otus.library.exception.BookNotFoundException;
import ru.otus.library.exception.GenreNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class BookServiceImplTest {

    @Autowired
    private BookService bookService;

    @Autowired
    private AuthorService authorService;

    @Autowired
    private GenreService genreService;

    @Autowired
    private CommentService commentService;

    @Test
    void addSavesBookAndReturnsId() {
        long authorId = seedAuthorId("Leo Tolstoy");
        long genreId = seedGenreId("Novel");

        long id = bookService.add("Anna Karenina", authorId, genreId);

        assertThat(id).isPositive();
        assertThat(bookService.findAll())
                .extracting(Book::getTitle)
                .contains("Anna Karenina");
    }

    @Test
    void addThrowsWhenAuthorIsMissing() {
        assertThatThrownBy(() -> bookService.add("Title", 9999, 1))
                .isInstanceOf(AuthorNotFoundException.class)
                .hasMessage("Author with id 9999 not found");
    }

    @Test
    void addThrowsWhenGenreIsMissing() {
        long authorId = seedAuthorId("Leo Tolstoy");

        assertThatThrownBy(() -> bookService.add("Title", authorId, 9999))
                .isInstanceOf(GenreNotFoundException.class)
                .hasMessage("Genre with id 9999 not found");
    }

    @Test
    void updateChangesBookAndKeepsComments() {
        long authorId = seedAuthorId("Leo Tolstoy");
        long genreId = seedGenreId("Novel");
        long otherAuthorId = seedAuthorId("Joshua Bloch");
        long otherGenreId = seedGenreId("Technical");
        long id = bookService.add("Old Title", authorId, genreId);
        commentService.add(id, "Should survive the update");

        bookService.update(id, "New Title", otherAuthorId, otherGenreId);

        Book updated = bookService.findById(id).orElseThrow();
        assertThat(updated.getTitle()).isEqualTo("New Title");
        assertThat(updated.getAuthor().getName()).isEqualTo("Joshua Bloch");
        assertThat(updated.getGenre().getName()).isEqualTo("Technical");
        assertThat(updated.getComments())
                .extracting(Comment::getText)
                .containsExactly("Should survive the update");
    }

    @Test
    void updateThrowsWhenBookIsMissing() {
        assertThatThrownBy(() -> bookService.update(9999, "Title", 1, 1))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book with id 9999 not found");
    }

    @Test
    void deleteByIdRemovesBookWithComments() {
        long id = bookService.add("Temporary", seedAuthorId("Leo Tolstoy"), seedGenreId("Novel"));
        commentService.add(id, "Gone with the book");

        assertThat(bookService.deleteById(id)).isTrue();
        assertThat(bookService.findById(id)).isEmpty();
        assertThat(commentService.findAll())
                .extracting(Comment::getText)
                .doesNotContain("Gone with the book");
    }

    @Test
    void deleteByIdReturnsFalseForMissingBook() {
        assertThat(bookService.deleteById(9999)).isFalse();
    }

    private long seedAuthorId(String name) {
        return authorService.findAll().stream()
                .filter(author -> author.getName().equals(name))
                .map(author -> author.getId())
                .findFirst()
                .orElseThrow();
    }

    private long seedGenreId(String name) {
        return genreService.findAll().stream()
                .filter(genre -> genre.getName().equals(name))
                .map(genre -> genre.getId())
                .findFirst()
                .orElseThrow();
    }
}
