package dev.marcelinoteixeira.entities;

/**
 * Representa um item específico dentro de um pedido.
 */
public class PedidoItem {
    private PedidoItemStatus status;
    private ItemCardapio item;

    /**
     * Construtor padrão usado pela biblioteca de persistência JSON.
     */
    public PedidoItem() {}

    /**
     * Cria um item de pedido a partir de um item do cardápio.
     *
     * @param item item do cardápio escolhido para o pedido.
     */
    public PedidoItem(ItemCardapio item) {
        setItem(item);
        this.status = PedidoItemStatus.AGUARDANDO;
    }

    /**
     * Retorna o status de preparo deste item.
     *
     * @return status atual do item.
     */
    public PedidoItemStatus getStatus() {
        return status;
    }

    /**
     * Altera o status de preparo deste item.
     *
     * @param status novo status do item.
     */
    public void setStatus(PedidoItemStatus status) {
        this.status = status;
    }

    /**
     * Retorna o item do cardápio associado ao item do pedido.
     *
     * @return item do cardápio.
     */
    public ItemCardapio getItem() {
        return item;
    }

    /**
     * Altera o item do cardápio associado ao item do pedido.
     *
     * @param item item do cardápio, que não pode ser nulo.
     */
    public void setItem(ItemCardapio item) {
        if (item == null) throw new IllegalArgumentException("O item não pode ser nulo");
        this.item = item;
    }
}
