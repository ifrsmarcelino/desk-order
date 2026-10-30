package dev.marcelinoteixeira;

import dev.marcelinoteixeira.database.ConfiguracaoBanco;
import dev.marcelinoteixeira.database.InicializadorBanco;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Teste de ponta a ponta do Desk Order.
 * Cada cenário executa o {@link Main} de verdade, digitando as opções do menu pela entrada padrão,
 * e confere o que aparece no console e o que ficou gravado no banco.
 *
 * O teste usa o banco {@code deskorder_teste}, no mesmo container do {@code compose.yaml}, configurado
 * no {@code db.properties} de {@code src/test/resources}. Antes de cada cenário as tabelas são apagadas,
 * recriadas pela aplicação e preenchidas com o {@code seed.sql}, então os ids do cardápio são sempre
 * os do seed: 1 a 5 são comidas (1 = X-Burguer, 2 = Pizza Margherita) e 6 a 10 são bebidas (6 = Refrigerante).
 *
 * Deve ser executado ao final de cada etapa do projeto, com o banco no ar: {@code ./gradlew test}.
 */
@DisplayName("Desk Order de ponta a ponta")
class DeskOrderE2ETest {
    private static final String BANCO_DE_TESTE = "deskorder_teste";
    private static final String ENTER = "";
    private static final String HOJE = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

    private static Connection banco;

    /**
     * Cria o banco de teste, se ainda não existir, e abre a conexão usada para preparar e conferir os dados.
     *
     * @throws SQLException se não for possível criar o banco ou conectar a ele.
     */
    @BeforeAll
    static void conectar() throws SQLException {
        ConfiguracaoBanco configuracao = ConfiguracaoBanco.carregar();
        assertTrue(configuracao.url().endsWith("/" + BANCO_DE_TESTE),
                "Os testes apagam as tabelas e só podem rodar no banco " + BANCO_DE_TESTE + ", mas a configuração aponta para " + configuracao.url());

        String urlAdministracao = configuracao.url().substring(0, configuracao.url().lastIndexOf('/') + 1) + "postgres";
        try (Connection administracao = DriverManager.getConnection(urlAdministracao, configuracao.usuario(), configuracao.senha());
             Statement comando = administracao.createStatement();
             ResultSet resultado = comando.executeQuery("SELECT 1 FROM pg_database WHERE datname = '" + BANCO_DE_TESTE + "'")) {
            if (!resultado.next()) comando.execute("CREATE DATABASE " + BANCO_DE_TESTE);
        } catch (SQLException e) {
            throw new IllegalStateException("Não foi possível conectar ao PostgreSQL. Suba o banco com: docker compose up -d", e);
        }

        banco = DriverManager.getConnection(configuracao.url(), configuracao.usuario(), configuracao.senha());
    }

    /**
     * Fecha a conexão de apoio do teste.
     *
     * @throws SQLException se a conexão não puder ser fechada.
     */
    @AfterAll
    static void desconectar() throws SQLException {
        if (banco != null) banco.close();
    }

    /**
     * Deixa o banco no estado inicial de cada cenário: tabelas recriadas e cardápio do seed.
     *
     * @throws Exception se algum comando falhar ou o seed não puder ser lido.
     */
    @BeforeEach
    void prepararBanco() throws Exception {
        apagarTabelas();
        InicializadorBanco.criarTabelas(banco);
        carregarSeed();
    }

    @Nested
    @DisplayName("Inicialização")
    class Inicializacao {
        @Test
        @DisplayName("cria as tabelas na primeira execução, com o banco vazio")
        void criaAsTabelasNaPrimeiraExecucao() throws SQLException {
            apagarTabelas();

            String saida = executar("1", "1", ENTER, "0", "0");

            assertSaidaContem(saida, "Nenhum item cadastrado.", "Encerrando o sistema.");
            assertEquals(5, consultarInt("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public' "
                    + "AND table_name IN ('tb_item_cardapio', 'tb_comida', 'tb_bebida', 'tb_pedido', 'tb_pedido_item')"));
        }

        @Test
        @DisplayName("mantém os dados de uma execução para a outra")
        void mantemOsDadosEntreExecucoes() {
            executar("1", "2", "Pastel", "12,50", "1", "200", ENTER, "0", "0");
            abrirPedido(4, 11);

            String saida = executar("1", "1", ENTER, "0", "2", "1", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "#11 | Comida | Pastel | R$ 12,50 | serve 1 pessoa(s) | 200g",
                    "#1 | Mesa 4 | AGUARDANDO | 1 item(ns) | Total R$ 12,50");
        }

        @Test
        @DisplayName("avisa quando falta o arquivo de configuração do banco")
        void avisaSemConfiguracao() throws Exception {
            List<Path> arquivos = new ArrayList<>();
            for (URL recurso : Collections.list(Main.class.getClassLoader().getResources("db.properties"))) {
                arquivos.add(Path.of(recurso.toURI()));
            }

            for (Path arquivo : arquivos) Files.move(arquivo, arquivo.resolveSibling("db.properties.oculto"));
            try {
                String saida = executar("0");

                assertSaidaContem(saida, "Erro na configuração: Arquivo de configuração não encontrado: /db.properties");
                assertFalse(saida.contains("Desk Order"));
            } finally {
                for (Path arquivo : arquivos) Files.move(arquivo.resolveSibling("db.properties.oculto"), arquivo);
            }
        }
    }

