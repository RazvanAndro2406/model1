package org.example.repository;

import org.example.model.Entity;

import java.util.Optional;

public interface RepositoryWithOptional<ID, E extends Entity<ID>> {
    Optional<E> findOne(ID id);

    Iterable<E> findAll();

    Optional<E> save(E entity);

    boolean delete(ID id);

    Optional<E> update(E entity);
}

