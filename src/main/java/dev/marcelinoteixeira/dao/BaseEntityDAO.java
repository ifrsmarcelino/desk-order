package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.persistence.JsonStorage;
import tools.jackson.core.type.TypeReference;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Implementação base de DAO usando um mapa em memória e persistência em JSON.
 *
 * @param <T> tipo da entidade armazenada.
 */
public abstract class BaseEntityDAO<T> implements EntityDAO<T> {

    private HashMap<Integer, T> map;
    private Integer chave = 0;
    private final Path file;
    private final TypeReference<HashMap<Integer, T>> type;

    /**
     * Cria um DAO base associado a um arquivo JSON.
     *
     * @param path nome do arquivo dentro da pasta {@code data}.
     * @param type tipo usado pelo Jackson para carregar e salvar o mapa de entidades.
     */
    protected BaseEntityDAO(String path, TypeReference<HashMap<Integer, T>> type) {
        file = Path.of("data", path);
        this.type = type;
        load();
    }

    /**
     * Adiciona um item ao mapa e salva a alteração em arquivo.
     *
     * @param item objeto que será armazenado.
     * @return identificador gerado ou {@code null} se o salvamento falhar.
     */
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

    /**
     * Atualiza um item existente e salva a alteração em arquivo.
     *
     * @param id identificador do item.
     * @param item novo valor do item.
     * @return {@code true} se a atualização foi salva; {@code false} se o item não existe ou houve falha.
     */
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

    /**
     * Remove um item existente e salva a alteração em arquivo.
     *
     * @param id identificador do item.
     * @return {@code true} se a remoção foi salva; {@code false} se o item não existe ou houve falha.
     */
    public boolean remove(Integer id) {
        T removedItem = map.remove(id);
        boolean removido = removedItem != null;

        if (removido && !save()) {
            map.put(id, removedItem);
            return false;
        }

        return removido;
    }

    /**
     * Lista todos os valores armazenados, sem expor seus identificadores.
     *
     * @return coleção com os itens cadastrados.
     */
    public Collection<T> list() {
        return map.values();
    }

    /**
     * Lista todos os itens armazenados junto com seus identificadores.
     *
     * @return cópia do mapa interno com identificador e item.
     */
    public Map<Integer, T> listWithIds() {
        return new HashMap<>(map);
    }

    /**
     * Busca um item pelo identificador.
     *
     * @param id identificador do item.
     * @return item encontrado ou {@code null} se não existir.
     */
    public T find(Integer id) {
        return map.get(id);
    }

    /**
     * Salva o mapa atual no arquivo JSON configurado.
     *
     * @return {@code true} se o arquivo foi salvo; {@code false} em caso de erro.
     */
    private boolean save() {
        return JsonStorage.save(file, map, type);
    }

    /**
     * Carrega os dados do arquivo JSON e ajusta a próxima chave disponível.
     */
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
