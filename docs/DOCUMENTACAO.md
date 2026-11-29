---
title: "Sistema de Controle de Estacionamento"
subtitle: "Documentação — Trabalho Final de Programação de Software Aplicado (2026/2)"
lang: pt-BR
---

# 1. Visão geral

O sistema controla o estacionamento pago de um centro comercial que funciona com cancelas. Ele é uma aplicação web Java (Spring Boot) com três tipos de cliente:

| Cliente | Funcionalidade | Onde está |
| --- | --- | --- |
| Cancela de entrada | Emite o ticket com código, placa e data/hora de entrada | Serviço web `POST /api/entrada` |
| Cancela de saída | Valida o ticket (por código ou placa) e informa se a cancela abre | Serviço web `POST /api/saida/validar` |
| Operador do caixa | Consulta o valor devido e libera o ticket com o pagamento | Tela `/caixa` |
| Gerência | Total recebido e número de tickets cortesia, por dia e por mês | Tela `/gerencial` |

Como o enunciado exige, as funções usadas pelas cancelas são **endpoints de um serviço web REST** (JSON). O caixa e o módulo gerencial são **interfaces gráficas web** renderizadas no servidor. Há também uma página de demonstração (`/cancelas`) que simula as cancelas chamando o serviço web.

**Regras de cobrança** (implementadas em `Ticket.calcularValor`):

| Permanência | Valor |
| --- | --- |
| Até 15 minutos (inclusive) | Cortesia: saída liberada sem pagamento |
| Até 1 hora (inclusive) | R$ 15,00 |
| Acima de 1 hora | R$ 15,00 + R$ 4,50 por hora extra ou fração |

**Tecnologias:** Java 17, Spring Boot 3.3 (Spring MVC), Thymeleaf, JPA/Hibernate (ORM), banco relacional H2 e JUnit 5.

# 2. Arquitetura

O sistema segue uma **arquitetura em camadas**. Cada camada é um pacote dentro de `br.com.estacionamento`, e cada camada só depende das camadas abaixo dela.

| Camada | Pacote | Responsabilidade |
| --- | --- | --- |
| Apresentação (serviço web) | `controller.api` | Recebe as requisições REST das cancelas e devolve JSON |
| Apresentação (telas) | `controller.web` + `templates/` | Controllers MVC e views Thymeleaf do caixa e do gerencial |
| Serviço | `service` | Casos de uso; coordena domínio e repositórios; define as transações |
| Domínio | `dominio` | Entidades e regras de negócio (Domain Model) |
| Persistência | `persistencia` | Repositórios: interfaces e implementações com JPA/Hibernate |
| Transferência de dados | `dto` | Objetos de entrada e saída das telas e da API |
| Exceções | `excecao` | Exceções do sistema, usadas entre as camadas |

Fluxo de uma requisição:

```
Cancela / Navegador
   │  HTTP
   ▼
controller (api | web) ──► service ──► dominio (regras)
                              │
                              ▼
                        persistencia (Repository) ──► JPA/Hibernate ──► Banco H2
```

# 3. Diagrama de classes

O diagrama a seguir agrupa as classes nos pacotes da arquitetura, de cima para baixo: apresentação, serviço, domínio/persistência e, por último, DTOs e exceções. A imagem em alta resolução está em `docs/diagramas/diagrama-classes.png`.

::: {.diagrama}
![Diagrama de classes](diagramas/diagrama-classes.png)
:::

Para não poluir o desenho, o diagrama não traz setas de uso dos DTOs. O uso de cada um é:

| DTO | Usado por | Para quê |
| --- | --- | --- |
| `SolicitacaoEntradaDTO`, `TicketDTO` | `EntradaController` | Corpo e resposta de `POST /api/entrada` |
| `SolicitacaoSaidaDTO`, `SaidaDTO` | `SaidaController`, `SaidaService` | Corpo e resposta de `POST /api/saida/validar` |
| `CobrancaDTO` | `PagamentoService`, `CaixaController` | Dados exibidos na tela do caixa |
| `RelatorioDTO`, `LinhaRelatorioDTO` | `RelatorioService`, `GerencialController` | Dados exibidos na tela gerencial |
| `ErroDTO` | `ApiExceptionHandler` | Corpo das respostas de erro da API |

