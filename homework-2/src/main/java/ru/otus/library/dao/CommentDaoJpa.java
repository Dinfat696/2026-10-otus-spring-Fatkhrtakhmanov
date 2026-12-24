package ru.otus.library.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import ru.otus.library.domain.Comment;

import java.util.List;
import java.util.Optional;

@Repository
public class CommentDaoJpa implements CommentDao {

    private static final String DELETE_BY_ID_QUERY = "delete from Comment c where c.id = :id";
    private static final String FIND_BY_ID_QUERY = """
            select c from Comment c
            join fetch c.book
            where c.id = :id
            """;
    private static final String FIND_BY_BOOK_ID_QUERY = """
            select c from Comment c
            join fetch c.book
            where c.book.id = :bookId
            order by c.id
            """;
    private static final String FIND_ALL_QUERY = """
            select c from Comment c
            join fetch c.book
            order by c.id
            """;

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public long insert(Comment comment) {
        entityManager.persist(comment);
        return comment.getId();
    }

    @Override
    public void update(Comment comment) {
        entityManager.merge(comment);
    }

    @Override
    public boolean deleteById(long id) {
        return entityManager.createQuery(DELETE_BY_ID_QUERY)
                .setParameter("id", id)
                .executeUpdate() > 0;
    }

    @Override
    public Optional<Comment> findById(long id) {
        List<Comment> comments = entityManager.createQuery(FIND_BY_ID_QUERY, Comment.class)
                .setParameter("id", id)
                .getResultList();
        return comments.stream().findFirst();
    }

    @Override
    public List<Comment> findByBookId(long bookId) {
        return entityManager.createQuery(FIND_BY_BOOK_ID_QUERY, Comment.class)
                .setParameter("bookId", bookId)
                .getResultList();
    }

    @Override
    public List<Comment> findAll() {
        return entityManager.createQuery(FIND_ALL_QUERY, Comment.class)
                .getResultList();
    }
}
