package ru.otus.library.shell;

import org.springframework.shell.standard.ShellComponent;
import org.springframework.shell.standard.ShellMethod;
import org.springframework.shell.standard.ShellOption;
import ru.otus.library.domain.Comment;
import ru.otus.library.exception.BookNotFoundException;
import ru.otus.library.exception.CommentNotFoundException;
import ru.otus.library.service.CommentService;

import java.util.List;

@ShellComponent
public class CommentCommands {

    private static final String[] HEADERS = {"ID", "Text", "Book"};

    private final CommentService commentService;
    private final TableRenderer tableRenderer;

    public CommentCommands(CommentService commentService, TableRenderer tableRenderer) {
        this.commentService = commentService;
        this.tableRenderer = tableRenderer;
    }

    @ShellMethod(key = "comment add", value = "Add a comment to a book")
    public String add(@ShellOption(value = "--book-id", help = "Book id") long bookId,
                      @ShellOption(value = "--text", help = "Comment text") String text) {
        try {
            return "Comment created with id " + commentService.add(bookId, text);
        } catch (BookNotFoundException e) {
            return e.getMessage();
        }
    }

    @ShellMethod(key = "comment list", value = "List all comments")
    public String list() {
        List<Comment> comments = commentService.findAll();
        if (comments.isEmpty()) {
            return "No comments found";
        }
        return tableRenderer.render(HEADERS, rows(comments));
    }

    @ShellMethod(key = "comment by-book", value = "List comments of a book")
    public String byBook(@ShellOption(value = "--book-id", help = "Book id") long bookId) {
        try {
            List<Comment> comments = commentService.findByBookId(bookId);
            if (comments.isEmpty()) {
                return "No comments found for book " + bookId;
            }
            return tableRenderer.render(HEADERS, rows(comments));
        } catch (BookNotFoundException e) {
            return e.getMessage();
        }
    }

    @ShellMethod(key = "comment update", value = "Update an existing comment")
    public String update(@ShellOption(value = "--id", help = "Comment id") long id,
                         @ShellOption(value = "--text", help = "New text") String text) {
        try {
            commentService.update(id, text);
            return "Comment " + id + " updated";
        } catch (CommentNotFoundException e) {
            return e.getMessage();
        }
    }

    @ShellMethod(key = "comment delete", value = "Delete a comment by id")
    public String delete(@ShellOption(value = "--id", help = "Comment id") long id) {
        return commentService.deleteById(id)
                ? "Comment " + id + " deleted"
                : "Comment with id " + id + " not found";
    }

    private List<String[]> rows(List<Comment> comments) {
        return comments.stream()
                .map(comment -> new String[]{
                        String.valueOf(comment.getId()),
                        comment.getText(),
                        comment.getBook().getTitle()})
                .toList();
    }
}