# 4. Padrões de projeto utilizados

## 4.1 MVC — camada de apresentação (obrigatório)

O padrão MVC é aplicado com o Spring MVC, com renderização **no servidor (SSR)** pelo Thymeleaf:

- **Controller:** `CaixaController`, `GerencialController` e `HomeController` (pacote `controller.web`). Eles recebem a requisição, chamam a camada de serviço e preenchem o `Model`.
- **Model:** os objetos colocados no `Model` do Spring: `CobrancaDTO` (caixa), `RelatorioDTO` (gerencial), mensagens de erro e de sucesso.
- **View:** os templates `caixa.html`, `gerencial.html`, `index.html` e `cancelas.html` (em `src/main/resources/templates`), que apenas exibem os dados do modelo.

Exemplo, a consulta gerencial: o `GerencialController.tela()` recebe o filtro (dia ou mês), chama o `RelatorioService`, coloca o `RelatorioDTO` no modelo e devolve o nome da view `gerencial`. O Thymeleaf então gera o HTML.

No serviço web das cancelas, os `@RestController` (`EntradaController`, `SaidaController`) cumprem o papel de controller. A "view" é a representação JSON dos DTOs, gerada automaticamente pelo Spring.

O registro de pagamento no caixa usa também **Post/Redirect/Get**: depois do `POST /caixa/pagar`, o controller redireciona para `GET /caixa`, evitando um pagamento duplicado se o operador recarregar a página.

## 4.2 Domain Model — camada de domínio (obrigatório)

As regras de negócio ficam **nos objetos do domínio**, e não nos serviços. Os serviços apenas coordenam.

- **`Ticket`** concentra as regras do estacionamento:
  - `estaNaCortesia()`: verifica os 15 minutos de cortesia;
  - `calcularValor()`: aplica a tabela de preços (valor fixo e hora extra ou fração);
  - `registrarPagamento()`: impede pagar duas vezes, pagar na cortesia ou pagar um ticket que já saiu. Também **cria** o `Pagamento`;
  - `podeSair()` e `registrarSaida()`: liberam a cancela só na cortesia ou com pagamento, e impedem reutilizar o ticket;
  - `validarPlaca()`: valida e normaliza a placa (formatos ABC1234 e ABC1D23).
- **`Pagamento`** só pode ser criado pelo `Ticket` (construtor com visibilidade de pacote), o que garante que todo pagamento respeite as regras.
- **`Periodo`** é um *Value Object* imutável que representa um dia ou um mês como o intervalo `[início, fim)`, usado nos filtros do gerencial.
- **`FormaPagamento`** é um enum com as formas aceitas.

Por exemplo, o `PagamentoService.registrarPagamento()` só busca o ticket, chama `ticket.registrarPagamento(forma, horario)` e salva o resultado. A decisão de "pode ou não pagar" e o cálculo do valor são do `Ticket`.

## 4.3 Repository — camada de persistência (obrigatório)

Os serviços acessam os dados apenas por **interfaces de repositório**, escritas em termos do domínio:

- `TicketRepository`: `salvar`, `buscarPorCodigo`, `buscarAbertoPorPlaca`, `listarAbertos`, `contarSaidasCortesiaNoPeriodo`...
- `PagamentoRepository`: `salvar`, `buscarPorCodigoTicket`, `somarValoresNoPeriodo`, `contarNoPeriodo`...

As implementações `JpaTicketRepository` e `JpaPagamentoRepository` usam o `EntityManager` do JPA, com consultas JPQL. Os totais do relatório gerencial são calculados pelo banco (`SUM` e `COUNT`).

Como os serviços dependem só das interfaces, os testes unitários usam implementações **em memória** (`EmMemoriaTicketRepository`, `EmMemoriaPagamentoRepository`) sem alterar nenhuma linha dos serviços.

## 4.4 Outros padrões

