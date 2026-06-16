package dev.marcelinoteixeira.dao;

import java.util.Collection;

/**
 * Define as operações básicas de acesso a dados para uma entidade.
 *
 * @param <T> tipo da entidade manipulada pelo DAO.
 */
public interface EntityDAO<T> {

    /**
     * Adiciona um item à coleção gerenciada pelo DAO.
     *
     * @param item objeto que será armazenado.
     * @return identificador gerado para o item ou {@code null} em caso de falha.
     */
    Integer add(T item);

    /**
     * Atualiza um item já armazenado.
     *
     * @param id identificador do item.
     * @param item novo objeto que substituirá o valor atual.
     * @return {@code true} se o item foi atualizado; {@code false} caso contrário.
     */
    boolean update(Integer id, T item);

    /**
     * Remove um item armazenado.
     *
     * @param id identificador do item.
     * @return {@code true} se o item foi removido; {@code false} caso contrário.
     */
    boolean remove(Integer id);

    /**
     * Lista todos os itens armazenados.
     *
     * @return coleção com os itens cadastrados.
     */
    Collection<T> list();

    /**
     * Busca um item pelo identificador.
     *
     * @param id identificador do item.
     * @return item encontrado ou {@code null} se não existir.
     */
    T find(Integer id);

}
