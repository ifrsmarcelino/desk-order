package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;
import tools.jackson.core.type.TypeReference;

import java.util.HashMap;
import java.util.List;

/**
 * DAO responsável por armazenar e consultar itens do cardápio.
 */
public class ItemCardapioDAO extends BaseEntityDAO<ItemCardapio> {

    private static ItemCardapioDAO instance;

    /**
     * Cria o DAO de itens do cardápio configurando o arquivo JSON usado para persistência.
     */
    private ItemCardapioDAO() {
        super("item-cardapio.json", new TypeReference<HashMap<Integer, ItemCardapio>>() {});
    }

    /**
     * Retorna a instância única do DAO de itens do cardápio.
     *
     * @return instância compartilhada de {@code ItemCardapioDAO}.
     */
    public static ItemCardapioDAO getInstance() {
        if (instance == null) {
            instance = new ItemCardapioDAO();
        }
        return instance;
    }

    /**
     * Busca um item do cardápio pelo nome, ignorando diferença entre maiúsculas e minúsculas.
     *
     * @param nome nome do item pesquisado.
     * @return item encontrado ou {@code null} se não existir.
     */
    public ItemCardapio findByName(String nome) {
        return list()
            .stream()
            .filter(item -> item.getNome().equalsIgnoreCase(nome))
            .findFirst()
            .orElse(null);
    }

    /**
     * Lista apenas os itens do tipo comida.
     *
     * @return lista de comidas cadastradas.
     */
    public List<Comida> findComidas() {
        return findByType(Comida.class);
    }

    /**
     * Lista apenas os itens do tipo bebida.
     *
     * @return lista de bebidas cadastradas.
     */
    public List<Bebida> findBebidas() {
        return findByType(Bebida.class);
    }

    /**
     * Filtra os itens do cardápio por classe concreta.
     *
     * @param type classe usada como filtro.
     * @param <S> subtipo de item do cardápio.
     * @return lista contendo apenas itens do tipo informado.
     */
    private <S extends ItemCardapio> List<S> findByType(Class<S> type) {
        return list()
            .stream()
            .filter(type::isInstance)
            .map(type::cast)
            .toList();
    }

}
