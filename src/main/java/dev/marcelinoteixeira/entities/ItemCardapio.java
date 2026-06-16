package dev.marcelinoteixeira.entities;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "tipo")
@JsonSubTypes({
    @JsonSubTypes.Type(value = Comida.class, name = "COMIDA"),
    @JsonSubTypes.Type(value = Bebida.class, name = "BEBIDA")
})
public abstract class ItemCardapio {
    private String nome;
    private int precoEmCentavos;

    protected ItemCardapio() {}

    public ItemCardapio(String nome, int precoEmCentavos) {
        setNome(nome);
        setPreco(precoEmCentavos);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        if (nome.isBlank()) throw new IllegalArgumentException("O valor não pode ser vazio");
        this.nome = nome;
    }

    public int getPreco() {
        return precoEmCentavos;
    }

    public void setPreco(int preco) {
        if (preco <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.precoEmCentavos = preco;
    }
}