    @Nested
    @DisplayName("Navegação pelo menu")
    class Navegacao {
        @Test
        @DisplayName("recusa opções inexistentes e entradas que não são números")
        void recusaOpcoesInvalidas() {
            String saida = executar("9", ENTER, "abc", "1", "7", ENTER, "x", "0", "2", "9", ENTER, "0", "0");

            assertEquals(3, contar(saida, "Opção inválida."));
            assertEquals(2, contar(saida, "Informe um número inteiro válido."));
            assertSaidaContem(saida, "Encerrando o sistema.");
        }

        @Test
        @DisplayName("encerra sem erro quando a entrada acaba no meio de um cadastro")
        void encerraQuandoAEntradaAcaba() throws SQLException {
            String saida = executar("1", "2", "Pastel");

            assertSaidaContem(saida, "Erro: Entrada encerrada antes de informar o preço", "Encerrando o sistema.");
            assertEquals(10, consultarInt("SELECT COUNT(*) FROM tb_item_cardapio"));
        }
    }

    @Nested
    @DisplayName("Cardápio")
    class Cardapio {
        @Test
        @DisplayName("lista os itens ativos em ordem de id, com os dados de comida e de bebida")
        void listaOsItens() {
            String saida = executar("1", "1", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "#1 | Comida | X-Burguer | R$ 28,90 | serve 1 pessoa(s) | 350g",
                    "#3 | Comida | Lasanha à bolonhesa | R$ 42,50 | serve 2 pessoa(s) | 700g",
                    "#6 | Bebida | Refrigerante | R$ 6,50 | 350ml | LATA",
                    "#10 | Bebida | Achocolatado | R$ 5,00 | 200ml | CAIXINHA");
            assertTrue(saida.indexOf("#1 |") < saida.indexOf("#2 |") && saida.indexOf("#9 |") < saida.indexOf("#10 |"));
        }

        @Test
        @DisplayName("cadastra uma comida em tb_item_cardapio e tb_comida")
        void cadastraComida() throws SQLException {
            String saida = executar("1", "2", "Pastel", "12,50", "1", "200", ENTER, "0", "0");

            assertSaidaContem(saida, "Comida cadastrada com ID 11.");
            assertEquals("Pastel | 1250 | true | 1 | 200", consultarLinha(
                    "SELECT i.nome, i.preco_centavos, i.ativo::text, c.serve_quantas_pessoas, c.peso_gramas "
                    + "FROM tb_item_cardapio i JOIN tb_comida c ON c.id = i.id WHERE i.id = 11"));
            assertEquals(0, consultarInt("SELECT COUNT(*) FROM tb_bebida WHERE id = 11"));
        }

        @ParameterizedTest(name = "recipiente {0} = {1}")
        @CsvSource({"1, COPO", "2, LATA", "3, GARRAFA", "4, CAIXINHA"})
        @DisplayName("cadastra uma bebida em tb_item_cardapio e tb_bebida, com cada recipiente")
        void cadastraBebida(String opcao, String recipiente) throws SQLException {
            String saida = executar("1", "3", "Chá gelado", "7", "400", opcao, ENTER, "0", "0");

            assertSaidaContem(saida, "Bebida cadastrada com ID 11.");
            assertEquals("Chá gelado | 700 | 400 | " + recipiente, consultarLinha(
                    "SELECT i.nome, i.preco_centavos, b.volume_ml, b.recipiente "
                    + "FROM tb_item_cardapio i JOIN tb_bebida b ON b.id = i.id WHERE i.id = 11"));
            assertEquals(0, consultarInt("SELECT COUNT(*) FROM tb_comida WHERE id = 11"));
        }

        @Test
        @DisplayName("pede de novo o nome, o preço e o recipiente inválidos e recusa quantidade não positiva")
        void validaAsEntradasDoCadastro() throws SQLException {
            String saida = executar("1",
                    "2", ENTER, "Pastel", "abc", "-3", "0", "12,5", "0", "200", ENTER,
                    "3", "Chá gelado", "7", "400", "5", "1", ENTER,
                    "0", "0");

            assertSaidaContem(saida,
                    "O texto não pode ser vazio.",
                    "Informe um preço válido. Exemplo: 29,90.",
                    "Erro: A quantidade de pessoas servidas deve ser positiva",
                    "Opção inválida. Tente novamente.",
                    "Bebida cadastrada com ID 11.");
            assertEquals(2, contar(saida, "Informe um valor positivo."));
            assertEquals(0, consultarInt("SELECT COUNT(*) FROM tb_item_cardapio WHERE nome = 'Pastel'"));
        }

