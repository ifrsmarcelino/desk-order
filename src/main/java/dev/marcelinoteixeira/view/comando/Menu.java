package dev.marcelinoteixeira.view.comando;

import dev.marcelinoteixeira.exception.PersistenciaException;
import dev.marcelinoteixeira.view.Terminal;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Menu do console. Ele também é um comando, então um menu pode ser
 * a opção de outro menu, como os submenus de cardápio e de pedidos.
 * As opções são numeradas na ordem em que são adicionadas, e a opção 0
 * volta ao menu anterior.
 */
public class Menu implements Comando {
    private final Terminal terminal;
    private final String titulo;
    private final String textoSaida;
    private final List<String> descricoes = new ArrayList<>();
    private final Processador processador = new Processador();

    /**
     * Cria um menu sem opções.
     *
     * @param terminal terminal usado para mostrar o menu e ler a opção.
     * @param titulo título exibido no cabeçalho do menu.
     * @param textoSaida texto da opção 0, como "Voltar" ou "Sair".
     */
    public Menu(Terminal terminal, String titulo, String textoSaida) {
        this.terminal = Objects.requireNonNull(terminal, "O terminal não pode ser nulo");
        this.titulo = Objects.requireNonNull(titulo, "O título não pode ser nulo");
        this.textoSaida = Objects.requireNonNull(textoSaida, "O texto de saída não pode ser nulo");
    }

    /**
     * Adiciona uma opção ao final do menu.
     *
     * @param descricao texto da opção.
     * @param comando comando executado quando a opção é escolhida.
     * @return o próprio menu, para encadear as opções.
     */
    public Menu adicionar(String descricao, Comando comando) {
        descricoes.add(Objects.requireNonNull(descricao, "A descrição não pode ser nula"));
        processador.registrar(descricoes.size(), comando);
        return this;
    }

    /**
     * Mostra o menu e executa as opções escolhidas até o usuário escolher 0.
     * Um erro no banco é mostrado ao usuário, e o menu continua.
     */
    @Override
    public void executar() {
        int opcao;

        do {
            terminal.mostrarCabecalho(titulo);
            for (int i = 0; i < descricoes.size(); i++) {
                System.out.println((i + 1) + ". " + descricoes.get(i));
            }
            System.out.println("0. " + textoSaida);
            opcao = terminal.lerInteiro("Escolha uma opção: ");

            if (opcao != 0) {
                try {
                    if (!processador.direcionar(opcao)) terminal.pausar("Opção inválida.");
                } catch (PersistenciaException e) {
                    terminal.pausar("Erro no banco de dados. " + e.getMessage());
                }
            }
        } while (opcao != 0);
    }
}
