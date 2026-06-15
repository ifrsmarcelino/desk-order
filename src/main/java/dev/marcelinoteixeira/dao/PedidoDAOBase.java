package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.entities.Pedido;

public class PedidoDAOBase extends BaseEntityDAO<Pedido> {

    private static PedidoDAOBase instance;

    private PedidoDAOBase() {
        super("pedido.json");
    }

    public static PedidoDAOBase getInstance() {
        if (instance == null) {
            instance = new PedidoDAOBase();
        }
        return instance;
    }

}
