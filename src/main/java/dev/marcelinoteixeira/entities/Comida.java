package dev.marcelinoteixeira.entities;

public class Comida extends ItemCardapio {
    private int serveQuantasPessoas;
    private int pesoEmGramas;

    public Comida() {}

    public Comida(String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        super(nome, precoEmCentavos);
        setServeQuantasPessoas(serveQuantasPessoas);
        setPesoEmGramas(pesoEmGramas);
    }

    public int getServeQuantasPessoas() {
        return serveQuantasPessoas;
    }

    public void setServeQuantasPessoas(int serveQuantasPessoas) {
        if (serveQuantasPessoas <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.serveQuantasPessoas = serveQuantasPessoas;
    }

    public int getPesoEmGramas() {
        return pesoEmGramas;
    }

    public void setPesoEmGramas(int pesoEmGramas) {
        if (pesoEmGramas <= 0) throw new IllegalArgumentException("O valor deve ser positivo");
        this.pesoEmGramas = pesoEmGramas;
    }
}
