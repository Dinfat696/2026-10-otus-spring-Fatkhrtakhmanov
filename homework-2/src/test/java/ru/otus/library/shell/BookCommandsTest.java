package ru.otus.library.shell;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import ru.otus.library.domain.Author;
import ru.otus.library.domain.Book;
import ru.otus.library.domain.Comment;
import ru.otus.library.domain.Genre;
import ru.otus.library.exception.AuthorNotFoundException;
import ru.otus.library.exception.BookNotFoundException;
import ru.otus.library.exception.GenreNotFoundException;
import ru.otus.library.service.BookService;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BookCommandsTest {

    @Mock
    private BookService bookService;

    private BookCommands bookCommands;

    @BeforeEach
    void setUp() {
        bookCommands = new BookCommands(bookService, new TableRenderer());
    }

    @Test
    void addFailsWhenAuthorIsMissing() {
        when(bookService.add("Title", 99, 1)).thenThrow(new AuthorNotFoundException(99));

        assertThat(bookCommands.add("Title", 99, 1))
                .isEqualTo("Author with id 99 not found");
    }

    @Test
    void addFailsWhenGenreIsMissing() {
        when(bookService.add("Title", 1, 2)).thenThrow(new GenreNotFoundException(2));

        assertThat(bookCommands.add("Title", 1, 2))
                .isEqualTo("Genre with id 2 not found");
    }

    @Test
    void addCreatesBook() {
        when(bookService.add("Title", 1, 2)).thenReturn(10L);

        assertThat(bookCommands.add("Title", 1, 2))
                .isEqualTo("Book created with id 10");
    }

    @Test
    void listRendersBooks() {
        when(bookService.findAll()).thenReturn(List.of(
                book(1L, "War and Peace", "Leo Tolstoy", "Novel")));

        assertThat(bookCommands.list())
                .contains("War and Peace")
                .contains("Leo Tolstoy")
                .contains("Novel");
    }

    @Test
    void listReportsWhenThereAreNoBooks() {
        when(bookService.findAll()).thenReturn(List.of());

        assertThat(bookCommands.list()).isEqualTo("No books found");
    }

    @Test
    void showReturnsBookDetails() {
        Book warAndPeace = book(1L, "War and Peace", "Leo Tolstoy", "Novel");
        Comment comment = new Comment("Read it back in school and still could not stop", warAndPeace);
        comment.setId(4L);
        warAndPeace.addComment(comment);

        when(bookService.findById(1)).thenReturn(Optional.of(warAndPeace));

        assertThat(bookCommands.show(1))
                .contains("War and Peace")
                .contains("Leo Tolstoy")
                .contains("Novel")
                .contains("Read it back in school and still could not stop");
    }

    @Test
    void showReportsMissingBook() {
        when(bookService.findById(5)).thenReturn(Optional.empty());

        assertThat(bookCommands.show(5)).isEqualTo("Book with id 5 not found");
    }

    @Test
    void updateFailsWhenBookIsMissing() {
        doThrow(new BookNotFoundException(5)).when(bookService).update(5, "Title", 1, 1);

        assertThat(bookCommands.update(5, "Title", 1, 1))
                .isEqualTo("Book with id 5 not found");
    }

    @Test
    void updateFailsWhenAuthorIsMissing() {
        doThrow(new AuthorNotFoundException(1)).when(bookService).update(5, "Title", 1, 1);

        assertThat(bookCommands.update(5, "Title", 1, 1))
                .isEqualTo("Author with id 1 not found");
    }

    @Test
    void updateChangesBook() {
        assertThat(bookCommands.update(5, "New", 2, 3)).isEqualTo("Book 5 updated");
        verify(bookService).update(5, "New", 2, 3);
    }

    @Test
    void deleteReportsMissingBook() {
        when(bookService.deleteById(5)).thenReturn(false);

        assertThat(bookCommands.delete(5)).isEqualTo("Book with id 5 not found");
    }

    @Test
    void deleteRemovesBook() {
        when(bookService.deleteById(5)).thenReturn(true);

        assertThat(bookCommands.delete(5)).isEqualTo("Book 5 deleted");
    }

    private Book book(long id, String title, String authorName, String genreName) {
        Author author = new Author(authorName);
        author.setId(id);
        Genre genre = new Genre(genreName);
        genre.setId(id);
        Book book = new Book(title, author, genre);
        book.setId(id);
        return book;
    }
}
