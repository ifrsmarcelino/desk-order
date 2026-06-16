package dev.marcelinoteixeira.entities;

import com.fasterxml.jackson.annotation.JsonIgnore;

import java.util.ArrayList;

/**
 * Representa um pedido feito no restaurante.
 */
public class Pedido {
    private final int MAX_SIZE = 10;
    private int numeroMesa;
    private PedidoStatus status;
    private ArrayList<PedidoItem> itens;

    /**
     * Construtor padrão usado pela biblioteca de persistência JSON.
     */
    public Pedido() {}

    /**
     * Cria um pedido sem informar mesa, usando a mesa padrão 1.
     *
     * @param itens lista inicial de itens do pedido.
     */
    public Pedido(ArrayList<PedidoItem> itens) {
        this(1, itens);
    }

    /**
     * Cria um pedido para uma mesa com uma lista inicial de itens.
     *
     * @param numeroMesa número da mesa associada ao pedido.
     * @param itens lista inicial de itens do pedido.
     */
    public Pedido(int numeroMesa, ArrayList<PedidoItem> itens) {
        this.status = PedidoStatus.AGUARDANDO;
        setNumeroMesa(numeroMesa);
        setItens(itens);
    }

    /**
     * Retorna a quantidade máxima de itens permitida no pedido.
     *
     * @return limite máximo de itens.
     */
    @JsonIgnore
    public int getMaxSize() {
        return MAX_SIZE;
    }

    /**
     * Retorna o número da mesa do pedido.
     *
     * @return número da mesa.
     */
    public int getNumeroMesa() {
        return numeroMesa;
    }

    /**
     * Altera o número da mesa do pedido.
     *
     * @param numeroMesa número positivo da mesa.
     */
    public void setNumeroMesa(int numeroMesa) {
        if (numeroMesa <= 0) throw new IllegalArgumentException("O número da mesa deve ser positivo");
        this.numeroMesa = numeroMesa;
    }

    /**
     * Retorna o status geral do pedido.
     *
     * @return status atual do pedido.
     */
    public PedidoStatus getStatus() {
        return status;
    }

    /**
     * Altera o status geral do pedido.
     *
     * @param status novo status, que não pode ser nulo.
     */
    public void setStatus(PedidoStatus status) {
        if (status == null) throw new IllegalArgumentException("O status não pode ser nulo");
        this.status = status;
    }

    /**
     * Retorna os itens que compõem o pedido.
     *
     * @return lista de itens do pedido.
     */
    public ArrayList<PedidoItem> getItens() {
        return itens;
    }

    /**
     * Substitui a lista de itens do pedido.
     *
     * @param newItens nova lista de itens, não vazia e dentro do limite máximo.
     */
    public void setItens(ArrayList<PedidoItem> newItens) {
        if (newItens == null) throw new IllegalArgumentException("O valor não pode ser nulo");
        if (newItens.isEmpty()) throw new IllegalArgumentException("A lista não pode estar vazia");
        if (newItens.size() > MAX_SIZE) throw new IllegalArgumentException("O valor não pode ser maior que o limite (" + MAX_SIZE + ")");
        this.itens = newItens;
    }

    /**
     * Adiciona um novo item ao pedido.
     *
     * @param item item que será adicionado ao pedido.
     */
    public void addItem(PedidoItem item) {
        if (item == null) throw new IllegalArgumentException("O item não pode ser nulo");
        if (itens == null) itens = new ArrayList<>();
        if (itens.size() >= MAX_SIZE) throw new IllegalArgumentException("O pedido atingiu o limite de itens (" + MAX_SIZE + ")");
        itens.add(item);
    }
}
