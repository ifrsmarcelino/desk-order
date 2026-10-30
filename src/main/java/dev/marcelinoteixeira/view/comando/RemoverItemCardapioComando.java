package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

/**
 * Remove um item do cardápio.
 */
public class RemoverItemCardapioComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public RemoverItemCardapioComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê o identificador de um item do cardápio e solicita sua remoção.
     */
    @Override
    public void executar() {
        if (!listarCardapio()) {
            terminal.pausar("Nenhum item cadastrado.");
            return;
        }

        int id = terminal.lerInteiro("ID do item para remover: ");
        boolean removido = facade.removerItem(id);
        terminal.pausar(removido ? "Item removido." : "Item não encontrado.");
    }
}
