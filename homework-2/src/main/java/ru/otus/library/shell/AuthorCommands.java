package ru.otus.library.shell;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.otus.library.domain.Author;
import ru.otus.library.service.AuthorService;

import java.util.List;

@ShellComponent
public class AuthorCommands {

    private static final String[] HEADERS = {"ID", "Name"};

    private final AuthorService authorService;
    private final TableRenderer tableRenderer;

    public AuthorCommands(AuthorService authorService, TableRenderer tableRenderer) {
        this.authorService = authorService;
        this.tableRenderer = tableRenderer;
    }

    @ShellMethod(key = "author add", value = "Add a new author")
    public String add(@ShellOption(value = "--name", help = "Author name") String name) {
        return "Author created with id " + authorService.add(name);
    }

    @ShellMethod(key = "author list", value = "List all authors")
    public String list() {
        List<Author> authors = authorService.findAll();
        if (authors.isEmpty()) {
            return "No authors found";
        }
        List<String[]> rows = authors.stream()
                .map(author -> new String[]{String.valueOf(author.getId()), author.getName()})
                .toList();
        return tableRenderer.render(HEADERS, rows);
    }

    @ShellMethod(key = "author delete", value = "Delete an author by id")
    public String delete(@ShellOption(value = "--id", help = "Author id") long id) {
        try {
            return authorService.deleteById(id)
                    ? "Author " + id + " deleted"
                    : "Author with id " + id + " not found";
        } catch (DataIntegrityViolationException e) {
            return "Cannot delete author " + id + ": the author is referenced by books";
        }
    }
}
