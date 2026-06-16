package dev.marcelinoteixeira.entities;

/**
 * Representa uma comida cadastrada no cardápio.
 */
public class Comida extends ItemCardapio {
    private int serveQuantasPessoas;
    private int pesoEmGramas;

    /**
     * Construtor padrão usado pela biblioteca de persistência JSON.
     */
    public Comida() {}

    /**
     * Cria uma comida para o cardápio.
     *
     * @param nome nome da comida.
     * @param precoEmCentavos preço em centavos.
     * @param serveQuantasPessoas quantidade de pessoas servidas.
     * @param pesoEmGramas peso em gramas.
     */
    public Comida(String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        super(nome, precoEmCentavos);
        setServeQuantasPessoas(serveQuantasPessoas);
        setPesoEmGramas(pesoEmGramas);
    }

    /**
     * Retorna quantas pessoas a comida serve.
     *
     * @return quantidade de pessoas.
     */
    public int getServeQuantasPessoas() {
        return serveQuantasPessoas;
    }

    /**
     * Altera a quantidade de pessoas servidas pela comida.
     *
     * @param serveQuantasPessoas quantidade positiva de pessoas.
     */
    public void setServeQuantasPessoas(int serveQuantasPessoas) {
        if (serveQuantasPessoas <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.serveQuantasPessoas = serveQuantasPessoas;
    }

    /**
     * Retorna o peso da comida.
     *
     * @return peso em gramas.
     */
    public int getPesoEmGramas() {
        return pesoEmGramas;
    }

    /**
     * Altera o peso da comida.
     *
     * @param pesoEmGramas peso positivo em gramas.
     */
    public void setPesoEmGramas(int pesoEmGramas) {
        if (pesoEmGramas <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.pesoEmGramas = pesoEmGramas;
    }
}
