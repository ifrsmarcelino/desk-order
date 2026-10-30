package dev.marcelinoteixeira.dto;

import dev.marcelinoteixeira.entities.BebidaRecipiente;

import java.util.Objects;

/**
 * Item do cardápio pronto para exibição.
 * Os campos que não se aplicam ao tipo do item ficam {@code null}: uma comida não tem volume
 * nem recipiente, e uma bebida não tem peso nem quantidade de pessoas.
 *
 * @param id identificador do item.
 * @param tipo se o item é comida ou bebida.
 * @param nome nome do item.
 * @param precoEmCentavos preço atual em centavos.
 * @param serveQuantasPessoas quantidade de pessoas servidas, só para comida.
 * @param pesoEmGramas peso em gramas, só para comida.
 * @param volumeEmMl volume em mililitros, só para bebida.
 * @param recipiente recipiente, só para bebida.
 */
public record ItemCardapioDTO(int id, Tipo tipo, String nome, int precoEmCentavos,
                              Integer serveQuantasPessoas, Integer pesoEmGramas,
                              Integer volumeEmMl, BebidaRecipiente recipiente) {
    /**
     * Tipos de item do cardápio.
     */
    public enum Tipo {
        /** Comida. */
        COMIDA,
        /** Bebida. */
        BEBIDA
    }

    /**
     * Garante que o tipo e o nome foram informados.
     */
    public ItemCardapioDTO {
        Objects.requireNonNull(tipo, "O tipo não pode ser nulo");
        Objects.requireNonNull(nome, "O nome não pode ser nulo");
    }

    /**
     * Cria o DTO de uma comida.
     *
     * @param id identificador do item.
     * @param nome nome da comida.
     * @param precoEmCentavos preço em centavos.
     * @param serveQuantasPessoas quantidade de pessoas servidas.
     * @param pesoEmGramas peso em gramas.
     * @return DTO com os campos de bebida nulos.
     */
    public static ItemCardapioDTO comida(int id, String nome, int precoEmCentavos, int serveQuantasPessoas, int pesoEmGramas) {
        return new ItemCardapioDTO(id, Tipo.COMIDA, nome, precoEmCentavos, serveQuantasPessoas, pesoEmGramas, null, null);
    }

    /**
     * Cria o DTO de uma bebida.
     *
     * @param id identificador do item.
     * @param nome nome da bebida.
     * @param precoEmCentavos preço em centavos.
     * @param volumeEmMl volume em mililitros.
     * @param recipiente recipiente.
     * @return DTO com os campos de comida nulos.
     */
    public static ItemCardapioDTO bebida(int id, String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
        return new ItemCardapioDTO(id, Tipo.BEBIDA, nome, precoEmCentavos, null, null, volumeEmMl, recipiente);
    }
}
