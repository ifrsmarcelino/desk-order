package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.enums.PedidoStatus;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

/**
 * Altera o status geral de um pedido.
 */
public class AlterarStatusPedidoComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public AlterarStatusPedidoComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê um pedido e um novo status para atualizar o status geral do pedido.
     */
    @Override
    public void executar() {
        if (!listarPedidos()) {
            terminal.pausar("Nenhum pedido cadastrado.");
            return;
        }

        int pedidoId = terminal.lerInteiro("ID do pedido: ");
        PedidoStatus status = terminal.escolherEnum(PedidoStatus.class, "Novo status do pedido");
        boolean atualizado = facade.atualizarStatusPedido(pedidoId, status);
        terminal.pausar(atualizado ? "Status do pedido atualizado." : "Pedido não encontrado.");
    }
}
