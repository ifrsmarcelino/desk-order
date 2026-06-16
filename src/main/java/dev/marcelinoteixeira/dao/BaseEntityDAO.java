package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.persistence.JsonStorage;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public abstract class BaseEntityDAO<T> implements EntityDAO<T> {

    private HashMap<Integer, T> map;
    private Integer chave = 0;
    private final Path file;
    private final TypeReference<HashMap<Integer, T>> type;

    public BaseEntityDAO(String path, TypeReference<HashMap<Integer, T>> type) {
        file = Path.of("data", path);
        this.type = type;
        load();
    }

    public Integer add(T item) {
        chave++;
        map.put(chave, item);

        if (!save()) {
            map.remove(chave);
            chave = map.keySet()
                .stream()
                .max(Integer::compareTo)
                .orElse(0);
            return null;
        }

        return chave;
    }

    public boolean update(Integer id, T item) {
        T currentItem = find(id);
        if (currentItem == null) return false;

        map.put(id, item);
        if (!save()) {
            map.put(id, currentItem);
            return false;
        }

        return true;
    }

    public boolean remove(Integer id) {
        T removedItem = map.remove(id);
        boolean removido = removedItem != null;

        if (removido && !save()) {
            map.put(id, removedItem);
            return false;
        }

        return removido;
    }

    public Collection<T> list() {
        return map.values();
    }

    public Map<Integer, T> listWithIds() {
        return new HashMap<>(map);
    }

    public T find(Integer id) {
        return map.get(id);
    }

    private boolean save() {
        return JsonStorage.save(file, map, type);
    }

    private void load() {
        map = JsonStorage.load(
            file,
            type,
            new HashMap<>()
        );

        chave = map.keySet()
            .stream()
            .max(Integer::compareTo)
            .orElse(0);
    }

}
