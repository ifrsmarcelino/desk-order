package dev.marcelinoteixeira.entities;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/**
 * Classe base para os itens disponíveis no cardápio.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "tipo")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Comida.class, name = "COMIDA"),
    @JsonSubTypes.Type(value = Bebida.class, name = "BEBIDA")
})
public abstract class ItemCardapio {
    private String nome;
    private int precoEmCentavos;

    /**
     * Construtor padrão usado pela biblioteca de persistência JSON.
     */
    protected ItemCardapio() {}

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
     * @param nome novo nome, que não pode ser vazio.
     */
    public void setNome(String nome) {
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
}
