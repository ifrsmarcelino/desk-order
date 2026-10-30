package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.dto.PedidoDetalheDTO;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

import java.util.Optional;

/**
 * Mostra os detalhes de um pedido.
 */
public class DetalharPedidoComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public DetalharPedidoComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê o identificador de um pedido e imprime seus detalhes.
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
        terminal.pausar(null);
    }
}
