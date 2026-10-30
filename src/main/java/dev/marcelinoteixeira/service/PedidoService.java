package dev.marcelinoteixeira.service;

import dev.marcelinoteixeira.dto.NovoPedidoDTO;
import dev.marcelinoteixeira.dto.PedidoDetalheDTO;
import dev.marcelinoteixeira.dto.PedidoItemDTO;
import dev.marcelinoteixeira.dto.PedidoResumoDTO;
import dev.marcelinoteixeira.entities.ItemCardapio;
import dev.marcelinoteixeira.entities.Pedido;
import dev.marcelinoteixeira.enums.PedidoItemStatus;
import dev.marcelinoteixeira.enums.PedidoStatus;
import dev.marcelinoteixeira.exception.RegraNegocioException;
import dev.marcelinoteixeira.repository.ItemCardapioRepository;
import dev.marcelinoteixeira.repository.PedidoRepository;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Service com as operações dos pedidos.
 * Recebe e devolve DTOs, convertendo entre eles e as entidades.
 * Também aplica as regras do pedido: só entram itens que estão no cardápio, até o limite de
 * {@value #MAX_ITENS} por pedido; um pedido encerrado ou cancelado não aceita novos itens nem
 * mudanças no status dos itens; e o pedido é fechado sozinho quando todos os itens saem da cozinha.
 */
public class PedidoService {
    /** Quantidade máxima de itens em um pedido. */
    public static final int MAX_ITENS = 20;

    private final PedidoRepository pedidoRepository;
    private final ItemCardapioRepository itemCardapioRepository;

    /**
     * Cria o service de pedidos que usa os repositórios informados.
     *
     * @param pedidoRepository repositório dos pedidos.
     * @param itemCardapioRepository repositório dos itens do cardápio.
     */
    public PedidoService(PedidoRepository pedidoRepository, ItemCardapioRepository itemCardapioRepository) {
        this.pedidoRepository = Objects.requireNonNull(pedidoRepository, "O repositório de pedidos não pode ser nulo");
        this.itemCardapioRepository = Objects.requireNonNull(itemCardapioRepository, "O repositório do cardápio não pode ser nulo");
    }

    /**
     * Abre um novo pedido para uma mesa com os itens informados.
     *
     * @param dados mesa e itens do pedido.
     * @return identificador gerado para o pedido.
     * @throws RegraNegocioException se algum item não está no cardápio ou se passa do limite de itens.
     */
    public int abrirPedido(NovoPedidoDTO dados) {
        List<ItemCardapio> itens = buscarItensCardapio(dados.itemIds());
        verificarLimite(itens.size());

        Pedido.Builder builder = new Pedido.Builder().paraMesa(dados.numeroMesa());
        itens.forEach(builder::adicionarItem);
        return pedidoRepository.salvar(builder.build());
    }

    /**
     * Adiciona itens do cardápio a um pedido aberto. Ou entram todos os itens, ou nenhum.
     *
     * @param pedidoId identificador do pedido.
     * @param itemIds identificadores dos itens do cardápio, podendo repetir o mesmo item.
     * @return {@code true} se os itens foram adicionados; {@code false} se o pedido não existe.
     * @throws RegraNegocioException se o pedido está fechado, se algum item não está no cardápio ou se passa do limite de itens.
     */
    public boolean adicionarItens(int pedidoId, Integer... itemIds) {
        if (itemIds.length == 0) throw new IllegalArgumentException("Informe pelo menos um item para adicionar ao pedido");

        Optional<Pedido> encontrado = pedidoRepository.buscarPorId(pedidoId);
        if (encontrado.isEmpty()) return false;

        Pedido pedido = encontrado.get();
        verificarAberto(pedido, "não aceita novos itens");
        List<ItemCardapio> itens = buscarItensCardapio(List.of(itemIds));
        verificarLimite(pedido.getItens().size() + itens.size());

        itens.forEach(pedido::adicionarItem);
        return pedidoRepository.atualizar(pedido);
    }

    /**
     * Atualiza o status geral de um pedido.
     *
     * @param pedidoId identificador do pedido.
     * @param status novo status do pedido.
     * @return {@code true} se o status foi atualizado; {@code false} se o pedido não existe.
     */
    public boolean atualizarStatusPedido(int pedidoId, PedidoStatus status) {
        Optional<Pedido> pedido = pedidoRepository.buscarPorId(pedidoId);
        if (pedido.isEmpty()) return false;

        pedido.get().setStatus(status);
        return pedidoRepository.atualizar(pedido.get());
    }

    /**
     * Atualiza o status de um item de um pedido aberto.
     * Se com isso todos os itens ficarem cancelados, o pedido é cancelado. Se todos ficarem
     * entregues ou cancelados, com pelo menos um entregue, o pedido é encerrado.
     *
     * @param pedidoId identificador do pedido.
     * @param numeroItem posição do item no pedido, começando em 1.
     * @param status novo status do item.
     * @return status do pedido depois da alteração, ou {@link Optional#empty()} se o pedido ou o item não existe.
     * @throws RegraNegocioException se o pedido está encerrado ou cancelado.
     */
    public Optional<PedidoStatus> atualizarStatusItem(int pedidoId, int numeroItem, PedidoItemStatus status) {
        Optional<Pedido> encontrado = pedidoRepository.buscarPorId(pedidoId);
        if (encontrado.isEmpty() || numeroItem < 1 || numeroItem > encontrado.get().getItens().size()) {
            return Optional.empty();
        }

        Pedido pedido = encontrado.get();
        verificarAberto(pedido, "não permite alterar os itens");
        pedido.getItens().get(numeroItem - 1).setStatus(status);
        fecharSeConcluido(pedido);
        return pedidoRepository.atualizar(pedido) ? Optional.of(pedido.getStatus()) : Optional.empty();
    }

    /**
     * Remove um pedido pelo identificador.
     *
     * @param pedidoId identificador do pedido.
     * @return {@code true} se o pedido foi removido; {@code false} se não existe.
     */
    public boolean removerPedido(int pedidoId) {
        return pedidoRepository.remover(pedidoId);
    }

    /**
     * Busca um pedido com todos os itens.
     *
     * @param pedidoId identificador do pedido.
     * @return detalhe do pedido ou {@link Optional#empty()} se não existir.
     */
    public Optional<PedidoDetalheDTO> buscarPedido(int pedidoId) {
        return pedidoRepository.buscarPorId(pedidoId).map(PedidoService::detalhar);
    }

    /**
     * Lista todos os pedidos, ordenados pelo identificador.
     *
     * @return resumo de cada pedido.
     */
    public List<PedidoResumoDTO> listarPedidos() {
        return listarPedidos(FiltroPedido.todos());
    }

    /**
     * Lista os pedidos que atendem ao filtro, ordenados pelo identificador.
     *
     * @param filtro critério dos pedidos que entram na lista.
     * @return resumo de cada pedido aceito pelo filtro.
     */
    public List<PedidoResumoDTO> listarPedidos(FiltroPedido filtro) {
        return pedidoRepository.buscarTodos()
            .stream()
            .map(PedidoService::resumir)
            .filter(filtro::aceita)
            .toList();
    }

    /**
     * Indica se o pedido está fechado, ou seja, encerrado ou cancelado.
     *
     * @param status status do pedido.
     * @return {@code true} se o status é {@link PedidoStatus#ENCERRADO} ou {@link PedidoStatus#CANCELADO}.
     */
    static boolean estaFechado(PedidoStatus status) {
        return status == PedidoStatus.ENCERRADO || status == PedidoStatus.CANCELADO;
    }

    /**
     * Garante que o pedido não está encerrado nem cancelado.
     *
     * @param pedido pedido que será alterado.
     * @param acao o que o pedido fechado não permite, para compor a mensagem de erro.
     * @throws RegraNegocioException se o pedido está fechado.
     */
    private static void verificarAberto(Pedido pedido, String acao) {
        if (estaFechado(pedido.getStatus())) {
            throw new RegraNegocioException("O pedido está " + pedido.getStatus().name().toLowerCase() + " e " + acao);
        }
    }

    /**
     * Fecha o pedido quando todos os itens foram entregues ou cancelados:
     * cancela se todos foram cancelados e encerra se algum foi entregue.
     *
     * @param pedido pedido que acabou de ter um item alterado.
     */
    private static void fecharSeConcluido(Pedido pedido) {
        List<PedidoItemStatus> status = pedido.getItens()
            .stream()
            .map(Pedido.Item::getStatus)
            .toList();

        if (status.stream().allMatch(s -> s == PedidoItemStatus.CANCELADO)) {
            pedido.setStatus(PedidoStatus.CANCELADO);
        } else if (status.stream().allMatch(s -> s == PedidoItemStatus.ENTREGUE || s == PedidoItemStatus.CANCELADO)) {
            pedido.setStatus(PedidoStatus.ENCERRADO);
        }
    }

    /**
     * Garante que o pedido não passa do limite de itens.
     *
     * @param quantidade quantidade de itens que o pedido terá.
     * @throws RegraNegocioException se a quantidade passa de {@value #MAX_ITENS}.
     */
    private static void verificarLimite(int quantidade) {
        if (quantidade > MAX_ITENS) throw new RegraNegocioException("O pedido atingiu o limite de itens (" + MAX_ITENS + ")");
    }

    /**
     * Busca os itens do cardápio a partir dos identificadores informados.
     *
     * @param itemIds identificadores dos itens do cardápio.
     * @return itens do cardápio, na mesma ordem dos identificadores.
     * @throws RegraNegocioException se algum item não existe ou já saiu do cardápio.
     */
    private List<ItemCardapio> buscarItensCardapio(List<Integer> itemIds) {
        return itemIds.stream()
            .map(this::buscarItemNoCardapio)
            .toList();
    }

    /**
     * Busca um item que pode entrar em um pedido.
     *
     * @param id identificador do item do cardápio.
     * @return item encontrado.
     * @throws RegraNegocioException se o item não existe ou já saiu do cardápio.
     */
    private ItemCardapio buscarItemNoCardapio(int id) {
        ItemCardapio item = itemCardapioRepository.buscarPorId(id)
            .orElseThrow(() -> new RegraNegocioException("Item de cardápio não encontrado: " + id));
        if (!item.isAtivo()) throw new RegraNegocioException("O item não está mais no cardápio: " + item.getNome());
        return item;
    }

    /**
     * Soma o preço cobrado em cada item do pedido.
     *
     * @param pedido pedido que terá o total calculado.
     * @return total do pedido em centavos.
     */
    private static int calcularTotal(Pedido pedido) {
        return pedido.getItens()
            .stream()
            .mapToInt(Pedido.Item::getPrecoEmCentavos)
            .sum();
    }

    /**
     * Converte um pedido no DTO das listagens.
     *
     * @param pedido pedido salvo.
     * @return resumo do pedido.
     */
    private static PedidoResumoDTO resumir(Pedido pedido) {
        return new PedidoResumoDTO(pedido.getId(), pedido.getNumeroMesa(), pedido.getStatus(),
                pedido.getItens().size(), calcularTotal(pedido));
    }

    /**
     * Converte um pedido no DTO de detalhe, numerando os itens a partir de 1.
     *
     * @param pedido pedido salvo.
     * @return detalhe do pedido.
     */
    private static PedidoDetalheDTO detalhar(Pedido pedido) {
        List<Pedido.Item> itens = pedido.getItens();
        List<PedidoItemDTO> itensDTO = IntStream.range(0, itens.size())
            .mapToObj(i -> new PedidoItemDTO(i + 1, itens.get(i).getItemCardapio().getNome(),
                    itens.get(i).getPrecoEmCentavos(), itens.get(i).getStatus()))
            .toList();

        return new PedidoDetalheDTO(pedido.getId(), pedido.getNumeroMesa(), pedido.getStatus(),
                pedido.getAbertoEm(), calcularTotal(pedido), itensDTO);
    }
}
