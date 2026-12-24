package ru.otus.library.dao;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import ru.otus.library.domain.Author;

import java.util.List;
import java.util.Optional;

@Repository
public class AuthorDaoJpa implements AuthorDao {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    public long insert(Author author) {
        entityManager.persist(author);
        return author.getId();
    }

    @Override
    public void update(Author author) {
        entityManager.merge(author);
    }

    @Override
    public boolean deleteById(long id) {
        Author author = entityManager.find(Author.class, id);
        if (author == null) {
            return false;
        }
        entityManager.remove(author);
        return true;
    }

    @Override
    public Optional<Author> findById(long id) {
        return Optional.ofNullable(entityManager.find(Author.class, id));
    }

    @Override
    public List<Author> findAll() {
        return entityManager.createQuery("select a from Author a order by a.id", Author.class)
                .getResultList();
    }
}
