package dev.marcelinoteixeira.controller;

import dev.marcelinoteixeira.dao.ItemCardapioDAO;
import dev.marcelinoteixeira.dao.PedidoDAO;
import dev.marcelinoteixeira.entities.ItemCardapio;
import dev.marcelinoteixeira.entities.Pedido;
import dev.marcelinoteixeira.entities.PedidoItem;
import dev.marcelinoteixeira.entities.PedidoItemStatus;
import dev.marcelinoteixeira.entities.PedidoStatus;

import java.util.ArrayList;
import java.util.Map;

/**
 * Controller responsável pelas operações relacionadas aos pedidos.
 */
public class PedidoController {
    private final PedidoDAO pedidoDAO = PedidoDAO.getInstance();
    private final ItemCardapioDAO itemCardapioDAO = ItemCardapioDAO.getInstance();

    /**
     * Cria um controller de pedidos usando os DAOs compartilhados da aplicação.
     */
    public PedidoController() {}

    /**
     * Abre um novo pedido para uma mesa com os itens informados.
     *
     * @param numeroMesa número da mesa associada ao pedido.
     * @param itemIds identificadores dos itens do cardápio que entram no pedido.
     * @return identificador gerado para o pedido.
     */
    public int abrirPedido(int numeroMesa, ArrayList<Integer> itemIds) {
        ArrayList<PedidoItem> itens = criarItensPedido(itemIds);
        Pedido pedido = new Pedido(numeroMesa, itens);
        Integer id = pedidoDAO.add(pedido);
        if (id == null) throw new IllegalStateException("Não foi possível salvar o pedido");
        return id;
    }

    /**
     * Adiciona um item do cardápio a um pedido existente.
     *
     * @param pedidoId identificador do pedido.
     * @param itemCardapioId identificador do item do cardápio.
     * @return {@code true} se o item foi adicionado; {@code false} se o pedido ou o item não existe.
     */
    public boolean adicionarItem(int pedidoId, int itemCardapioId) {
        Pedido pedido = pedidoDAO.find(pedidoId);
        ItemCardapio item = itemCardapioDAO.find(itemCardapioId);

        if (pedido == null || item == null) {
            return false;
        }

        pedido.addItem(new PedidoItem(item));
        return pedidoDAO.update(pedidoId, pedido);
    }

    /**
     * Atualiza o status geral de um pedido.
     *
     * @param pedidoId identificador do pedido.
     * @param status novo status do pedido.
     * @return {@code true} se o status foi atualizado; {@code false} se o pedido não existe.
     */
    public boolean atualizarStatusPedido(int pedidoId, PedidoStatus status) {
        Pedido pedido = pedidoDAO.find(pedidoId);
        if (pedido == null) {
            return false;
        }

        pedido.setStatus(status);
        return pedidoDAO.update(pedidoId, pedido);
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
        Pedido pedido = pedidoDAO.find(pedidoId);
        if (pedido == null || itemIndex < 0 || itemIndex >= pedido.getItens().size()) {
            return false;
        }

        pedido.getItens().get(itemIndex).setStatus(status);
        return pedidoDAO.update(pedidoId, pedido);
    }

    /**
     * Remove um pedido pelo identificador.
     *
     * @param pedidoId identificador do pedido.
     * @return {@code true} se o pedido foi removido; {@code false} se não existe ou não pôde ser salvo.
     */
    public boolean removerPedido(int pedidoId) {
        return pedidoDAO.remove(pedidoId);
    }

    /**
     * Busca um pedido pelo identificador.
     *
     * @param pedidoId identificador do pedido.
     * @return pedido encontrado ou {@code null} se não existir.
     */
    public Pedido buscarPedido(int pedidoId) {
        return pedidoDAO.find(pedidoId);
    }

    /**
     * Lista todos os pedidos cadastrados com seus identificadores.
     *
     * @return mapa em que a chave é o identificador e o valor é o pedido.
     */
    public Map<Integer, Pedido> listarPedidos() {
        return pedidoDAO.listWithIds();
    }

    /**
     * Calcula o valor total de um pedido somando o preço de seus itens.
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
            .map(PedidoItem::getItem)
            .mapToInt(ItemCardapio::getPreco)
            .sum();
    }

    /**
     * Cria a lista de itens de pedido a partir dos identificadores do cardápio.
     *
     * @param itemIds identificadores dos itens do cardápio.
     * @return lista de itens preparada para compor um pedido.
     */
    private ArrayList<PedidoItem> criarItensPedido(ArrayList<Integer> itemIds) {
        if (itemIds == null || itemIds.isEmpty()) {
            throw new IllegalArgumentException("Informe pelo menos um item para abrir o pedido");
        }

        ArrayList<PedidoItem> itens = new ArrayList<>();
        for (Integer id : itemIds) {
            ItemCardapio item = itemCardapioDAO.find(id);
            if (item == null) {
                throw new IllegalArgumentException("Item de cardápio não encontrado: " + id);
            }
            itens.add(new PedidoItem(item));
        }

        return itens;
    }
}
