package dev.marcelinoteixeira.exception;

/**
 * Operação recusada por uma regra de negócio do sistema, como abrir um pedido
 * com um item que saiu do cardápio ou mexer em um pedido encerrado.
 * A mensagem explica o motivo e pode ser mostrada direto ao usuário.
 */
public class RegraNegocioException extends RuntimeException {

    /**
     * Cria a exceção com o motivo da recusa.
     *
     * @param mensagem regra que impediu a operação.
     */
    public RegraNegocioException(String mensagem) {
        super(mensagem);
    }
}
