package dev.marcelinoteixeira.dto;

import dev.marcelinoteixeira.entities.PedidoItemStatus;

import java.util.Objects;

/**
 * Item de um pedido, como aparece no detalhe do pedido.
 *
 * @param numero posição do item no pedido, começando em 1.
 * @param nome nome do item do cardápio.
 * @param precoEmCentavos preço cobrado, em centavos.
 * @param status status de preparo.
 */
public record PedidoItemDTO(int numero, String nome, int precoEmCentavos, PedidoItemStatus status) {
    /**
     * Garante que o nome e o status foram informados.
     */
    public PedidoItemDTO {
        Objects.requireNonNull(nome, "O nome não pode ser nulo");
        Objects.requireNonNull(status, "O status não pode ser nulo");
    }
}
