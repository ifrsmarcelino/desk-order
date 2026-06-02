package dev.marcelinoteixeira.entities;

public class Bebida extends ItemCardapio {
    private int pesoEmMl;
    private BebidaRecipiente recipiente;

    public Bebida(String nome, int precoEmCentavos) {
        super(nome, precoEmCentavos);
    }

    public int getPesoEmMl() {
        return pesoEmMl;
    }

    public void setPesoEmMl(int pesoEmMl) {
        if (pesoEmMl <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.pesoEmMl = pesoEmMl;
    }

    public BebidaRecipiente getRecipiente() {
        return recipiente;
    }

    public void setRecipiente(BebidaRecipiente recipiente) {
        this.recipiente = recipiente;
    }
}
