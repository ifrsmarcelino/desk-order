package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.dto.ItemCardapioDTO;
import dev.marcelinoteixeira.dto.PedidoDetalheDTO;
import dev.marcelinoteixeira.dto.PedidoResumoDTO;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;

/**
 * Base dos comandos que executam uma opção do menu pela facade.
 * Guarda a facade e o terminal e reúne as listagens que mais de um comando usa.
 */
public abstract class ComandoConsole implements Comando {
    private static final DateTimeFormatter FORMATO_DATA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /** Porta de entrada das operações do cardápio e dos pedidos. */
    protected final DeskOrderFacade facade;

    /** Terminal usado para ler os dados e mostrar o resultado. */
    protected final Terminal terminal;

    /**
     * Cria o comando com a facade e o terminal que ele usa.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    protected ComandoConsole(DeskOrderFacade facade, Terminal terminal) {
        this.facade = Objects.requireNonNull(facade, "A facade não pode ser nula");
        this.terminal = Objects.requireNonNull(terminal, "O terminal não pode ser nulo");
    }

    /**
     * Lista os itens do cardápio no terminal.
     *
     * @return {@code true} se existem itens cadastrados; {@code false} se a lista está vazia.
     */
    protected boolean listarCardapio() {
        List<ItemCardapioDTO> itens = facade.listarItens();
        terminal.mostrarCabecalho("Itens do Cardápio");

        if (itens.isEmpty()) {
            System.out.println("Nenhum item cadastrado.");
            return false;
        }

        itens.stream()
            .map(this::formatarItemCardapio)
            .forEach(System.out::println);
        return true;
    }

    /**
     * Lista os pedidos cadastrados no terminal.
     *
     * @return {@code true} se existem pedidos cadastrados; {@code false} se a lista está vazia.
     */
    protected boolean listarPedidos() {
        terminal.mostrarCabecalho("Pedidos");
        return imprimirResumos(facade.listarPedidos(), "Nenhum pedido cadastrado.");
    }

    /**
     * Imprime uma linha com o resumo de cada pedido.
     *
     * @param pedidos pedidos que serão exibidos.
     * @param mensagemVazia mensagem exibida quando a lista está vazia.
     * @return {@code true} se havia algum pedido na lista.
     */
    protected boolean imprimirResumos(List<PedidoResumoDTO> pedidos, String mensagemVazia) {
        if (pedidos.isEmpty()) {
            System.out.println(mensagemVazia);
            return false;
        }

        pedidos.forEach(pedido -> System.out.printf(
            "#%d | Mesa %d | %s | %d item(ns) | Total %s%n",
            pedido.id(),
            pedido.numeroMesa(),
            pedido.status(),
            pedido.quantidadeItens(),
            formatarPreco(pedido.totalEmCentavos())
        ));
        return true;
    }

    /**
     * Imprime os dados completos de um pedido.
     *
     * @param pedido pedido que será exibido.
     */
    protected void imprimirPedido(PedidoDetalheDTO pedido) {
        terminal.mostrarCabecalho("Pedido #" + pedido.id());
        System.out.println("Mesa: " + pedido.numeroMesa());
        System.out.println("Status: " + pedido.status());
        System.out.println("Aberto em: " + pedido.abertoEm().format(FORMATO_DATA_HORA));
        System.out.println("Total: " + formatarPreco(pedido.totalEmCentavos()));
        System.out.println();

        pedido.itens().forEach(item -> System.out.printf(
            "%d. %s | %s | %s%n",
            item.numero(),
            item.nome(),
            formatarPreco(item.precoEmCentavos()),
            item.status()
        ));
    }

    /**
     * Formata um item do cardápio para exibição, começando pelo identificador.
     *
     * @param item item do cardápio.
     * @return texto formatado para exibição.
     */
    private String formatarItemCardapio(ItemCardapioDTO item) {
        return "#" + item.id() + " | " + switch (item.tipo()) {
            case COMIDA -> String.format(
                "Comida | %s | %s | serve %d pessoa(s) | %dg",
                item.nome(),
                formatarPreco(item.precoEmCentavos()),
                item.serveQuantasPessoas(),
                item.pesoEmGramas()
            );
            case BEBIDA -> String.format(
                "Bebida | %s | %s | %dml | %s",
                item.nome(),
                formatarPreco(item.precoEmCentavos()),
                item.volumeEmMl(),
                item.recipiente()
            );
        };
    }

    /**
     * Formata um valor em centavos para exibição em reais.
     *
     * @param centavos valor em centavos.
     * @return valor formatado em reais.
     */
    private String formatarPreco(int centavos) {
        return "R$ " + BigDecimal.valueOf(centavos, 2).toString().replace(".", ",");
    }
}
