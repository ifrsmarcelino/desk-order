package dev.marcelinoteixeira.exception;

/**
 * Erro na configuração da aplicação, como a falta do {@code db.properties},
 * de uma propriedade obrigatória ou de um script SQL.
 */
public class ConfiguracaoException extends RuntimeException {

    /**
     * Cria a exceção com a descrição do problema.
     *
     * @param mensagem o que está faltando ou errado na configuração.
     */
    public ConfiguracaoException(String mensagem) {
        super(mensagem);
    }

    /**
     * Cria a exceção a partir do erro que impediu a leitura da configuração.
     *
     * @param mensagem o que não pôde ser lido.
     * @param causa erro original.
     */
    public ConfiguracaoException(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }
}
