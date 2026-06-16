package dev.marcelinoteixeira.entities;

public class PedidoItem {
    private PedidoItemStatus status;
    private ItemCardapio item;

    public PedidoItem() {}

    public PedidoItem(ItemCardapio item) {
        setItem(item);
        this.status = PedidoItemStatus.AGUARDANDO;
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

    public void setItem(ItemCardapio item) {
        if (item == null) throw new IllegalArgumentException("O item não pode ser nulo");
        this.item = item;
    }
}
