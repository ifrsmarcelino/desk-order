package dev.marcelinoteixeira.dto;

import java.util.List;

/**
 * Dados digitados para abrir um pedido.
 *
 * @param numeroMesa número da mesa.
 * @param itemIds identificadores dos itens do cardápio, podendo repetir o mesmo item.
 */
public record NovoPedidoDTO(int numeroMesa, List<Integer> itemIds) {
    /**
     * Valida os dados e guarda uma cópia imutável da lista de itens.
     */
    public NovoPedidoDTO {
        if (numeroMesa <= 0) throw new IllegalArgumentException("O número da mesa deve ser positivo");
        if (itemIds == null || itemIds.isEmpty()) throw new IllegalArgumentException("Informe pelo menos um item para abrir o pedido");
        itemIds = List.copyOf(itemIds);
    }
}
