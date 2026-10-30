package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.dto.NovoPedidoDTO;
import dev.marcelinoteixeira.exception.RegraNegocioException;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

import java.util.List;

/**
 * Abre um pedido para uma mesa.
 */
public class AbrirPedidoComando extends ComandoConsole {
    /**
     * Cria o comando.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public AbrirPedidoComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
    }

    /**
     * Lê os dados necessários para criar um pedido e solicita sua abertura à facade.
     */
    @Override
    public void executar() {
        if (!listarCardapio()) {
            terminal.pausar("Cadastre itens no cardápio antes de abrir pedidos.");
            return;
        }

        try {
            int mesa = terminal.lerInteiro("Número da mesa: ");
            List<Integer> itemIds = terminal.lerIdsItens();
            int id = facade.abrirPedido(new NovoPedidoDTO(mesa, itemIds));
            terminal.pausar("Pedido aberto com ID " + id + ".");
        } catch (IllegalArgumentException | RegraNegocioException e) {
            terminal.pausar("Erro: " + e.getMessage());
        }
    }
}
