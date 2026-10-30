package dev.marcelinoteixeira.dto;

import dev.marcelinoteixeira.entities.BebidaRecipiente;

import java.util.Objects;

/**
 * Dados digitados para cadastrar ou alterar uma bebida.
 *
 * @param nome nome da bebida.
 * @param precoEmCentavos preço em centavos.
 * @param volumeEmMl volume em mililitros.
 * @param recipiente tipo de recipiente.
 */
public record NovaBebidaDTO(String nome, int precoEmCentavos, int volumeEmMl, BebidaRecipiente recipiente) {
    /**
     * Valida os dados e remove os espaços das pontas do nome.
     */
    public NovaBebidaDTO {
        if (nome == null || nome.isBlank()) throw new IllegalArgumentException("O nome não pode ser vazio");
        if (precoEmCentavos <= 0) throw new IllegalArgumentException("O preço deve ser positivo");
        if (volumeEmMl <= 0) throw new IllegalArgumentException("O volume deve ser positivo");
        Objects.requireNonNull(recipiente, "O recipiente não pode ser nulo");
        nome = nome.strip();
    }
}
