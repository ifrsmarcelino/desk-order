package dev.marcelinoteixeira.entities;

import java.util.ArrayList;

public class Pedido {
    private final int MAX_SIZE = 10;
    private PedidoStatus status;
    private ArrayList<PedidoItem> itens;

    public Pedido(ArrayList<PedidoItem> itens) {
        this.status = PedidoStatus.AGUARDANDO;
        this.itens = itens;
    }

    public int getMaxSize() {
        return MAX_SIZE;
    }

    public PedidoStatus getStatus() {
        return status;
    }

    public void setStatus(PedidoStatus status) {
        this.status = status;
    }

    public ArrayList<PedidoItem> getItens() {
        return itens;
    }

    public void setItens(ArrayList<PedidoItem> newItens) {
        if (newItens == null) throw new IllegalArgumentException("O valor não pode ser nulo");
        if (newItens.isEmpty()) throw new IllegalArgumentException("A lista não pode estar vazia");

        int currentSize = 0;
        if (this.itens != null) currentSize = this.itens.size();

        if (currentSize + newItens.size() > MAX_SIZE) throw new IllegalArgumentException("O valor não pode ser maior que o limite (" + MAX_SIZE + ")");

        if (this.itens != null) {
            this.itens.addAll(newItens);
        } else {
            this.itens = newItens;
        }
    }
}
