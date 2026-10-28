package dev.marcelinoteixeira.entities;

/**
 * Define uma entidade que possui identificador gerado pelo banco de dados.
 */
public interface Identificavel {

    /**
     * Retorna o identificador da entidade.
     *
     * @return identificador ou {@code null} se a entidade ainda não foi salva.
     */
    Integer getId();

    /**
     * Define o identificador da entidade. Só pode ser chamado uma vez.
     *
     * @param id identificador gerado, que não pode ser nulo.
     */
    void setId(Integer id);
}
