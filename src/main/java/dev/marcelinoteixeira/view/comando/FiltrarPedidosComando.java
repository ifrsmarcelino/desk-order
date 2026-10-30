package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.dto.PedidoResumoDTO;
import dev.marcelinoteixeira.enums.PedidoStatus;
import dev.marcelinoteixeira.facade.DeskOrderFacade;
import dev.marcelinoteixeira.view.Terminal;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Lista só os pedidos de uma mesa, de um status ou ainda em aberto.
 * Cada filtro é uma lambda guardada em um mapa, com o número da opção como chave.
 */
public class FiltrarPedidosComando extends ComandoConsole {
    private final Map<Integer, String> descricoes = new LinkedHashMap<>();
    private final Map<Integer, Supplier<List<PedidoResumoDTO>>> filtros = new LinkedHashMap<>();

    /**
     * Cria o comando e registra os filtros disponíveis.
     *
     * @param facade porta de entrada das operações do cardápio e dos pedidos.
     * @param terminal terminal usado para ler os dados e mostrar o resultado.
     */
    public FiltrarPedidosComando(DeskOrderFacade facade, Terminal terminal) {
        super(facade, terminal);
        registrar(1, "Por mesa", () -> facade.listarPedidosDaMesa(terminal.lerInteiro("Número da mesa: ")));
        registrar(2, "Por status", () -> facade.listarPedidosComStatus(terminal.escolherEnum(PedidoStatus.class, "Status")));
        registrar(3, "Em aberto", this::listarEmAbertoPorMesa);
    }

    /**
     * Mostra os filtros, lê a opção e lista os pedidos encontrados.
     */
    @Override
    public void executar() {
        terminal.mostrarCabecalho("Filtrar Pedidos");
        descricoes.forEach((opcao, descricao) -> System.out.println(opcao + ". " + descricao));
        Supplier<List<PedidoResumoDTO>> filtro = filtros.get(terminal.lerInteiro("Escolha: "));

        if (filtro == null) {
            terminal.pausar("Opção inválida.");
            return;
        }

        List<PedidoResumoDTO> pedidos = filtro.get();
        terminal.mostrarCabecalho("Pedidos Encontrados");
        imprimirResumos(pedidos, "Nenhum pedido encontrado.");
        terminal.pausar(null);
    }

    /**
     * Associa uma opção a um filtro.
     *
     * @param opcao número da opção.
     * @param descricao texto da opção.
     * @param filtro busca os pedidos aceitos pelo filtro.
     */
    private void registrar(int opcao, String descricao, Supplier<List<PedidoResumoDTO>> filtro) {
        descricoes.put(opcao, descricao);
        filtros.put(opcao, filtro);
    }

    /**
     * Busca os pedidos em aberto e os ordena pela mesa, para que os pedidos
     * de uma mesma mesa apareçam juntos. Na mesma mesa, o mais antigo vem primeiro.
     *
     * @return pedidos em aberto, ordenados pela mesa e depois pelo identificador.
     */
    private List<PedidoResumoDTO> listarEmAbertoPorMesa() {
        List<PedidoResumoDTO> pedidos = new ArrayList<>(facade.listarPedidosEmAberto());
        pedidos.sort(new Comparator<PedidoResumoDTO>() {
            @Override
            public int compare(PedidoResumoDTO primeiro, PedidoResumoDTO segundo) {
                int porMesa = Integer.compare(primeiro.numeroMesa(), segundo.numeroMesa());
                return porMesa != 0 ? porMesa : Integer.compare(primeiro.id(), segundo.id());
            }
        });
        return pedidos;
    }
}
