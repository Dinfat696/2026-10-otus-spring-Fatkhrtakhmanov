package ru.otus.library.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import ru.otus.library.domain.Book;

import java.util.List;
import java.util.Optional;

@Repository
public class BookDaoJpa implements BookDao {

    private static final String FIND_BY_ID_QUERY = """
            select b from Book b
            join fetch b.author
            join fetch b.genre
            left join fetch b.comments
            where b.id = :id
            """;
    private static final String FIND_ALL_QUERY = """
            select b from Book b
            join fetch b.author
            join fetch b.genre
            order by b.id
            """;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public long insert(Book book) {
        entityManager.persist(book);
        return book.getId();
    }

    @Override
    public void update(Book book) {
        entityManager.merge(book);
    }

    @Override
    public boolean deleteById(long id) {
        Book book = entityManager.find(Book.class, id);
        if (book == null) {
            return false;
        }
        entityManager.remove(book);
        return true;
    }

    @Override
    public Optional<Book> findById(long id) {
        List<Book> books = entityManager.createQuery(FIND_BY_ID_QUERY, Book.class)
                .setParameter("id", id)
                .getResultList();
        return books.stream().findFirst();
    }

    @Override
    public List<Book> findAll() {
        return entityManager.createQuery(FIND_ALL_QUERY, Book.class)
                .getResultList();
    }
}
