package ru.otus.library.shell;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import ru.otus.library.domain.Author;
import ru.otus.library.service.AuthorService;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthorCommandsTest {

    @Mock
    private AuthorService authorService;

    private AuthorCommands authorCommands;

    @BeforeEach
    void setUp() {
        authorCommands = new AuthorCommands(authorService, new TableRenderer());
    }

    @Test
    void addCreatesAuthor() {
        when(authorService.add("Leo Tolstoy")).thenReturn(7L);

        assertThat(authorCommands.add("Leo Tolstoy")).isEqualTo("Author created with id 7");
    }

    @Test
    void listRendersAuthors() {
        when(authorService.findAll()).thenReturn(List.of(
                author(1L, "Leo Tolstoy"),
                author(2L, "Joshua Bloch")));

        assertThat(authorCommands.list())
                .contains("Leo Tolstoy")
                .contains("Joshua Bloch");
    }

    @Test
    void listReportsWhenThereAreNoAuthors() {
        when(authorService.findAll()).thenReturn(List.of());

        assertThat(authorCommands.list()).isEqualTo("No authors found");
    }

    @Test
    void deleteReportsMissingAuthor() {
        when(authorService.deleteById(5)).thenReturn(false);

        assertThat(authorCommands.delete(5)).isEqualTo("Author with id 5 not found");
    }

    @Test
    void deleteRemovesAuthor() {
        when(authorService.deleteById(5)).thenReturn(true);

        assertThat(authorCommands.delete(5)).isEqualTo("Author 5 deleted");
    }

    @Test
    void deleteReportsReferencedAuthor() {
        when(authorService.deleteById(1)).thenThrow(new DataIntegrityViolationException("fk constraint"));

        assertThat(authorCommands.delete(1))
                .isEqualTo("Cannot delete author 1: the author is referenced by books");
    }

    private Author author(long id, String name) {
        Author author = new Author(name);
        author.setId(id);
        return author;
    }
}
