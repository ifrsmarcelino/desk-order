package dev.marcelinoteixeira.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;

public class Pedido {
    private final int MAX_SIZE = 10;
    private int numeroMesa;
    private PedidoStatus status;
    private ArrayList<PedidoItem> itens;

    public Pedido() {}

    public Pedido(ArrayList<PedidoItem> itens) {
        this(1, itens);
    }

    public Pedido(int numeroMesa, ArrayList<PedidoItem> itens) {
        this.status = PedidoStatus.AGUARDANDO;
        setNumeroMesa(numeroMesa);
        setItens(itens);
    }

    @JsonIgnore
    public int getMaxSize() {
        return MAX_SIZE;
    }

    public int getNumeroMesa() {
        return numeroMesa;
    }

    public void setNumeroMesa(int numeroMesa) {
        if (numeroMesa <= 0) throw new IllegalArgumentException("O número da mesa deve ser positivo");
        this.numeroMesa = numeroMesa;
    }

    public PedidoStatus getStatus() {
        return status;
    }

    public void setStatus(PedidoStatus status) {
        if (status == null) throw new IllegalArgumentException("O status não pode ser nulo");
        this.status = status;
    }

    public ArrayList<PedidoItem> getItens() {
        return itens;
    }

    public void setItens(ArrayList<PedidoItem> newItens) {
        if (newItens == null) throw new IllegalArgumentException("O valor não pode ser nulo");
        if (newItens.isEmpty()) throw new IllegalArgumentException("A lista não pode estar vazia");
        if (newItens.size() > MAX_SIZE) throw new IllegalArgumentException("O valor não pode ser maior que o limite (" + MAX_SIZE + ")");
        this.itens = newItens;
    }

    public void addItem(PedidoItem item) {
        if (item == null) throw new IllegalArgumentException("O item não pode ser nulo");
        if (itens == null) itens = new ArrayList<>();
        if (itens.size() >= MAX_SIZE) throw new IllegalArgumentException("O pedido atingiu o limite de itens (" + MAX_SIZE + ")");
        itens.add(item);
    }
}
