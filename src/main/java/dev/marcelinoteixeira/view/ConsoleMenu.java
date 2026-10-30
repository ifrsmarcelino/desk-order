package dev.marcelinoteixeira.view;

import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.comando.AbrirPedidoComando;
import dev.marcelinoteixeira.view.comando.AdicionarBebidaComando;
import dev.marcelinoteixeira.view.comando.AdicionarComidaComando;
import dev.marcelinoteixeira.view.comando.AdicionarItensPedidoComando;
import dev.marcelinoteixeira.view.comando.AlterarItemCardapioComando;
import dev.marcelinoteixeira.view.comando.AlterarStatusItemComando;
import dev.marcelinoteixeira.view.comando.AlterarStatusPedidoComando;
import dev.marcelinoteixeira.view.comando.DetalharPedidoComando;
import dev.marcelinoteixeira.view.comando.FiltrarPedidosComando;
import dev.marcelinoteixeira.view.comando.ListarCardapioComando;
import dev.marcelinoteixeira.view.comando.ListarPedidosComando;
import dev.marcelinoteixeira.view.comando.Menu;
import dev.marcelinoteixeira.view.comando.RemoverItemCardapioComando;
import dev.marcelinoteixeira.view.comando.RemoverPedidoComando;

import java.util.Objects;
import java.util.Scanner;

/**
 * View de console responsável pela interação com o usuário.
 * Monta o menu principal e os submenus, ligando cada opção ao comando que a executa.
 */
public class ConsoleMenu {
    private final Menu principal;

    /**
     * Cria os menus de console, com comandos que executam as ações pela facade do sistema.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     */
    public ConsoleMenu(DeskOrderFacade facade) {
        Objects.requireNonNull(facade, "A facade não pode ser nula");
        Terminal terminal = new Terminal(new Scanner(System.in));

        Menu cardapio = new Menu(terminal, "Cardápio", "Voltar")
            .adicionar("Listar itens", new ListarCardapioComando(facade, terminal))
            .adicionar("Adicionar comida", new AdicionarComidaComando(facade, terminal))
            .adicionar("Adicionar bebida", new AdicionarBebidaComando(facade, terminal))
            .adicionar("Alterar item", new AlterarItemCardapioComando(facade, terminal))
            .adicionar("Remover item", new RemoverItemCardapioComando(facade, terminal));

        Menu pedidos = new Menu(terminal, "Pedidos", "Voltar")
            .adicionar("Listar pedidos", new ListarPedidosComando(facade, terminal))
            .adicionar("Ver detalhes de um pedido", new DetalharPedidoComando(facade, terminal))
            .adicionar("Abrir pedido", new AbrirPedidoComando(facade, terminal))
            .adicionar("Adicionar itens a um pedido", new AdicionarItensPedidoComando(facade, terminal))
            .adicionar("Alterar status do pedido", new AlterarStatusPedidoComando(facade, terminal))
            .adicionar("Alterar status de um item", new AlterarStatusItemComando(facade, terminal))
            .adicionar("Remover pedido", new RemoverPedidoComando(facade, terminal))
            .adicionar("Filtrar pedidos", new FiltrarPedidosComando(facade, terminal));

        this.principal = new Menu(terminal, "Desk Order", "Sair")
            .adicionar("Gerenciar cardápio", cardapio)
            .adicionar("Gerenciar pedidos", pedidos);
    }

    /**
     * Executa o menu principal da aplicação até que o usuário escolha sair.
     */
    public void executar() {
        principal.executar();
        System.out.println("Encerrando o sistema.");
    }
}