| Padrão | Onde |
| --- | --- |
| **Service Layer** | Pacote `service`: um serviço por grupo de casos de uso, com as transações (`@Transactional`) definidas nessa camada |
| **Data Transfer Object (DTO)** | Pacote `dto`: as entidades não são expostas diretamente na API nem nas telas |
| **Data Mapper / ORM** | Hibernate (JPA) mapeia `Ticket` e `Pagamento` para as tabelas por anotações (`@Entity`, `@Table`, `@Column`, `@OneToOne`) |
| **Unit of Work** | O contexto de persistência do JPA (`EntityManager`) rastreia as entidades carregadas na transação e sincroniza as alterações com o banco (flush/commit) |
| **Identity Field** | `Ticket.codigo` e `Pagamento.id` guardam a chave primária no objeto |
| **Foreign Key Mapping** | `Pagamento.ticket` ↔ coluna `pagamento.ticket_codigo` |
| **Value Object** | `Periodo` |
| **Front Controller** | O `DispatcherServlet` do Spring recebe todas as requisições e as encaminha aos controllers |
| **Template View** | Views Thymeleaf |
| **Injeção de dependências** | Os controllers, serviços e repositórios recebem as dependências pelo construtor (Spring) |

# 5. Tratamento de exceções entre as camadas

As exceções do sistema formam uma hierarquia própria (pacote `excecao`):

```
EstacionamentoException (abstrata, RuntimeException)
 ├── RegraNegocioException         regra violada ou dado inválido
 ├── TicketNaoEncontradoException  código de ticket inexistente
 └── PersistenciaException         falha ao acessar o banco
```

- **Persistência:** os repositórios JPA capturam as exceções do JPA/Hibernate (`PersistenceException`) e as **encapsulam** em `PersistenciaException`. Assim, nenhuma camada acima conhece tipos do JPA.
- **Domínio e serviço:** lançam `RegraNegocioException` e `TicketNaoEncontradoException`.
- **Apresentação:**
  - na API, o `ApiExceptionHandler` (`@RestControllerAdvice`) converte cada exceção em uma resposta HTTP com JSON `{"erro": "..."}`: 422 para regra de negócio, 404 para ticket não encontrado, 400 para requisição inválida e 500 para falha de persistência;
  - nas telas, os controllers capturam a `EstacionamentoException` e mostram a mensagem para o usuário, sem página de erro.

# 6. Base de dados relacional

O banco é o **H2** (relacional), criado a cada execução pelo script `src/main/resources/schema.sql` e populado pelo script de carga `src/main/resources/data.sql`. A imagem em alta resolução está em `docs/diagramas/diagrama-banco.png`.

![Diagrama da base relacional](diagramas/diagrama-banco.png)

| Tabela | Entidade | Observações |
| --- | --- | --- |
| `ticket` | `Ticket` | PK `codigo`. `data_hora_saida` nula indica veículo no estacionamento; `saida_cortesia` indica saída sem pagamento (usada no relatório de cortesias) |
| `pagamento` | `Pagamento` | PK `id` (identity). FK `ticket_codigo` com restrição de unicidade: no máximo um pagamento por ticket. `CHECK` no valor (> 0) e na forma de pagamento |

Mapeamento objeto-relacional:

- `Ticket` 1 ↔ 0..1 `Pagamento`: `@OneToOne(mappedBy = "ticket")` no `Ticket` e `@OneToOne` + `@JoinColumn(name = "ticket_codigo")` no `Pagamento`;
- `FormaPagamento` é gravado como texto (`@Enumerated(EnumType.STRING)`);
- os valores monetários são `BigDecimal` ↔ `DECIMAL(10,2)`, sem erros de arredondamento nas somas do relatório.

**Script de carga:** traz o movimento de 01/10/2026 a 27/11/2026 (185 tickets, 130 pagamentos, com cortesias) e quatro veículos no estacionamento no momento em que a aplicação sobe, para demonstrar o caixa e as cancelas.

# 7. Como executar

Pré-requisitos: Java 17 ou 21 e Maven.

```
mvn spring-boot:run     # aplicação em http://localhost:8080
mvn test                # testes unitários e de integração
```

| Endereço | Conteúdo |
| --- | --- |
| `http://localhost:8080/` | Página inicial |
| `http://localhost:8080/caixa` | Caixa de cobrança |
| `http://localhost:8080/gerencial` | Módulo gerencial |
| `http://localhost:8080/cancelas` | Simulador das cancelas (serviço web) |
| `http://localhost:8080/h2-console` | Console do banco (JDBC URL `jdbc:h2:mem:estacionamento`, usuário `sa`, sem senha) |
