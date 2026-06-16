package dev.marcelinoteixeira.entities;

/**
 * Representa uma bebida cadastrada no cardápio.
 */
public class Bebida extends ItemCardapio {
    private int volumeEmMl;
    private BebidaRecipiente recipiente;

    /**
     * Construtor padrão usado pela biblioteca de persistência JSON.
     */
    public Bebida() {}

    /**
     * Cria uma bebida para o cardápio.
     *
     * @param nome nome da bebida.
     * @param precoEmCentavos preço em centavos.
     * @param volumeEmMl volume em mililitros.
     * @param recipiente tipo de recipiente da bebida.
     */
    public Bebida(String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        super(nome, precoEmCentavos);
        setVolumeEmMl(volumeEmMl);
        setRecipiente(recipiente);
    }

    /**
     * Retorna o volume da bebida.
     *
     * @return volume em mililitros.
     */
    public int getVolumeEmMl() {
        return volumeEmMl;
    }

    /**
     * Altera o volume da bebida.
     *
     * @param volumeEmMl volume positivo em mililitros.
     */
    public void setVolumeEmMl(int volumeEmMl) {
        if (volumeEmMl <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.volumeEmMl = volumeEmMl;
    }

    /**
     * Retorna o tipo de recipiente da bebida.
     *
     * @return recipiente cadastrado.
     */
    public BebidaRecipiente getRecipiente() {
        return recipiente;
    }

    /**
     * Altera o tipo de recipiente da bebida.
     *
     * @param recipiente novo recipiente.
     */
    public void setRecipiente(BebidaRecipiente recipiente) {
        this.recipiente = recipiente;
    }
}