        @Test
        @DisplayName("recusa nome já usado por outro item, sem diferenciar maiúsculas")
        void recusaNomeRepetido() throws SQLException {
            String saida = executar("1",
                    "2", "x-burguer", "10", "1", "100", ENTER,
                    "4", "2", "  X-BURGUER  ", "10", "1", "100", ENTER,
                    "0", "0");

            assertEquals(2, contar(saida, "Erro: Já existe um item com o nome X-Burguer (ID 1)"));
            assertEquals(10, consultarInt("SELECT COUNT(*) FROM tb_item_cardapio"));
            assertEquals("Pizza Margherita", consultarLinha("SELECT nome FROM tb_item_cardapio WHERE id = 2"));
        }

        @Test
        @DisplayName("aceita manter o próprio nome na alteração e reaproveitar o nome de um item removido")
        void aceitaNomesQueNaoConflitam() {
            String saida = executar("1",
                    "4", "1", "X-Burguer", "30", "1", "350", ENTER,
                    "5", "6", ENTER,
                    "3", "Refrigerante", "7", "350", "2", ENTER,
                    "0", "0");

            assertSaidaContem(saida, "Item atualizado.", "Item removido.", "Bebida cadastrada com ID 11.");
        }

        @Test
        @DisplayName("altera os dados de uma comida")
        void alteraComida() throws SQLException {
            String saida = executar("1", "4", "1", "X-Burguer duplo", "34,90", "2", "500", ENTER, "0", "0");

            assertSaidaContem(saida, "Item atualizado.");
            assertEquals("X-Burguer duplo | 3490 | 2 | 500", consultarLinha(
                    "SELECT i.nome, i.preco_centavos, c.serve_quantas_pessoas, c.peso_gramas "
                    + "FROM tb_item_cardapio i JOIN tb_comida c ON c.id = i.id WHERE i.id = 1"));
        }

        @Test
        @DisplayName("altera os dados de uma bebida")
        void alteraBebida() throws SQLException {
            String saida = executar("1", "4", "6", "Refrigerante zero", "7", "500", "3", ENTER, "1", ENTER, "0", "0");

            assertSaidaContem(saida, "Item atualizado.", "#6 | Bebida | Refrigerante zero | R$ 7,00 | 500ml | GARRAFA");
            assertEquals("Refrigerante zero | 700 | 500 | GARRAFA", consultarLinha(
                    "SELECT i.nome, i.preco_centavos, b.volume_ml, b.recipiente "
                    + "FROM tb_item_cardapio i JOIN tb_bebida b ON b.id = i.id WHERE i.id = 6"));
        }

        @Test
        @DisplayName("não altera item inexistente nem item removido")
        void naoAlteraItemInexistente() throws SQLException {
            String saida = executar("1", "4", "99", ENTER, "5", "6", ENTER, "4", "6", ENTER, "0", "0");

            assertEquals(2, contar(saida, "Item não encontrado."));
            assertEquals("Refrigerante | 650", consultarLinha("SELECT nome, preco_centavos FROM tb_item_cardapio WHERE id = 6"));
        }

        @Test
        @DisplayName("remove o item só do cardápio, mantendo o registro no banco")
        void removeItem() throws SQLException {
            String saida = executar("1", "5", "6", ENTER, "5", "6", ENTER, "5", "99", ENTER, "0", "0");

            assertEquals(1, contar(saida, "Item removido."));
            assertEquals(2, contar(saida, "Item não encontrado."));
            assertEquals("false", consultarLinha("SELECT ativo::text FROM tb_item_cardapio WHERE id = 6"));
            assertEquals(1, consultarInt("SELECT COUNT(*) FROM tb_bebida WHERE id = 6"));
            assertFalse(executar("1", "1", ENTER, "0", "0").contains("Refrigerante"));
        }

        @Test
        @DisplayName("avisa quando o cardápio está vazio")
        void avisaCardapioVazio() throws SQLException {
            limparDados();

            String saida = executar("1", "1", ENTER, "4", ENTER, "5", ENTER, "0", "2", "3", ENTER, "0", "0");

            assertEquals(6, contar(saida, "Nenhum item cadastrado."));
            assertSaidaContem(saida, "Cadastre itens no cardápio antes de abrir pedidos.");
        }
    }

    @Nested
    @DisplayName("Pedidos")
    class Pedidos {
        @Test
        @DisplayName("abre um pedido com item repetido e mostra a listagem e o detalhe")
        void abrePedido() throws SQLException {
            String saida = executar("2", "3", "5", "1", "6", "6", "0", ENTER, "1", ENTER, "2", "1", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "Pedido aberto com ID 1.",
                    "#1 | Mesa 5 | AGUARDANDO | 3 item(ns) | Total R$ 41,90",
                    "Pedido #1",
                    "Mesa: 5",
                    "Status: AGUARDANDO",
                    "Aberto em: " + HOJE,
                    "Total: R$ 41,90",
                    "1. X-Burguer | R$ 28,90 | AGUARDANDO",
                    "2. Refrigerante | R$ 6,50 | AGUARDANDO",
                    "3. Refrigerante | R$ 6,50 | AGUARDANDO");
            assertEquals("5 | AGUARDANDO", consultarLinha("SELECT numero_mesa, status FROM tb_pedido WHERE id = 1"));
            assertEquals(List.of("1 | 2890 | AGUARDANDO", "6 | 650 | AGUARDANDO", "6 | 650 | AGUARDANDO"), consultarLinhas(
                    "SELECT item_cardapio_id, preco_centavos, status FROM tb_pedido_item WHERE pedido_id = 1 ORDER BY id"));
        }

