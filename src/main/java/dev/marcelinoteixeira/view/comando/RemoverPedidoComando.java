package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

/**
 * Remove um pedido.
 */
public class RemoverPedidoComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public RemoverPedidoComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê o identificador de um pedido e solicita sua remoção.
     */
    @Override
    public void executar() {
        if (!listarPedidos()) {
            terminal.pausar("Nenhum pedido cadastrado.");
            return;
        }

        int id = terminal.lerInteiro("ID do pedido para remover: ");
        boolean removido = facade.removerPedido(id);
        terminal.pausar(removido ? "Pedido removido." : "Pedido não encontrado.");
    }
}
