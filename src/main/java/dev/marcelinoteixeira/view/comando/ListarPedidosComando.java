package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

/**
 * Lista todos os pedidos.
 */
public class ListarPedidosComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para mostrar o resultado.
     */
    public ListarPedidosComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lista o resumo de cada pedido e aguarda o Enter.
     */
    @Override
    public void executar() {
        listarPedidos();
        terminal.pausar(null);
    }
}
