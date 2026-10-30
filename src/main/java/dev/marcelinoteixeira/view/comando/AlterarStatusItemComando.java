package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.dto.PedidoDetalheDTO;
import dev.marcelinoteixeira.enums.PedidoItemStatus;
import dev.marcelinoteixeira.enums.PedidoStatus;
import dev.marcelinoteixeira.exception.RegraNegocioException;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

import java.util.Optional;

/**
 * Altera o status de um item de um pedido.
 */
public class AlterarStatusItemComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public AlterarStatusItemComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê um pedido, um item do pedido e um novo status para atualizar o item.
     * Avisa quando a alteração encerra ou cancela o pedido.
     */
    @Override
    public void executar() {
        int pedidoId = terminal.lerInteiro("ID do pedido: ");
        Optional<PedidoDetalheDTO> pedido = facade.buscarPedido(pedidoId);

        if (pedido.isEmpty()) {
            terminal.pausar("Pedido não encontrado.");
            return;
        }

        imprimirPedido(pedido.get());
        try {
            int itemNumero = terminal.lerInteiro("Número do item no pedido: ");
            PedidoItemStatus status = terminal.escolherEnum(PedidoItemStatus.class, "Novo status do item");
            Optional<PedidoStatus> statusPedido = facade.atualizarStatusItem(pedidoId, itemNumero, status);

            if (statusPedido.isEmpty()) {
                terminal.pausar("Item não encontrado no pedido.");
            } else if (statusPedido.get() == PedidoStatus.ENCERRADO) {
                terminal.pausar("Status do item atualizado. Todos os itens foram entregues ou cancelados, e o pedido foi encerrado.");
            } else if (statusPedido.get() == PedidoStatus.CANCELADO) {
                terminal.pausar("Status do item atualizado. Todos os itens foram cancelados, e o pedido foi cancelado.");
            } else {
                terminal.pausar("Status do item atualizado.");
            }
        } catch (RegraNegocioException e) {
            terminal.pausar("Erro: " + e.getMessage());
        }
    }
}
