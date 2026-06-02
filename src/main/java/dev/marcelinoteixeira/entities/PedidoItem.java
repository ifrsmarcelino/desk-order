package dev.marcelinoteixeira.entities;

public class PedidoItem {
    private PedidoItemStatus status;
    private final ItemCardapio item;

    public PedidoItem(ItemCardapio item) {
        this.status = PedidoItemStatus.AGUARDANDO;
        this.item = item;
    }

    public PedidoItemStatus getStatus() {
        return status;
    }

    public void setStatus(PedidoItemStatus status) {
        this.status = status;
    }

    public ItemCardapio getItem() {
        return item;
    }
}
