package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.persistence.JsonStorage;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;

public abstract class BaseEntityDAO<T> implements EntityDAO<T> {

    private HashMap<Integer, T> map;
    private Integer chave = 0;
    private final Path file;

    public BaseEntityDAO(String path) {
        file = Path.of("data", path);
        load();
    }

    public Integer add(T item) {
        chave++;
        map.put(chave, item);

        save();

        return chave;
    }

    public boolean update(Integer id, T item) {
        T currentItem = find(id);
        if (currentItem == null) return false;

        map.put(id, item);
        save();

        return true;
    }

    public boolean remove(Integer id) {
        boolean removido = map.remove(id) != null;

        if (removido) {
            save();
        }

        return removido;
    }

    public Collection<T> list() {
        return map.values();
    }

    public T find(Integer id) {
        return map.get(id);
    }

    private void save() {
        JsonStorage.save(file, map);
    }

    private void load() {
        map = JsonStorage.load(
            file,
            new TypeReference<>() {},
            new HashMap<>()
        );

        chave = map.keySet()
            .stream()
            .max(Integer::compareTo)
            .orElse(0);
    }

}
