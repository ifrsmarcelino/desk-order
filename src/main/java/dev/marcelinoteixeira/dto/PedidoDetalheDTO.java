package dev.marcelinoteixeira.dto;

import dev.marcelinoteixeira.entities.PedidoStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Pedido completo, com os itens, usado na tela de detalhe.
 *
 * @param id identificador do pedido.
 * @param numeroMesa número da mesa.
 * @param status status do pedido.
 * @param abertoEm data e hora de abertura.
 * @param totalEmCentavos soma dos preços cobrados, em centavos.
 * @param itens itens do pedido, na ordem em que foram incluídos.
 */
public record PedidoDetalheDTO(int id, int numeroMesa, PedidoStatus status, LocalDateTime abertoEm,
                               int totalEmCentavos, List<PedidoItemDTO> itens) {
    /**
     * Garante que os dados obrigatórios foram informados e guarda uma cópia imutável dos itens.
     */
    public PedidoDetalheDTO {
        Objects.requireNonNull(status, "O status não pode ser nulo");
        Objects.requireNonNull(abertoEm, "A data de abertura não pode ser nula");
        itens = List.copyOf(itens);
    }
}
