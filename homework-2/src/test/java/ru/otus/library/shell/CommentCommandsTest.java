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
import ru.otus.library.exception.BookNotFoundException;
import ru.otus.library.exception.CommentNotFoundException;
import ru.otus.library.service.CommentService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CommentCommandsTest {

    @Mock
    private CommentService commentService;

    private CommentCommands commentCommands;

    @BeforeEach
    void setUp() {
        commentCommands = new CommentCommands(commentService, new TableRenderer());
    }

    @Test
    void addCreatesComment() {
        when(commentService.add(1, "Great book")).thenReturn(4L);

        assertThat(commentCommands.add(1, "Great book"))
                .isEqualTo("Comment created with id 4");
    }

    @Test
    void addFailsWhenBookIsMissing() {
        when(commentService.add(99, "Text")).thenThrow(new BookNotFoundException(99));

        assertThat(commentCommands.add(99, "Text"))
                .isEqualTo("Book with id 99 not found");
    }

    @Test
    void listRendersComments() {
        when(commentService.findAll()).thenReturn(List.of(
                comment(1L, "A must-have for every Java developer", "Effective Java")));

        assertThat(commentCommands.list())
                .contains("A must-have for every Java developer")
                .contains("Effective Java");
    }

    @Test
    void listReportsWhenThereAreNoComments() {
        when(commentService.findAll()).thenReturn(List.of());

        assertThat(commentCommands.list()).isEqualTo("No comments found");
    }

    @Test
    void byBookRendersComments() {
        when(commentService.findByBookId(1)).thenReturn(List.of(
                comment(4L, "Read it back in school and still could not stop", "War and Peace")));

        assertThat(commentCommands.byBook(1))
                .contains("Read it back in school and still could not stop")
                .contains("War and Peace");
    }

    @Test
    void byBookReportsWhenThereAreNoComments() {
        when(commentService.findByBookId(5)).thenReturn(List.of());

        assertThat(commentCommands.byBook(5))
                .isEqualTo("No comments found for book 5");
    }

    @Test
    void byBookReportsMissingBook() {
        when(commentService.findByBookId(99)).thenThrow(new BookNotFoundException(99));

        assertThat(commentCommands.byBook(99))
                .isEqualTo("Book with id 99 not found");
    }

    @Test
    void updateChangesComment() {
        assertThat(commentCommands.update(5, "New text")).isEqualTo("Comment 5 updated");
        verify(commentService).update(5, "New text");
    }

    @Test
    void updateReportsMissingComment() {
        doThrow(new CommentNotFoundException(5)).when(commentService).update(5, "New text");

        assertThat(commentCommands.update(5, "New text"))
                .isEqualTo("Comment with id 5 not found");
    }

    @Test
    void deleteReportsMissingComment() {
        when(commentService.deleteById(5)).thenReturn(false);

        assertThat(commentCommands.delete(5)).isEqualTo("Comment with id 5 not found");
    }

    @Test
    void deleteRemovesComment() {
        when(commentService.deleteById(5)).thenReturn(true);

        assertThat(commentCommands.delete(5)).isEqualTo("Comment 5 deleted");
    }

    private Comment comment(long id, String text, String bookTitle) {
        Book book = book(bookTitle);
        Comment comment = new Comment(text, book);
        comment.setId(id);
        return comment;
    }

    private Book book(String title) {
        Author author = new Author("Leo Tolstoy");
        author.setId(1L);
        Genre genre = new Genre("Novel");
        genre.setId(1L);
        Book book = new Book(title, author, genre);
        book.setId(1L);
        return book;
    }
}
