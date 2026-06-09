package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.entities.Pedido;

public class PedidoDAO extends EntityDAO<Pedido> {

    private static PedidoDAO instance;

    private PedidoDAO() {
        super("pedido.json");
    }

    public static PedidoDAO getInstance() {
        if (instance == null) {
            instance = new PedidoDAO();
        }
        return instance;
    }

}
