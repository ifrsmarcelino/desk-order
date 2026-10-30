package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.exception.RegraNegocioException;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

import java.util.List;

/**
 * Adiciona itens do cardápio a um pedido aberto.
 */
public class AdicionarItensPedidoComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public AdicionarItensPedidoComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê um pedido e os itens do cardápio que serão adicionados a ele.
     */
    @Override
    public void executar() {
        if (!listarPedidos()) {
            terminal.pausar("Nenhum pedido cadastrado.");
            return;
        }

        if (!listarCardapio()) {
            terminal.pausar("Nenhum item de cardápio cadastrado.");
            return;
        }

        try {
            int pedidoId = terminal.lerInteiro("ID do pedido: ");
            List<Integer> itemIds = terminal.lerIdsItens();
            boolean atualizado = facade.adicionarItens(pedidoId, itemIds.toArray(Integer[]::new));
            terminal.pausar(atualizado ? "Itens adicionados ao pedido." : "Pedido não encontrado.");
        } catch (IllegalArgumentException | RegraNegocioException e) {
            terminal.pausar("Erro: " + e.getMessage());
        }
    }
}
