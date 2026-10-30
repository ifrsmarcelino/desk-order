package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

/**
 * Lista os itens do cardápio.
 */
public class ListarCardapioComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para mostrar o resultado.
     */
    public ListarCardapioComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lista os itens do cardápio e aguarda o Enter.
     */
    @Override
    public void executar() {
        listarCardapio();
        terminal.pausar(null);
    }
}
