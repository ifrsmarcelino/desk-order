package dev.marcelinoteixeira.entities;

import java.util.Objects;

/**
 * Classe base para os itens disponíveis no cardápio.
 */
public abstract class ItemCardapio implements Identificavel {
    private Integer id;
    private String nome;
    private int precoEmCentavos;
    private boolean ativo = true;

    /**
     * Cria um item de cardápio com nome e preço.
     *
     * @param nome nome do item.
     * @param precoEmCentavos preço do item em centavos.
     */
    public ItemCardapio(String nome, int precoEmCentavos) {
        setNome(nome);
        setPreco(precoEmCentavos);
    }

    /**
     * Retorna o identificador do item.
     *
     * @return identificador ou {@code null} se o item ainda não foi salvo.
     */
    @Override
    public Integer getId() {
        return id;
    }

    /**
     * Define o identificador do item. Só pode ser chamado uma vez.
     *
     * @param id identificador gerado, que não pode ser nulo.
     */
    @Override
    public void setId(Integer id) {
        if (this.id != null) throw new IllegalStateException("O id já foi definido e não pode ser alterado");
        this.id = Objects.requireNonNull(id, "O id não pode ser nulo");
    }

    /**
     * Retorna o nome do item.
     *
     * @return nome cadastrado.
     */
    public String getNome() {
        return nome;
    }

    /**
     * Altera o nome do item.
     *
     * @param nome novo nome, que não pode ser nulo nem vazio.
     */
    public void setNome(String nome) {
        Objects.requireNonNull(nome, "O nome não pode ser nulo");
        if (nome.isBlank()) throw new IllegalArgumentException("O valor não pode ser vazio");
        this.nome = nome;
    }

    /**
     * Retorna o preço do item.
     *
     * @return preço em centavos.
     */
    public int getPreco() {
        return precoEmCentavos;
    }

    /**
     * Altera o preço do item.
     *
     * @param preco novo preço em centavos, que deve ser positivo.
     */
    public void setPreco(int preco) {
        if (preco <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.precoEmCentavos = preco;
    }

    /**
     * Indica se o item ainda faz parte do cardápio.
     *
     * @return {@code true} se o item está ativo; {@code false} se foi removido do cardápio.
     */
    public boolean isAtivo() {
        return ativo;
    }

    /**
     * Retira o item do cardápio sem apagá-lo, preservando os pedidos que já o utilizam.
     */
    public void desativar() {
        this.ativo = false;
    }
}
