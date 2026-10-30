package dev.marcelinoteixeira.view.comando;

/**
 * Ação que o usuário pode escolher em um menu (padrão Command).
 * Cada opção dos menus é uma classe que implementa esta interface.
 */
public interface Comando {
    /**
     * Executa a ação do comando.
     */
    void executar();
}
