package dev.marcelinoteixeira.dao;

import java.util.Collection;

public interface EntityDAO<T> {

    Integer add(T item);

    boolean update(Integer id, T item);

    boolean remove(Integer id);

    Collection<T> list();

    T find(Integer id);

}
