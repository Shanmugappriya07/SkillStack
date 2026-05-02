package skillstack.dao;

import java.util.List;

/** Generic DAO interface defining standard CRUD operations for all entities. */
public interface GenericDAO<T> {

    /** Persists a new entity and returns the generated ID, or -1 on failure. */
    int save(T entity);

    /** Retrieves an entity by its primary key, or null if not found. */
    T findById(int id);

    /** Returns all rows for this entity type. */
    List<T> findAll();

    /** Updates an existing entity; returns true on success. */
    boolean update(T entity);

    /** Deletes the entity with the given primary key; returns true on success. */
    boolean delete(int id);
}
