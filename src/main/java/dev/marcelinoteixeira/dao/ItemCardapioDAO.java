package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;
import tools.jackson.core.type.TypeReference;

import java.util.HashMap;
import java.util.List;

public class ItemCardapioDAO extends BaseEntityDAO<ItemCardapio> {

    private static ItemCardapioDAO instance;

    private ItemCardapioDAO() {
        super("item-cardapio.json", new TypeReference<HashMap<Integer, ItemCardapio>>() {});
    }

    public static ItemCardapioDAO getInstance() {
        if (instance == null) {
            instance = new ItemCardapioDAO();
        }
        return instance;
    }

    public ItemCardapio findByName(String nome) {
        return list()
            .stream()
            .filter(item -> item.getNome().equalsIgnoreCase(nome))
            .findFirst()
            .orElse(null);
    }

    public List<Comida> findComidas() {
        return findByType(Comida.class);
    }

    public List<Bebida> findBebidas() {
        return findByType(Bebida.class);
    }

    private <S extends ItemCardapio> List<S> findByType(Class<S> type) {
        return list()
            .stream()
            .filter(type::isInstance)
            .map(type::cast)
            .toList();
    }

}
