package dev.marcelinoteixeira.repository;

import dev.marcelinoteixeira.entities.Identificavel;
import dev.marcelinoteixeira.exception.PersistenciaException;

import java.util.List;
import java.util.Optional;

/**
 * Define as operações básicas de persistência de uma entidade no banco de dados.
 * Erros de acesso ao banco são lançados como {@link PersistenciaException}.
 *
 * @param <T> tipo da entidade, que precisa ter identificador.
 */
public interface Repository<T extends Identificavel> {

    /**
     * Insere uma entidade nova no banco e define nela o identificador gerado.
     *
     * @param entidade entidade que ainda não foi salva.
     * @return identificador gerado.
     */
    int salvar(T entidade);

    /**
     * Busca uma entidade pelo identificador.
     *
     * @param id identificador da entidade.
     * @return entidade encontrada ou {@link Optional#empty()} se não existir.
     */
    Optional<T> buscarPorId(Integer id);

    /**
     * Lista as entidades salvas, ordenadas pelo identificador.
     *
     * @return lista com as entidades.
     */
    List<T> buscarTodos();

    /**
     * Grava as alterações de uma entidade já salva.
     *
     * @param entidade entidade com identificador.
     * @return {@code true} se a entidade foi atualizada; {@code false} se não existe no banco.
     */
    boolean atualizar(T entidade);

    /**
     * Remove uma entidade pelo identificador.
     *
     * @param id identificador da entidade.
     * @return {@code true} se a entidade foi removida; {@code false} se não existe no banco.
     */
    boolean remover(Integer id);
}
