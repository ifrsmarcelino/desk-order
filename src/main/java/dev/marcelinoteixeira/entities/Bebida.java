package dev.marcelinoteixeira.entities;

public class Bebida extends ItemCardapio {
    private int volumeEmMl;
    private BebidaRecipiente recipiente;

    public Bebida() {}

    public Bebida(String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        super(nome, precoEmCentavos);
        setVolumeEmMl(volumeEmMl);
        setRecipiente(recipiente);
    }

    public int getVolumeEmMl() {
        return volumeEmMl;
    }

    public void setVolumeEmMl(int volumeEmMl) {
        if (volumeEmMl <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.volumeEmMl = volumeEmMl;
    }

    public BebidaRecipiente getRecipiente() {
        return recipiente;
    }

    public void setRecipiente(BebidaRecipiente recipiente) {
        this.recipiente = recipiente;
    }
}
