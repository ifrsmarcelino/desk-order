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

public class PedidoController {
    private final PedidoDAO pedidoDAO = PedidoDAO.getInstance();
    private final ItemCardapioDAO itemCardapioDAO = ItemCardapioDAO.getInstance();

    public int abrirPedido(int numeroMesa, ArrayList<Integer> itemIds) {
        ArrayList<PedidoItem> itens = criarItensPedido(itemIds);
        Pedido pedido = new Pedido(numeroMesa, itens);
        Integer id = pedidoDAO.add(pedido);
        if (id == null) throw new IllegalStateException("Não foi possível salvar o pedido");
        return id;
    }

    public boolean adicionarItem(int pedidoId, int itemCardapioId) {
        Pedido pedido = pedidoDAO.find(pedidoId);
        ItemCardapio item = itemCardapioDAO.find(itemCardapioId);

        if (pedido == null || item == null) {
            return false;
        }

        pedido.addItem(new PedidoItem(item));
        return pedidoDAO.update(pedidoId, pedido);
    }

    public boolean atualizarStatusPedido(int pedidoId, PedidoStatus status) {
        Pedido pedido = pedidoDAO.find(pedidoId);
        if (pedido == null) {
            return false;
        }

        pedido.setStatus(status);
        return pedidoDAO.update(pedidoId, pedido);
    }

    public boolean atualizarStatusItem(int pedidoId, int itemIndex, PedidoItemStatus status) {
        Pedido pedido = pedidoDAO.find(pedidoId);
        if (pedido == null || itemIndex < 0 || itemIndex >= pedido.getItens().size()) {
            return false;
        }

        pedido.getItens().get(itemIndex).setStatus(status);
        return pedidoDAO.update(pedidoId, pedido);
    }

    public boolean removerPedido(int pedidoId) {
        return pedidoDAO.remove(pedidoId);
    }

    public Pedido buscarPedido(int pedidoId) {
        return pedidoDAO.find(pedidoId);
    }

    public Map<Integer, Pedido> listarPedidos() {
        return pedidoDAO.listWithIds();
    }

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
