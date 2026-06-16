package dev.marcelinoteixeira.dao;

import dev.marcelinoteixeira.entities.Pedido;
import tools.jackson.core.type.TypeReference;

import java.util.HashMap;

/**
 * DAO responsável por armazenar e consultar pedidos.
 */
public class PedidoDAO extends BaseEntityDAO<Pedido> {

    private static PedidoDAO instance;

    /**
     * Cria o DAO de pedidos configurando o arquivo JSON usado para persistência.
     */
    private PedidoDAO() {
        super("pedido.json", new TypeReference<HashMap<Integer, Pedido>>() {});
    }

    /**
     * Retorna a instância única do DAO de pedidos.
     *
     * @return instância compartilhada de {@code PedidoDAO}.
     */
    public static PedidoDAO getInstance() {
        if (instance == null) {
            instance = new PedidoDAO();
        }
        return instance;
    }

}