        @Test
        @DisplayName("lista os pedidos em ordem de id")
        void listaOsPedidos() {
            abrirPedido(3, 2);
            abrirPedido(1, 1, 1);
            abrirPedido(2, 7);

            String saida = executar("2", "1", ENTER, "0", "0");

            String primeiro = "#1 | Mesa 3 | AGUARDANDO | 1 item(ns) | Total R$ 59,90";
            String segundo = "#2 | Mesa 1 | AGUARDANDO | 2 item(ns) | Total R$ 57,80";
            String terceiro = "#3 | Mesa 2 | AGUARDANDO | 1 item(ns) | Total R$ 9,00";
            assertSaidaContem(saida, primeiro, segundo, terceiro);
            assertTrue(saida.indexOf(primeiro) < saida.indexOf(segundo) && saida.indexOf(segundo) < saida.indexOf(terceiro));
        }

        @Test
        @DisplayName("recusa pedido sem itens, com item inexistente ou removido e com mesa inválida")
        void recusaPedidosInvalidos() throws SQLException {
            String saida = executar("1", "5", "6", ENTER, "0",
                    "2",
                    "3", "5", "0", ENTER,
                    "3", "5", "99", "0", ENTER,
                    "3", "5", "6", "0", ENTER,
                    "3", "0", "1", "0", ENTER,
                    "0", "0");

            assertSaidaContem(saida,
                    "Erro: Informe pelo menos um item para abrir o pedido",
                    "Erro: Item de cardápio não encontrado: 99",
                    "Erro: O item não está mais no cardápio: Refrigerante",
                    "Erro: O número da mesa deve ser positivo");
            assertEquals(0, consultarInt("SELECT COUNT(*) FROM tb_pedido"));
        }

        @Test
        @DisplayName("limita o pedido a 20 itens, na abertura e ao adicionar")
        void limitaAQuantidadeDeItens() throws SQLException {
            List<String> entradas = new ArrayList<>(List.of("2", "3", "5"));
            entradas.addAll(Collections.nCopies(21, "1"));
            entradas.addAll(List.of("0", ENTER, "3", "5"));
            entradas.addAll(Collections.nCopies(20, "1"));
            entradas.addAll(List.of("0", ENTER, "4", "1", "2", "0", ENTER, "0", "0"));

            String saida = executar(entradas);

            assertEquals(2, contar(saida, "Erro: O pedido atingiu o limite de itens (20)"));
            assertSaidaContem(saida, "Pedido aberto com ID 1.");
            assertEquals(20, consultarInt("SELECT COUNT(*) FROM tb_pedido_item WHERE pedido_id = 1"));
        }

        @Test
        @DisplayName("adiciona vários itens a um pedido e recusa pedido inexistente, lista vazia e item inexistente ou removido")
        void adicionaItens() throws SQLException {
            abrirPedido(5, 1);

            String saida = executar("1", "5", "6", ENTER, "0",
                    "2",
                    "4", "1", "2", "8", "0", ENTER,
                    "4", "99", "2", "0", ENTER,
                    "4", "1", "0", ENTER,
                    "4", "1", "3", "99", "0", ENTER,
                    "4", "1", "3", "6", "0", ENTER,
                    "1", ENTER,
                    "0", "0");

            assertSaidaContem(saida,
                    "Itens adicionados ao pedido.",
                    "Pedido não encontrado.",
                    "Erro: Informe pelo menos um item para adicionar ao pedido",
                    "Erro: Item de cardápio não encontrado: 99",
                    "Erro: O item não está mais no cardápio: Refrigerante",
                    "#1 | Mesa 5 | AGUARDANDO | 3 item(ns) | Total R$ 93,30");
            assertEquals(List.of("1 | 2890", "2 | 5990", "8 | 450"), consultarLinhas(
                    "SELECT item_cardapio_id, preco_centavos FROM tb_pedido_item WHERE pedido_id = 1 ORDER BY id"));
        }

