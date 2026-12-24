package ru.otus.library.shell;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.otus.library.domain.Genre;
import ru.otus.library.service.GenreService;

import java.util.List;

@ShellComponent
public class GenreCommands {

    private static final String[] HEADERS = {"ID", "Name"};

    private final GenreService genreService;
    private final TableRenderer tableRenderer;

    public GenreCommands(GenreService genreService, TableRenderer tableRenderer) {
        this.genreService = genreService;
        this.tableRenderer = tableRenderer;
    }

    @ShellMethod(key = "genre add", value = "Add a new genre")
    public String add(@ShellOption(value = "--name", help = "Genre name") String name) {
        return "Genre created with id " + genreService.add(name);
    }

    @ShellMethod(key = "genre list", value = "List all genres")
    public String list() {
        List<Genre> genres = genreService.findAll();
        if (genres.isEmpty()) {
            return "No genres found";
        }
        List<String[]> rows = genres.stream()
                .map(genre -> new String[]{String.valueOf(genre.getId()), genre.getName()})
                .toList();
        return tableRenderer.render(HEADERS, rows);
    }

    @ShellMethod(key = "genre delete", value = "Delete a genre by id")
    public String delete(@ShellOption(value = "--id", help = "Genre id") long id) {
        try {
            return genreService.deleteById(id)
                    ? "Genre " + id + " deleted"
                    : "Genre with id " + id + " not found";
        } catch (DataIntegrityViolationException e) {
            return "Cannot delete genre " + id + ": the genre is referenced by books";
        }
    }
}
