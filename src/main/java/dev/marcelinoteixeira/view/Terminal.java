package dev.marcelinoteixeira.view;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Scanner;

/**
 * Entrada e saída do console usadas pelos menus e pelos comandos.
 * Cada leitura repete a pergunta até receber um valor válido.
 */
public class Terminal {
    private final Scanner scanner;

    /**
     * Cria o terminal que lê as respostas do usuário pelo scanner informado.
     *
     * @param scanner leitor da entrada do usuário.
     */
    public Terminal(Scanner scanner) {
        this.scanner = Objects.requireNonNull(scanner, "O scanner não pode ser nulo");
    }

    /**
     * Lê um número inteiro do terminal, repetindo a pergunta até receber valor válido.
     *
     * @param mensagem mensagem exibida ao usuário.
     * @return número inteiro informado ou zero se a entrada for encerrada.
     */
    public int lerInteiro(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!scanner.hasNextLine()) {
                System.out.println();
                return 0;
            }
            String entrada = scanner.nextLine().trim();

            try {
                return Integer.parseInt(entrada);
            } catch (NumberFormatException e) {
                System.out.println("Informe um número inteiro válido.");
            }
        }
    }

    /**
     * Lê um preço do terminal e converte para centavos.
     *
     * @param mensagem mensagem exibida ao usuário.
     * @return preço em centavos.
     * @throws IllegalArgumentException se a entrada acabar antes de o preço ser informado.
     */
    public int lerPrecoEmCentavos(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!scanner.hasNextLine()) {
                throw new IllegalArgumentException("Entrada encerrada antes de informar o preço");
            }
            String entrada = scanner.nextLine().trim().replace(",", ".");

            try {
                BigDecimal valor = new BigDecimal(entrada);
                if (valor.compareTo(BigDecimal.ZERO) <= 0) {
                    System.out.println("Informe um valor positivo.");
                    continue;
                }
                return valor.multiply(BigDecimal.valueOf(100)).setScale(0, RoundingMode.HALF_UP).intValueExact();
            } catch (ArithmeticException | NumberFormatException e) {
                System.out.println("Informe um preço válido. Exemplo: 29,90.");
            }
        }
    }

    /**
     * Lê um texto não vazio do terminal.
     *
     * @param mensagem mensagem exibida ao usuário.
     * @return texto informado pelo usuário.
     * @throws IllegalArgumentException se a entrada acabar antes de o texto ser informado.
     */
    public String lerTexto(String mensagem) {
        while (true) {
            System.out.print(mensagem);
            if (!scanner.hasNextLine()) {
                throw new IllegalArgumentException("Entrada encerrada antes de informar o texto");
            }
            String texto = scanner.nextLine().trim();
            if (!texto.isBlank()) {
                return texto;
            }
            System.out.println("O texto não pode ser vazio.");
        }
    }

    /**
     * Lê os identificadores dos itens do cardápio que serão incluídos em um pedido.
     *
     * @return lista com os identificadores informados pelo usuário.
     */
    public List<Integer> lerIdsItens() {
        List<Integer> ids = new ArrayList<>();
        System.out.println("Informe os IDs dos itens. Digite 0 para finalizar.");

        while (true) {
            int id = lerInteiro("ID do item: ");
            if (id == 0) break;
            ids.add(id);
        }

        return ids;
    }

    /**
     * Exibe as opções de um enum e lê a opção escolhida pelo usuário.
     *
     * @param enumClass classe do enum exibido.
     * @param titulo texto exibido antes das opções.
     * @param <E> tipo do enum.
     * @return valor do enum escolhido.
     */
    public <E extends Enum<E>> E escolherEnum(Class<E> enumClass, String titulo) {
        E[] valores = enumClass.getEnumConstants();

        while (true) {
            System.out.println(titulo + ":");
            for (int i = 0; i < valores.length; i++) {
                System.out.printf("%d. %s%n", i + 1, valores[i]);
            }

            int opcao = lerInteiro("Escolha: ");
            if (opcao >= 1 && opcao <= valores.length) {
                return valores[opcao - 1];
            }

            System.out.println("Opção inválida. Tente novamente.");
        }
    }

    /**
     * Imprime um cabeçalho visual para separar telas do menu.
     *
     * @param titulo título exibido no cabeçalho.
     */
    public void mostrarCabecalho(String titulo) {
        System.out.println();
        System.out.println("=".repeat(50));
        System.out.println(titulo);
        System.out.println("=".repeat(50));
    }

    /**
     * Exibe uma mensagem opcional e aguarda o usuário pressionar Enter.
     *
     * @param mensagem mensagem exibida antes da pausa ou {@code null} para não exibir mensagem.
     */
    public void pausar(String mensagem) {
        if (mensagem != null && !mensagem.isBlank()) {
            System.out.println(mensagem);
        }
        System.out.print("Pressione Enter para continuar...");
        if (scanner.hasNextLine()) {
            scanner.nextLine();
        } else {
            System.out.println();
        }
    }
}
