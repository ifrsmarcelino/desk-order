# Desk Order

## Descrição do sistema

O Desk Order é um sistema simples para gerenciamento de pedidos em restaurante. A proposta é organizar o fluxo de atendimento, permitindo cadastrar itens do cardápio, registrar pedidos dos clientes e acompanhar o status de preparo dos pedidos e de seus itens.

O sistema funciona pelo terminal, com um menu interativo para entrada e saída de dados. As informações são salvas em um banco de dados PostgreSQL, acessado via JDBC.

## Dados manipulados

O sistema manipula os seguintes dados principais:

- Itens do cardápio, separados em comidas e bebidas.
- Comidas, com nome, preço, quantidade de pessoas servidas e peso em gramas.
- Bebidas, com nome, preço, volume em ml e tipo de recipiente.
- Pedidos, com número da mesa, status geral e lista de itens pedidos.
- Itens do pedido, com o item do cardápio escolhido e o status individual de preparo.

## Funcionalidades implementadas

- Cadastrar comidas no cardápio.
- Cadastrar bebidas no cardápio.
- Listar os itens do cardápio.
- Alterar dados de um item do cardápio.
- Remover itens do cardápio (o item sai do cardápio, mas continua nos pedidos já feitos).
- Abrir um novo pedido.
- Adicionar um ou mais itens a um pedido já existente.
- Listar pedidos cadastrados.
- Filtrar os pedidos por mesa, por status ou pelos que estão em aberto.
- Visualizar os detalhes de um pedido.
- Alterar o status geral de um pedido.
- Alterar o status de preparo de um item específico do pedido.
- Bloquear novos itens e mudanças nos itens de pedidos encerrados ou cancelados.
- Fechar o pedido automaticamente quando todos os itens saírem da cozinha: cancelado, se todos os itens foram cancelados, ou encerrado, se algum foi entregue.
- Remover pedidos.
- Calcular e exibir o valor total de cada pedido.

## Organização do projeto

O código está organizado em pacotes com responsabilidades separadas:

- `entities`: classes que representam os dados do sistema.
- `repository`: classes responsáveis pelo acesso aos dados no banco (JDBC).
- `database`: conexão com o PostgreSQL (Factory) e criação das tabelas.
- `enums`: valores fixos usados em todas as camadas (status do pedido, status do item e recipiente da bebida).
- `exception`: exceções do sistema: regra de negócio recusada, erro de acesso ao banco e erro na configuração.
- `service`: classes que concentram as operações e as regras do sistema, recebendo e devolvendo DTOs.
- `dto`: records com os dados que entram e saem dos services.
- `facade`: porta de entrada única do sistema (padrão Facade), que monta repositórios e services e é a única classe usada pela interface.
- `view`: menu de interação com o usuário pelo terminal. O `ConsoleMenu` monta os menus, e o `Terminal` lê as respostas do usuário.
- `view.comando`: uma classe por opção do menu (padrão Command). Cada `Menu` guarda os seus comandos num `Processador`, que executa o comando da opção escolhida. Os submenus também são comandos.

## Itens avaliados

Os caminhos são relativos a `src/main/java/dev/marcelinoteixeira/`.

| Item                             | Onde                                                                                                                                                                                               |
| -------------------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Persistência em banco relacional | PostgreSQL acessado com JDBC nos repositórios (`repository/`), com transações em `Jdbc.emTransacao`.                                                                                               |
| Mapeamento objeto-relacional     | `src/main/resources/sql/schema.sql`: herança com uma tabela por classe (`ItemCardapio`, `Comida` e `Bebida`), 1:N entre pedido e itens e `tb_pedido_item` como tabela associativa (`Pedido.Item`). |
| Repository e DTO                 | `repository/Repository<T>`, implementada por `ItemCardapioRepository` e `PedidoRepository`; records em `dto/`.                                                                                     |
| Padrão criacional                | Factory (`database/DatabaseConnectionFactory`) e Builder (`entities/Pedido.Builder`).                                                                                                              |
| Padrão estrutural                | Facade (`facade/DeskOrderFacade`).                                                                                                                                                                 |
| Padrão comportamental            | Command (`view/comando/`).                                                                                                                                                                         |
| Wrapper classes                  | `Integer id` nas entidades, `Integer.parseInt` em `view/Terminal`.                                                                                                                                 |
| Generics                         | `Repository<T extends Identificavel>`, `Jdbc.emTransacao`, `Terminal.escolherEnum`.                                                                                                                |
| Classes internas                 | `Pedido.Item` (membro), `Pedido.Builder` (estática), `Comparator` anônimo em `view/comando/FiltrarPedidosComando`.                                                                                 |
| Funções, lambdas e streams       | Interface funcional `service/FiltroPedido`, streams nos services e nos repositórios, lambdas nos filtros de pedido.                                                                                |
| Funcionamento do sistema         | Teste de ponta a ponta (ver [Como testar](#como-testar)).                                                                                                                                          |

## Como executar

É preciso ter o Java 21 e o Docker instalados. Os comandos abaixo são executados na pasta do projeto e funcionam igual no Linux e no Windows (no Windows, use `gradlew.bat` no lugar de `./gradlew`).

1. Suba o banco de dados (PostgreSQL 17):

   ```
   docker compose up -d
   ```

2. Execute a aplicação. As tabelas são criadas automaticamente na primeira execução.

   ```
   ./gradlew -q --console=plain run
   ```

Os dados de acesso ao banco ficam em `src/main/resources/db.properties` e são os mesmos do `compose.yaml`.

### Dados de exemplo

Para carregar um cardápio de exemplo, execute com o banco no ar:

```
docker compose exec db psql -U deskorder -d deskorder -f /sql/seed.sql
```

O script apaga todos os pedidos e itens do cardápio antes de inserir os exemplos, então pode ser executado de novo para voltar ao estado inicial.

Para parar o banco, use `docker compose stop`. Para apagar também os dados, use `docker compose down -v`.

## Como testar

O teste de ponta a ponta (`src/test/java/dev/marcelinoteixeira/DeskOrderE2ETest.java`) executa a aplicação de verdade, digitando as opções do menu, e confere o que aparece no console e o que foi gravado no banco. Ele cobre o cardápio, os pedidos, as entradas inválidas e as falhas no meio de uma transação.

Com o banco no ar, execute:

```
./gradlew test
```

O teste usa um banco separado, `deskorder_teste`, no mesmo container, e o cria se ainda não existir. As tabelas dele são recriadas a cada cenário, então os dados da aplicação não são afetados. O relatório fica em `build/reports/tests/test/index.html`.
