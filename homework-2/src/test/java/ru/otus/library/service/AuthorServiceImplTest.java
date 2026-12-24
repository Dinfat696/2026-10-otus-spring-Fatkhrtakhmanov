package ru.otus.library.service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.context.ActiveProfiles;
import ru.otus.library.domain.Author;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
@ActiveProfiles("test")
class AuthorServiceImplTest {

    @Autowired
    private AuthorService authorService;

    @Test
    void deleteByIdRemovesUnreferencedAuthor() {
        long id = authorService.add("Temporary Author");

        assertThat(authorService.deleteById(id)).isTrue();
    }

    @Test
    void deleteByIdThrowsWhenAuthorIsReferencedByBooks() {
        long id = authorService.findAll().stream()
                .filter(author -> author.getName().equals("Leo Tolstoy"))
                .map(Author::getId)
                .findFirst()
                .orElseThrow();

        assertThatThrownBy(() -> authorService.deleteById(id))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
}
