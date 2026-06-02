package dev.marcelinoteixeira.entities;

public abstract class ItemCardapio {
    private String nome;
    private int precoEmCentavos;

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
