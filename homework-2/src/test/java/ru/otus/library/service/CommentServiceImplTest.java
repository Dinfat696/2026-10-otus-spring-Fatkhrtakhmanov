package ru.otus.library.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;
import ru.otus.library.domain.Comment;
import ru.otus.library.exception.BookNotFoundException;
import ru.otus.library.exception.CommentNotFoundException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
@Transactional
class CommentServiceImplTest {

    @Autowired
    private CommentService commentService;

    @Autowired
    private BookService bookService;

    @Test
    void addSavesCommentAndReturnsId() {
        long bookId = seedBookId("War and Peace");

        long id = commentService.add(bookId, "Great book");

        assertThat(id).isPositive();
        assertThat(commentService.findByBookId(bookId))
                .extracting(Comment::getText)
                .contains("Great book");
    }

    @Test
    void addThrowsWhenBookIsMissing() {
        assertThatThrownBy(() -> commentService.add(9999, "Text"))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book with id 9999 not found");
    }

    @Test
    void findByBookIdReturnsOnlyCommentsOfThatBook() {
        assertThat(commentService.findByBookId(seedBookId("War and Peace")))
                .extracting(Comment::getText)
                .containsExactly("Read it back in school and still could not stop");
        assertThat(commentService.findByBookId(seedBookId("Clean Code")))
                .extracting(Comment::getText)
                .containsExactly("Changed the way I write code");
    }

    @Test
    void findByBookIdThrowsWhenBookIsMissing() {
        assertThatThrownBy(() -> commentService.findByBookId(9999))
                .isInstanceOf(BookNotFoundException.class)
                .hasMessage("Book with id 9999 not found");
    }

    @Test
    void updateChangesText() {
        long bookId = seedBookId("War and Peace");
        long id = commentService.add(bookId, "Old text");

        commentService.update(id, "New text");

        assertThat(commentService.findByBookId(bookId))
                .extracting(Comment::getText)
                .contains("New text")
                .doesNotContain("Old text");
    }

    @Test
    void updateThrowsWhenCommentIsMissing() {
        assertThatThrownBy(() -> commentService.update(9999, "New text"))
                .isInstanceOf(CommentNotFoundException.class)
                .hasMessage("Comment with id 9999 not found");
    }

    @Test
    void deleteByIdRemovesComment() {
        long bookId = seedBookId("War and Peace");
        long id = commentService.add(bookId, "Temporary");

        assertThat(commentService.findByBookId(bookId))
                .extracting(Comment::getText)
                .contains("Temporary");

        assertThat(commentService.deleteById(id)).isTrue();
        assertThat(commentService.findByBookId(bookId))
                .extracting(Comment::getText)
                .doesNotContain("Temporary");
    }

    private long seedBookId(String title) {
        return bookService.findAll().stream()
                .filter(book -> book.getTitle().equals(title))
                .map(book -> book.getId())
                .findFirst()
                .orElseThrow();
    }
}