        @ParameterizedTest(name = "opção {0} = {1}")
        @CsvSource({"1, AGUARDANDO", "2, PROCESSANDO", "3, ENCERRADO", "4, CANCELADO"})
        @DisplayName("grava cada status do pedido")
        void alteraStatusDoPedido(String opcao, String status) throws SQLException {
            abrirPedido(5, 1);

            String saida = executar("2", "5", "1", opcao, ENTER, "1", ENTER, "0", "0");

            assertSaidaContem(saida, "Status do pedido atualizado.", "#1 | Mesa 5 | " + status + " |");
            assertEquals(status, consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
        }

        @Test
        @DisplayName("recusa status de pedido inexistente e pede de novo a opção de status inválida")
        void recusaStatusDePedidoInvalido() throws SQLException {
            abrirPedido(5, 1);

            String saida = executar("2", "5", "99", "2", ENTER, "5", "1", "9", "2", ENTER, "0", "0");

            assertSaidaContem(saida, "Pedido não encontrado.", "Opção inválida. Tente novamente.", "Status do pedido atualizado.");
            assertEquals("PROCESSANDO", consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
        }

        @ParameterizedTest(name = "opção {0} = {1}")
        @CsvSource({"1, AGUARDANDO", "2, EM_PREPARO", "3, FINALIZADO", "4, ENTREGUE", "5, CANCELADO"})
        @DisplayName("grava cada status de item, só no item escolhido")
        void alteraStatusDoItem(String opcao, String status) throws SQLException {
            abrirPedido(5, 1, 6, 6);

            String saida = executar("2", "6", "1", "2", opcao, ENTER, "2", "1", ENTER, "0", "0");

            assertSaidaContem(saida, "Status do item atualizado.", "2. Refrigerante | R$ 6,50 | " + status);
            assertEquals(List.of("AGUARDANDO", status, "AGUARDANDO"),
                    consultarLinhas("SELECT status FROM tb_pedido_item WHERE pedido_id = 1 ORDER BY id"));
        }

        @Test
        @DisplayName("recusa status de item fora do pedido e de pedido inexistente")
        void recusaStatusDeItemInvalido() throws SQLException {
            abrirPedido(5, 1);

            String saida = executar("2", "6", "1", "0", "2", ENTER, "6", "1", "2", "2", ENTER, "6", "99", ENTER, "0", "0");

            assertEquals(2, contar(saida, "Item não encontrado no pedido."));
            assertSaidaContem(saida, "Pedido não encontrado.");
            assertEquals("AGUARDANDO", consultarLinha("SELECT status FROM tb_pedido_item WHERE pedido_id = 1"));
        }

        @Test
        @DisplayName("mantém o preço cobrado quando o preço do cardápio muda")
        void mantemOPrecoCobrado() throws SQLException {
            abrirPedido(5, 1);

            String saida = executar("1", "4", "1", "X-Burguer", "30", "1", "350", ENTER, "1", ENTER, "0",
                    "2", "4", "1", "1", "0", ENTER, "2", "1", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "#1 | Comida | X-Burguer | R$ 30,00",
                    "1. X-Burguer | R$ 28,90 | AGUARDANDO",
                    "2. X-Burguer | R$ 30,00 | AGUARDANDO",
                    "Total: R$ 58,90");
            assertEquals(List.of("2890", "3000"),
                    consultarLinhas("SELECT preco_centavos FROM tb_pedido_item WHERE pedido_id = 1 ORDER BY id"));
        }

        @Test
        @DisplayName("mantém no pedido o item removido do cardápio")
        void mantemItemRemovidoNoPedido() {
            abrirPedido(5, 1, 6);

            String saida = executar("1", "5", "6", ENTER, "0", "2", "2", "1", ENTER, "1", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "Item removido.",
                    "2. Refrigerante | R$ 6,50 | AGUARDANDO",
                    "#1 | Mesa 5 | AGUARDANDO | 2 item(ns) | Total R$ 35,40");
        }

        @Test
        @DisplayName("remove o pedido junto com os itens, sem afetar os outros pedidos e o cardápio")
        void removePedido() throws SQLException {
            abrirPedido(5, 1, 6);
            abrirPedido(7, 2);

            String saida = executar("2", "7", "1", ENTER, "7", "1", ENTER, "2", "1", ENTER, "0", "0");

            assertSaidaContem(saida, "Pedido removido.");
            assertEquals(2, contar(saida, "Pedido não encontrado."));
            assertEquals(List.of("2"), consultarLinhas("SELECT id FROM tb_pedido"));
            assertEquals(List.of("2"), consultarLinhas("SELECT DISTINCT pedido_id FROM tb_pedido_item"));
            assertEquals(10, consultarInt("SELECT COUNT(*) FROM tb_item_cardapio WHERE ativo"));
        }

        @Test
        @DisplayName("avisa quando não há pedidos ou o pedido não existe")
        void avisaSemPedidos() {
            String saida = executar("2", "1", ENTER, "4", ENTER, "5", ENTER, "7", ENTER, "2", "1", ENTER, "6", "1", ENTER, "0", "0");

            assertEquals(4, contar(saida, "Nenhum pedido cadastrado.\nPressione Enter"));
            assertEquals(2, contar(saida, "Pedido não encontrado."));
        }
    }

    @Nested
    @DisplayName("Regras do pedido")
    class RegrasDoPedido {
        @ParameterizedTest(name = "pedido {1}")
        @CsvSource({"3, ENCERRADO, encerrado", "4, CANCELADO, cancelado"})
        @DisplayName("pedido fechado não aceita itens nem mudança no status dos itens")
        void bloqueiaPedidoFechado(String opcao, String status, String descricao) throws SQLException {
            abrirPedido(5, 1, 6);

            String saida = executar("2", "5", "1", opcao, ENTER, "4", "1", "2", "0", ENTER, "6", "1", "1", "2", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "Erro: O pedido está " + descricao + " e não aceita novos itens",
                    "Erro: O pedido está " + descricao + " e não permite alterar os itens");
            assertEquals(status, consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
            assertEquals(List.of("AGUARDANDO", "AGUARDANDO"),
                    consultarLinhas("SELECT status FROM tb_pedido_item WHERE pedido_id = 1 ORDER BY id"));
        }

        @Test
        @DisplayName("pedido reaberto volta a aceitar itens")
        void aceitaItensDepoisDeReabrir() throws SQLException {
            abrirPedido(5, 1);

            String saida = executar("2", "5", "1", "3", ENTER, "5", "1", "2", ENTER, "4", "1", "2", "0", ENTER, "0", "0");

            assertSaidaContem(saida, "Itens adicionados ao pedido.");
            assertEquals(2, consultarInt("SELECT COUNT(*) FROM tb_pedido_item WHERE pedido_id = 1"));
        }

        @Test
        @DisplayName("encerra o pedido quando todos os itens são entregues ou cancelados")
        void encerraQuandoTodosOsItensSaem() throws SQLException {
            abrirPedido(5, 1, 6, 6);

            String parcial = executar("2", "6", "1", "1", "4", ENTER, "6", "1", "2", "5", ENTER, "0", "0");
            assertEquals("AGUARDANDO", consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
            assertFalse(parcial.contains("o pedido foi encerrado"));

            String saida = executar("2", "6", "1", "3", "4", ENTER, "1", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "Status do item atualizado. Todos os itens foram entregues ou cancelados, e o pedido foi encerrado.",
                    "#1 | Mesa 5 | ENCERRADO | 3 item(ns)");
            assertEquals("ENCERRADO", consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
            assertEquals(List.of("ENTREGUE", "CANCELADO", "ENTREGUE"),
                    consultarLinhas("SELECT status FROM tb_pedido_item WHERE pedido_id = 1 ORDER BY id"));
        }

        @Test
        @DisplayName("cancela o pedido quando todos os itens são cancelados")
        void cancelaQuandoTodosOsItensSaoCancelados() throws SQLException {
            abrirPedido(5, 1, 6);

            String saida = executar("2", "6", "1", "1", "5", ENTER, "6", "1", "2", "5", ENTER, "1", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "Status do item atualizado. Todos os itens foram cancelados, e o pedido foi cancelado.",
                    "#1 | Mesa 5 | CANCELADO | 2 item(ns)");
            assertFalse(saida.contains("o pedido foi encerrado"));
            assertEquals("CANCELADO", consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
            assertEquals(List.of("CANCELADO", "CANCELADO"),
                    consultarLinhas("SELECT status FROM tb_pedido_item WHERE pedido_id = 1 ORDER BY id"));
        }

        @Test
        @DisplayName("não encerra o pedido enquanto algum item não saiu da cozinha")
        void naoEncerraComItemPendente() throws SQLException {
            abrirPedido(5, 1, 6);

            executar("2", "6", "1", "1", "4", ENTER, "6", "1", "2", "3", ENTER, "0", "0");

            assertEquals("AGUARDANDO", consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
        }

        @Test
        @DisplayName("pedido encerrado sozinho pode ser reaberto, e continua reaberto nas próximas leituras")
        void mantemPedidoReaberto() throws SQLException {
            abrirPedido(5, 1);
            executar("2", "6", "1", "1", "4", ENTER, "0", "0");

            String saida = executar("2", "5", "1", "2", ENTER, "1", ENTER, "2", "1", ENTER, "0", "0");

            assertSaidaContem(saida, "#1 | Mesa 5 | PROCESSANDO | 1 item(ns)", "Status: PROCESSANDO");
            assertEquals("PROCESSANDO", consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
        }
    }

    @Nested
    @DisplayName("Filtro de pedidos")
    class FiltroDePedidos {
        private static final String PEDIDO_1 = "#1 | Mesa 3 | AGUARDANDO";
        private static final String PEDIDO_2 = "#2 | Mesa 1 | PROCESSANDO";
        private static final String PEDIDO_3 = "#3 | Mesa 3 | ENCERRADO";

        /**
         * Abre três pedidos: mesa 3 aguardando, mesa 1 processando e mesa 3 encerrado.
         */
        @BeforeEach
        void abrirPedidos() {
            abrirPedido(3, 2);
            abrirPedido(1, 1);
            abrirPedido(3, 7);
            executar("2", "5", "2", "2", ENTER, "5", "3", "3", ENTER, "0", "0");
        }

        @ParameterizedTest(name = "{0}")
        @CsvSource(delimiter = ';', value = {
                "por mesa; 1,3;    true;  false; true",
                "por status; 2,2;  false; true;  false",
                "em aberto; 3;     true;  true;  false"})
        @DisplayName("mostra só os pedidos aceitos pelo filtro")
        void filtraPedidos(String nome, String escolhas, boolean mostra1, boolean mostra2, boolean mostra3) {
            List<String> entradas = new ArrayList<>(List.of("2", "8"));
            entradas.addAll(List.of(escolhas.split(",")));
            entradas.addAll(List.of(ENTER, "0", "0"));

            String saida = executar(entradas);

            assertEquals(mostra1, saida.contains(PEDIDO_1), PEDIDO_1);
            assertEquals(mostra2, saida.contains(PEDIDO_2), PEDIDO_2);
            assertEquals(mostra3, saida.contains(PEDIDO_3), PEDIDO_3);
        }

        @Test
        @DisplayName("lista os pedidos em aberto agrupados pela mesa, do mais antigo para o mais novo")
        void agrupaEmAbertoPelaMesa() {
            abrirPedido(1, 6);
            String quartoPedido = "#4 | Mesa 1 | AGUARDANDO";

            String saida = executar("2", "8", "3", ENTER, "0", "0");

            assertSaidaContem(saida, PEDIDO_2, quartoPedido, PEDIDO_1);
            String encontrados = saida.substring(saida.indexOf("Pedidos Encontrados"));
            assertTrue(encontrados.indexOf(PEDIDO_2) < encontrados.indexOf(quartoPedido)
                    && encontrados.indexOf(quartoPedido) < encontrados.indexOf(PEDIDO_1), encontrados);
        }

        @Test
        @DisplayName("avisa quando nenhum pedido atende ao filtro ou a opção é inválida")
        void avisaFiltroSemResultado() {
            String saida = executar("2", "8", "1", "9", ENTER, "8", "2", "4", ENTER, "8", "7", ENTER, "0", "0");

            assertEquals(2, contar(saida, "Nenhum pedido encontrado."));
            assertSaidaContem(saida, "Opção inválida.");
        }
    }

    @Nested
    @DisplayName("Falhas no banco")
    class FalhasNoBanco {
        @Test
        @DisplayName("desfaz o pedido quando a gravação dos itens falha e o menu continua")
        void desfazOPedido() throws SQLException {
            simularFalha("BEFORE INSERT", "tb_pedido_item");

            String saida = executar("2", "3", "5", "1", "6", "0", ENTER, "1", ENTER, "0", "0");

            assertSaidaContem(saida,
                    "Erro no banco de dados. Não foi possível salvar o pedido: ERROR: falha simulada",
                    "Nenhum pedido cadastrado.",
                    "Encerrando o sistema.");
            assertEquals(0, consultarInt("SELECT COUNT(*) FROM tb_pedido"));
        }

        @Test
        @DisplayName("desfaz o cadastro quando a gravação da subclasse falha")
        void desfazOCadastro() throws SQLException {
            simularFalha("BEFORE INSERT", "tb_bebida");

            String saida = executar("1", "3", "Chá gelado", "7", "400", "1", ENTER, "0", "0");

            assertSaidaContem(saida, "Erro no banco de dados. Não foi possível salvar o item do cardápio: ERROR: falha simulada");
            assertEquals(10, consultarInt("SELECT COUNT(*) FROM tb_item_cardapio"));
        }

        @Test
        @DisplayName("desfaz a alteração quando a gravação da subclasse falha")
        void desfazAAlteracao() throws SQLException {
            simularFalha("BEFORE UPDATE", "tb_comida");

            String saida = executar("1", "4", "1", "X-Burguer duplo", "34,90", "2", "500", ENTER, "0", "0");

            assertSaidaContem(saida, "Erro no banco de dados. Não foi possível atualizar o item do cardápio: ERROR: falha simulada");
            assertEquals("X-Burguer | 2890", consultarLinha("SELECT nome, preco_centavos FROM tb_item_cardapio WHERE id = 1"));
        }

        @Test
        @DisplayName("desfaz a alteração do pedido quando a gravação de um item falha")
        void desfazAAlteracaoDoPedido() throws SQLException {
            abrirPedido(5, 1, 6);
            simularFalha("BEFORE UPDATE", "tb_pedido_item");

            String saida = executar("2", "5", "1", "2", ENTER, "0", "0");

            assertSaidaContem(saida, "Erro no banco de dados. Não foi possível atualizar o pedido: ERROR: falha simulada");
            assertEquals("AGUARDANDO", consultarLinha("SELECT status FROM tb_pedido WHERE id = 1"));
        }
    }

    /**
     * Executa a aplicação digitando as entradas informadas, uma por linha.
     *
     * @param entradas linhas digitadas, na ordem; {@link #ENTER} representa uma linha vazia.
     * @return tudo o que a aplicação escreveu no console.
     */
    private static String executar(String... entradas) {
        return executar(List.of(entradas));
    }

    /**
     * Executa a aplicação digitando as entradas informadas, uma por linha.
     *
     * @param entradas linhas digitadas, na ordem.
     * @return tudo o que a aplicação escreveu no console, incluindo a saída de erro.
     */
    private static String executar(List<String> entradas) {
        InputStream entradaOriginal = System.in;
        PrintStream saidaOriginal = System.out;
        PrintStream erroOriginal = System.err;
        ByteArrayOutputStream console = new ByteArrayOutputStream();

        try (PrintStream saida = new PrintStream(console, true, StandardCharsets.UTF_8)) {
            System.setIn(new ByteArrayInputStream((String.join("\n", entradas) + "\n").getBytes(StandardCharsets.UTF_8)));
            System.setOut(saida);
            System.setErr(saida);
            Main.main(new String[0]);
        } finally {
            System.setIn(entradaOriginal);
            System.setOut(saidaOriginal);
            System.setErr(erroOriginal);
        }

        return console.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    /**
     * Abre um pedido pelo menu.
     *
     * @param mesa número da mesa.
     * @param itemIds ids dos itens do cardápio.
     */
    private static void abrirPedido(int mesa, int... itemIds) {
        List<String> entradas = new ArrayList<>(List.of("2", "3", String.valueOf(mesa)));
        for (int id : itemIds) entradas.add(String.valueOf(id));
        entradas.addAll(List.of("0", ENTER, "0", "0"));

        assertSaidaContem(executar(entradas), "Pedido aberto com ID");
    }

    /**
     * Verifica se a saída contém todos os trechos, mostrando a saída inteira quando algum falta.
     *
     * @param saida saída da aplicação.
     * @param trechos textos esperados.
     */
    private static void assertSaidaContem(String saida, String... trechos) {
        for (String trecho : trechos) {
            assertTrue(saida.contains(trecho), () -> "A saída não contém \"" + trecho + "\":\n" + saida);
        }
    }

    /**
     * Conta quantas vezes um trecho aparece na saída.
     *
     * @param saida saída da aplicação.
     * @param trecho texto procurado.
     * @return número de ocorrências.
     */
    private static int contar(String saida, String trecho) {
        int total = 0;
        for (int i = saida.indexOf(trecho); i >= 0; i = saida.indexOf(trecho, i + trecho.length())) total++;
        return total;
    }

    /**
     * Executa uma consulta e devolve cada linha com as colunas separadas por {@code " | "}.
     *
     * @param sql consulta.
     * @return linhas do resultado.
     * @throws SQLException se a consulta falhar.
     */
    private static List<String> consultarLinhas(String sql) throws SQLException {
        List<String> linhas = new ArrayList<>();
        try (Statement comando = banco.createStatement(); ResultSet resultado = comando.executeQuery(sql)) {
            int colunas = resultado.getMetaData().getColumnCount();
            while (resultado.next()) {
                List<String> valores = new ArrayList<>();
                for (int i = 1; i <= colunas; i++) valores.add(resultado.getString(i));
                linhas.add(String.join(" | ", valores));
            }
        }
        return linhas;
    }

    /**
     * Executa uma consulta que devolve uma linha só.
     *
     * @param sql consulta.
     * @return a linha, com as colunas separadas por {@code " | "}, ou {@code null} se não houver resultado.
     * @throws SQLException se a consulta falhar.
     */
    private static String consultarLinha(String sql) throws SQLException {
        List<String> linhas = consultarLinhas(sql);
        return linhas.isEmpty() ? null : linhas.getFirst();
    }

    /**
     * Executa uma consulta que devolve um número, como um {@code COUNT(*)}.
     *
     * @param sql consulta.
     * @return o número devolvido.
     * @throws SQLException se a consulta falhar.
     */
    private static int consultarInt(String sql) throws SQLException {
        return Integer.parseInt(consultarLinha(sql));
    }

    /**
     * Executa comandos SQL na conexão de apoio.
     *
     * @param sql um ou mais comandos.
     * @throws SQLException se algum comando falhar.
     */
    private static void executarSql(String sql) throws SQLException {
        try (Statement comando = banco.createStatement()) {
            comando.execute(sql);
        }
    }

    /**
     * Apaga todas as tabelas da aplicação.
     *
     * @throws SQLException se o comando falhar.
     */
    private static void apagarTabelas() throws SQLException {
        executarSql("DROP TABLE IF EXISTS tb_pedido_item, tb_pedido, tb_comida, tb_bebida, tb_item_cardapio CASCADE");
    }

    /**
     * Apaga os pedidos e o cardápio, mantendo as tabelas.
     *
     * @throws SQLException se o comando falhar.
     */
    private static void limparDados() throws SQLException {
        executarSql("TRUNCATE tb_pedido_item, tb_pedido, tb_comida, tb_bebida, tb_item_cardapio RESTART IDENTITY");
    }

    /**
     * Carrega o cardápio do {@code seed.sql}, ignorando os comandos próprios do {@code psql} (linhas com barra invertida).
     *
     * @throws IOException se o script não puder ser lido.
     * @throws SQLException se algum comando falhar.
     */
    private static void carregarSeed() throws IOException, SQLException {
        try (InputStream entrada = DeskOrderE2ETest.class.getResourceAsStream("/sql/seed.sql")) {
            String script = new String(entrada.readAllBytes(), StandardCharsets.UTF_8);
            executarSql(script.lines().filter(linha -> !linha.startsWith("\\")).collect(Collectors.joining("\n")));
        }
    }

    /**
     * Cria um gatilho que faz o banco recusar um comando numa tabela, para simular uma falha no meio de uma transação.
     * O gatilho some quando as tabelas são recriadas no próximo cenário.
     *
     * @param momento momento do gatilho, como {@code BEFORE INSERT}.
     * @param tabela tabela que passa a falhar.
     * @throws SQLException se o gatilho não puder ser criado.
     */
    private static void simularFalha(String momento, String tabela) throws SQLException {
        executarSql("CREATE OR REPLACE FUNCTION falha_simulada() RETURNS trigger LANGUAGE plpgsql AS $$ "
                + "BEGIN RAISE EXCEPTION 'falha simulada'; END $$");
        executarSql("CREATE TRIGGER falha_simulada " + momento + " ON " + tabela + " FOR EACH ROW EXECUTE FUNCTION falha_simulada()");
    }
}
