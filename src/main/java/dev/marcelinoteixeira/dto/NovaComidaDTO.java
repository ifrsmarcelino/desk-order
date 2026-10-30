package dev.marcelinoteixeira.dto;

/**
 * Dados digitados para cadastrar ou alterar uma comida.
 *
 * @param nome nome da comida.
 * @param precoEmCentavos preço em centavos.
 * @param serveQuantasPessoas quantidade de pessoas servidas.
 * @param pesoEmGramas peso em gramas.
 */
public record NovaComidaDTO(String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
    /**
     * Valida os dados e remove os espaços das pontas do nome.
     */
    public NovaComidaDTO {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome não pode ser vazio");
        if (precoEmCentavos <= 0) throw new IllegalArgumentException("O preço deve ser positivo");
        if (serveQuantasPessoas <= 0) throw new IllegalArgumentException("A quantidade de pessoas servidas deve ser positiva");
        if (pesoEmGramas <= 0) throw new IllegalArgumentException("O peso deve ser positivo");
        nome = nome.strip();
    }
}
