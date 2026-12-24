package ru.otus.library.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.otus.library.domain.Book;
import ru.otus.library.domain.Comment;
import ru.otus.library.exception.AuthorNotFoundException;
import ru.otus.library.exception.BookNotFoundException;
import ru.otus.library.exception.GenreNotFoundException;
import ru.otus.library.service.BookService;

import java.util.List;

@ShellComponent
public class BookCommands {

    private static final String[] HEADERS = {"ID", "Title", "Author", "Genre"};

    private final BookService bookService;
    private final TableRenderer tableRenderer;

    public BookCommands(BookService bookService, TableRenderer tableRenderer) {
        this.bookService = bookService;
        this.tableRenderer = tableRenderer;
    }

    @ShellMethod(key = "book add", value = "Add a new book")
    public String add(@ShellOption(value = "--title", help = "Book title") String title,
                      @ShellOption(value = "--author-id", help = "Existing author id") long authorId,
                      @ShellOption(value = "--genre-id", help = "Existing genre id") long genreId) {
        try {
            return "Book created with id " + bookService.add(title, authorId, genreId);
        } catch (AuthorNotFoundException | GenreNotFoundException e) {
            return e.getMessage();
        }
    }

    @ShellMethod(key = "book list", value = "List all books")
    public String list() {
        List<Book> books = bookService.findAll();
        if (books.isEmpty()) {
            return "No books found";
        }
        List<String[]> rows = books.stream()
                .map(book -> new String[]{
                        String.valueOf(book.getId()),
                        book.getTitle(),
                        book.getAuthor().getName(),
                        book.getGenre().getName()})
                .toList();
        return tableRenderer.render(HEADERS, rows);
    }

    @ShellMethod(key = "book show", value = "Show a book by id")
    public String show(@ShellOption(value = "--id", help = "Book id") long id) {
        return bookService.findById(id)
                .map(this::describe)
                .orElse("Book with id " + id + " not found");
    }

    @ShellMethod(key = "book update", value = "Update an existing book")
    public String update(@ShellOption(value = "--id", help = "Book id") long id,
                         @ShellOption(value = "--title", help = "New title") String title,
                         @ShellOption(value = "--author-id", help = "New author id") long authorId,
                         @ShellOption(value = "--genre-id", help = "New genre id") long genreId) {
        try {
            bookService.update(id, title, authorId, genreId);
            return "Book " + id + " updated";
        } catch (BookNotFoundException | AuthorNotFoundException | GenreNotFoundException e) {
            return e.getMessage();
        }
    }

    @ShellMethod(key = "book delete", value = "Delete a book by id")
    public String delete(@ShellOption(value = "--id", help = "Book id") long id) {
        return bookService.deleteById(id)
                ? "Book " + id + " deleted"
                : "Book with id " + id + " not found";
    }

    private String describe(Book book) {
        StringBuilder description = new StringBuilder("""
                id:     %d
                title:  %s
                author: %s (id %d)
                genre:  %s (id %d)""".formatted(
                book.getId(), book.getTitle(),
                book.getAuthor().getName(), book.getAuthor().getId(),
                book.getGenre().getName(), book.getGenre().getId()));
        if (!book.getComments().isEmpty()) {
            description.append("\ncomments:");
            for (Comment comment : book.getComments()) {
                description.append("\n  ").append(comment.getId()).append(": ").append(comment.getText());
            }
        }
        return description.toString();
    }
}
