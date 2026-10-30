package dev.marcelinoteixeira.service;

import dev.marcelinoteixeira.dto.PedidoResumoDTO;
import dev.marcelinoteixeira.entities.PedidoStatus;

import java.util.List;

/**
 * Critério para escolher quais pedidos aparecem numa listagem.
 * Por ser uma interface funcional, um filtro pode ser escrito como lambda,
 * como em {@code pedido -> pedido.numeroMesa() == 5}.
 */
@FunctionalInterface
public interface FiltroPedido {
    /**
     * Diz se o pedido entra na listagem.
     *
     * @param pedido resumo do pedido.
     * @return {@code true} se o pedido atende ao critério.
     */
    boolean aceita(PedidoResumoDTO pedido);

    /**
     * Filtro que aceita todos os pedidos.
     *
     * @return filtro sem restrição.
     */
    static FiltroPedido todos() {
        return pedido -> true;
    }

    /**
     * Filtro dos pedidos de uma mesa.
     *
     * @param numeroMesa número da mesa.
     * @return filtro que aceita só os pedidos dessa mesa.
     */
    static FiltroPedido daMesa(int numeroMesa) {
        return pedido -> pedido.numeroMesa() == numeroMesa;
    }

    /**
     * Filtro dos pedidos que estão em algum dos status informados.
     *
     * @param status um ou mais status aceitos.
     * @return filtro que aceita só os pedidos nesses status.
     */
    static FiltroPedido comStatus(PedidoStatus... status) {
        List<PedidoStatus> aceitos = List.of(status);
        return pedido -> aceitos.contains(pedido.status());
    }

    /**
     * Filtro dos pedidos que ainda não foram encerrados nem cancelados.
     *
     * @return filtro que aceita só os pedidos abertos.
     */
    static FiltroPedido emAberto() {
        return pedido -> !PedidoService.estaFechado(pedido.status());
    }
}
