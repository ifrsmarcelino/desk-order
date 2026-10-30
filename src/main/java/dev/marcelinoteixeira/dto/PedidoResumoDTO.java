package dev.marcelinoteixeira.dto;

import dev.marcelinoteixeira.entities.PedidoStatus;

import java.util.Objects;

/**
 * Resumo de um pedido, usado nas listagens.
 *
 * @param id identificador do pedido.
 * @param numeroMesa número da mesa.
 * @param status status do pedido.
 * @param quantidadeItens quantidade de itens no pedido.
 * @param totalEmCentavos soma dos preços cobrados, em centavos.
 */
public record PedidoResumoDTO(int id, int numeroMesa, PedidoStatus status, int quantidadeItens, int totalEmCentavos) {
    /**
     * Garante que o status foi informado.
     */
    public PedidoResumoDTO {
        Objects.requireNonNull(status, "O status não pode ser nulo");
    }
}
