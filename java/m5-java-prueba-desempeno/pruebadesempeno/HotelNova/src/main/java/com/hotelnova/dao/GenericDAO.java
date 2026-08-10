package com.hotelnova.dao;

import java.util.List;
import java.util.Optional;

/**
 * Generic DAO contract.
 *
 * @param <T>  entity type
 * @param <ID> primary-key type
 */
public interface GenericDAO<T, ID> {
    T           save(T entity);
    Optional<T> findById(ID id);
    List<T>     findAll();
    boolean     update(T entity);
    boolean     deleteById(ID id);
}
