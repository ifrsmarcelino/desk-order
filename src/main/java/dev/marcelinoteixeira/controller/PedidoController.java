package dev.marcelinoteixeira.controller;

import dev.marcelinoteixeira.entities.ItemCardapio;
import dev.marcelinoteixeira.entities.Pedido;
import dev.marcelinoteixeira.entities.PedidoItemStatus;
import dev.marcelinoteixeira.entities.PedidoStatus;
import dev.marcelinoteixeira.repository.ItemCardapioRepository;
import dev.marcelinoteixeira.repository.PedidoRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Controller responsável pelas operações relacionadas aos pedidos.
 */
public class PedidoController {
    private final PedidoRepository pedidoRepository;
    private final ItemCardapioRepository itemCardapioRepository;

    /**
     * Cria um controller de pedidos que usa os repositórios informados.
     *
     * @param pedidoRepository repositório dos pedidos.
     * @param itemCardapioRepository repositório dos itens do cardápio.
     */
    public PedidoController(PedidoRepository pedidoRepository, ItemCardapioRepository itemCardapioRepository) {
        this.pedidoRepository = Objects.requireNonNull(pedidoRepository, "O repositório de pedidos não pode ser nulo");
        this.itemCardapioRepository = Objects.requireNonNull(itemCardapioRepository, "O repositório do cardápio não pode ser nulo");
    }

    /**
     * Abre um novo pedido para uma mesa com os itens informados.
     *
     * @param numeroMesa número da mesa associada ao pedido.
     * @param itemIds identificadores dos itens do cardápio que entram no pedido.
     * @return identificador gerado para o pedido.
     */
    public int abrirPedido(int numeroMesa, ArrayList<Integer> itemIds) {
        Pedido.Builder builder = new Pedido.Builder().paraMesa(numeroMesa);
        buscarItensCardapio(itemIds).forEach(builder::adicionarItem);
        return pedidoRepository.salvar(builder.build());
    }

    /**
     * Adiciona um item do cardápio a um pedido existente.
     *
     * @param pedidoId identificador do pedido.
     * @param itemCardapioId identificador do item do cardápio.
     * @return {@code true} se o item foi adicionado; {@code false} se o pedido ou o item não existe.
     */
    public boolean adicionarItem(int pedidoId, int itemCardapioId) {
        Optional<Pedido> pedido = pedidoRepository.buscarPorId(pedidoId);
        Optional<ItemCardapio> item = itemCardapioRepository.buscarPorId(itemCardapioId);

        if (pedido.isEmpty() || item.isEmpty()) {
            return false;
        }

        pedido.get().adicionarItem(item.get());
        return pedidoRepository.atualizar(pedido.get());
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
        if (pedido.isEmpty()) {
            return false;
        }

        pedido.get().setStatus(status);
        return pedidoRepository.atualizar(pedido.get());
    }

    /**
     * Atualiza o status de um item específico dentro de um pedido.
     *
     * @param pedidoId identificador do pedido.
     * @param itemIndex posição do item na lista do pedido, iniciando em zero.
     * @param status novo status do item.
     * @return {@code true} se o status foi atualizado; {@code false} se o pedido ou item não existe.
     */
    public boolean atualizarStatusItem(int pedidoId, int itemIndex, PedidoItemStatus status) {
        Optional<Pedido> pedido = pedidoRepository.buscarPorId(pedidoId);
        if (pedido.isEmpty() || itemIndex < 0 || itemIndex >= pedido.get().getItens().size()) {
            return false;
        }

        pedido.get().getItens().get(itemIndex).setStatus(status);
        return pedidoRepository.atualizar(pedido.get());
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
     * Busca um pedido pelo identificador.
     *
     * @param pedidoId identificador do pedido.
     * @return pedido encontrado ou {@link Optional#empty()} se não existir.
     */
    public Optional<Pedido> buscarPedido(int pedidoId) {
        return pedidoRepository.buscarPorId(pedidoId);
    }

    /**
     * Lista todos os pedidos cadastrados, ordenados pelo identificador.
     *
     * @return lista com os pedidos.
     */
    public List<Pedido> listarPedidos() {
        return pedidoRepository.buscarTodos();
    }

    /**
     * Calcula o valor total de um pedido somando o preço cobrado em cada item.
     *
     * @param pedido pedido que terá o total calculado.
     * @return total do pedido em centavos.
     */
    public int calcularTotalPedido(Pedido pedido) {
        if (pedido == null) {
            throw new IllegalArgumentException("O pedido não pode ser nulo");
        }

        return pedido.getItens()
            .stream()
            .mapToInt(Pedido.Item::getPrecoEmCentavos)
            .sum();
    }

    /**
     * Busca os itens do cardápio a partir dos identificadores informados.
     *
     * @param itemIds identificadores dos itens do cardápio.
     * @return lista de itens do cardápio que vão compor um pedido.
     */
    private List<ItemCardapio> buscarItensCardapio(ArrayList<Integer> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos um item para abrir o pedido");
        }

        List<ItemCardapio> itens = new ArrayList<>();
        for (Integer id : itemIds) {
            ItemCardapio item = itemCardapioRepository.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("Item de cardápio não encontrado: " + id));
            itens.add(item);
        }

        return itens;
    }
}
