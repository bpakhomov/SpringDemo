package com.example.scoring_service.dao;

import org.hibernate.Session;
import org.hibernate.SessionFactory;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public abstract class BaseHibernateDao<T, I> {

    private static final String SELECT_ALL_PREFIX = "from ";
    private static final String SESSION_FACTORY_REQUIRED_MESSAGE = "sessionFactory must not be null";
    private static final String ENTITY_CLASS_REQUIRED_MESSAGE = "entityClass must not be null";
    private static final String ENTITY_REQUIRED_MESSAGE = "entity must not be null";
    private static final String IDENTIFIER_REQUIRED_MESSAGE = "identifier must not be null";

    private final SessionFactory sessionFactory;
    private final Class<T> entityClass;

    protected BaseHibernateDao(SessionFactory sessionFactory, Class<T> entityClass) {
        this.sessionFactory = Objects.requireNonNull(sessionFactory, SESSION_FACTORY_REQUIRED_MESSAGE);
        this.entityClass = Objects.requireNonNull(entityClass, ENTITY_CLASS_REQUIRED_MESSAGE);
    }

    public void save(T entity) {
        Objects.requireNonNull(entity, ENTITY_REQUIRED_MESSAGE);
        currentSession().persist(entity);
    }

    public Optional<T> findById(I identifier) {
        Objects.requireNonNull(identifier, IDENTIFIER_REQUIRED_MESSAGE);
        return Optional.ofNullable(currentSession().find(entityClass, identifier));
    }

    public List<T> findAll() {
        List<T> results = currentSession()
                .createQuery(SELECT_ALL_PREFIX + entityClass.getSimpleName(), entityClass)
                .getResultList();
        return results == null || results.isEmpty() ? List.of() : List.copyOf(results);
    }

    public void update(T entity) {
        Objects.requireNonNull(entity, ENTITY_REQUIRED_MESSAGE);
        currentSession().merge(entity);
    }

    public void deleteById(I identifier) {
        Objects.requireNonNull(identifier, IDENTIFIER_REQUIRED_MESSAGE);
        findById(identifier).ifPresent(currentSession()::remove);
    }

    public T getReferenceById(I identifier) {
        Objects.requireNonNull(identifier, IDENTIFIER_REQUIRED_MESSAGE);
        return currentSession().getReference(entityClass, identifier);
    }

    protected Session currentSession() {
        return sessionFactory.getCurrentSession();
    }
}
