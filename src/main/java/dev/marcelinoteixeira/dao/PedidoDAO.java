package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.entities.Pedido;
import tools.jackson.core.type.TypeReference;

import java.util.HashMap;

public class PedidoDAO extends BaseEntityDAO<Pedido> {

    private static PedidoDAO instance;

    private PedidoDAO() {
        super("pedido.json", new TypeReference<HashMap<Integer, Pedido>>() {});
    }

    public static PedidoDAO getInstance() {
        if (instance == null) {
            instance = new PedidoDAO();
        }
        return instance;
    }

}
