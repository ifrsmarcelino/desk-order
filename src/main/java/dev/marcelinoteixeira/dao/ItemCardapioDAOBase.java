package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.entities.Bebida;
import dev.marcelinoteixeira.entities.Comida;
import dev.marcelinoteixeira.entities.ItemCardapio;

import java.util.List;

public class ItemCardapioDAOBase extends BaseEntityDAO<ItemCardapio> {

    private static ItemCardapioDAOBase instance;

    private ItemCardapioDAOBase() {
        super("item-cardapio.json");
    }

    public static ItemCardapioDAOBase getInstance() {
        if (instance == null) {
            instance = new ItemCardapioDAOBase();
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
