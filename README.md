# Sistema de Controle de Estacionamento

Trabalho Final da disciplina de **Programação de Software Aplicado — 2026/2**.

**Data de entrega e apresentação:** 30/11/2026.

## Como executar

Pré-requisitos: **Java 17+** e **Maven** (ou a IDE com suporte a Maven).

```bash
mvn spring-boot:run      # sobe a aplicação em http://localhost:8080
mvn test                 # roda os testes unitários e de integração
```

| Endereço | O que é |
| --- | --- |
| http://localhost:8080/ | Página inicial |
| http://localhost:8080/caixa | Tela do operador do caixa (consulta e pagamento) |
| http://localhost:8080/gerencial | Módulo gerencial: total recebido e tickets cortesia, por dia ou por mês |
| http://localhost:8080/cancelas | Simulador das cancelas (chama a API REST) |
| http://localhost:8080/h2-console | Console do banco (JDBC URL `jdbc:h2:mem:estacionamento`, usuário `sa`, sem senha) |

O banco H2 é criado em memória a cada execução pelos scripts `src/main/resources/schema.sql` (estrutura) e `src/main/resources/data.sql` (carga inicial). A carga traz o histórico de 01/10/2026 a 27/11/2026 e quatro veículos "no pátio", com horários relativos ao momento em que a aplicação sobe:

| Placa | Situação ao subir a aplicação |
| --- | --- |
| ABC1D23 | Entrou há 8 min: dentro da cortesia |
| BRA2E19 | Entrou há 40 min: deve R$ 15,00 |
| XYZ9A87 | Entrou há 2h30: deve R$ 24,00 |
| QWE4R56 | Entrou há 1h10 e já pagou: saída liberada |

> Para "zerar" a demonstração, basta reiniciar a aplicação.

## Documentação do projeto

- [`docs/Documentacao.pdf`](docs/Documentacao.pdf): documentação completa (arquitetura, padrões de projeto, exceções, banco). Fonte em [`docs/DOCUMENTACAO.md`](docs/DOCUMENTACAO.md).
- [`docs/diagramas/diagrama-classes.png`](docs/diagramas/diagrama-classes.png): diagrama de classes agrupado por pacotes.
- [`docs/diagramas/diagrama-banco.png`](docs/diagramas/diagrama-banco.png): diagrama da base relacional.
- Os arquivos `.dot` em `docs/diagramas` são as fontes dos diagramas (Graphviz: `dot -Tpng -Gdpi=170 arquivo.dot -o arquivo.png`).

## Serviço web das cancelas

**Cancela de entrada**: `POST /api/entrada`

```json
{ "placa": "ABC1D23" }
```

Resposta `201`: `{ "codigo": "K7M2Q9X4BC", "placa": "ABC1D23", "dataHoraEntrada": "2026-11-30T10:15:00" }`

**Cancela de saída**: `POST /api/saida/validar` (código **ou** placa)

```json
{ "codigoTicket": "K7M2Q9X4BC" }
```

Resposta `200`: `{ "liberada": true, "mensagem": "...", "cortesia": true, "pago": false, "valorDevido": 0.00, ... }`.
Quando `liberada` é `true`, a saída fica registrada e o ticket não pode ser usado de novo.

Erros retornam JSON `{ "erro": "mensagem" }` com status `422` (regra de negócio), `404` (ticket inexistente) ou `400` (requisição inválida).

## Arquitetura e padrões

```
br.com.estacionamento
├── controller
│   ├── api        REST das cancelas (EntradaController, SaidaController, ApiExceptionHandler)
│   └── web        MVC das telas (CaixaController, GerencialController, HomeController) + templates Thymeleaf
├── service        casos de uso (TicketService, PagamentoService, SaidaService, RelatorioService)
├── dominio        Domain Model (Ticket, Pagamento, FormaPagamento, Periodo)
├── persistencia   Repository (interfaces + implementações JPA)
├── dto            objetos de entrada/saída das telas e da API
└── excecao        exceções do sistema (RegraNegocio, TicketNaoEncontrado, Persistencia)
```

- **MVC**: controllers `@Controller` + model + views Thymeleaf (SSR) nas telas; `@RestController` nas cancelas.
- **Domain Model**: as regras ficam nas entidades. `Ticket` calcula o valor, verifica a cortesia, registra o pagamento (criando o `Pagamento`) e registra a saída.
- **Repository**: os serviços dependem de `TicketRepository`/`PagamentoRepository`; a implementação usa JPA/Hibernate (`JpaTicketRepository`, `JpaPagamentoRepository`). Nos testes unitários são usadas implementações em memória.
- **ORM**: JPA/Hibernate com mapeamento por anotações; banco relacional H2.
- **Exceções**: a persistência encapsula erros de JPA em `PersistenciaException`; domínio e serviços lançam `RegraNegocioException`/`TicketNaoEncontradoException`; os controllers convertem tudo em respostas HTTP ou mensagens na tela.

## Módulo gerencial

Tela `/gerencial`, com filtro **por dia** ou **por mês**:

- **Total recebido**: soma dos pagamentos de estadia feitos no período (pela data/hora do pagamento).
- **Tickets cortesia**: tickets que saíram dentro dos 15 minutos sem pagar (pela data/hora da saída na cancela).
- Também mostra a quantidade de pagamentos, o valor médio e o detalhamento por hora (filtro por dia) ou por dia (filtro por mês).

Os totais são calculados no banco com `SUM`/`COUNT` (JPQL nos repositórios). O período é um objeto do domínio (`Periodo`) com início inclusivo e fim exclusivo: um pagamento às 23:59:59 conta no dia; um à 00:00:00 já conta no dia seguinte.

Para a apresentação, a carga tem movimento em outubro e novembro de 2026. Exemplos: outubro de 2026 = R$ 1.569,00 em 68 pagamentos e 28 cortesias; 17/10/2026 = R$ 72,00 e 3 cortesias.

## Regras de cobrança implementadas

A permanência é medida com precisão de segundos:

| Permanência | Valor |
| --- | --- |
| até 15 min (inclusive) | cortesia (R$ 0,00) |
| até 1 h (inclusive) | R$ 15,00 |
| acima de 1 h | R$ 15,00 + R$ 4,50 por hora extra ou fração |

Exemplos: 1h00m01s = R$ 19,50 · 2h00 = R$ 19,50 · 2h01 = R$ 24,00.

Um ticket em aberto por placa: a entrada é recusada se a placa já tem ticket sem saída registrada.

## Objetivo

Desenvolver um sistema web orientado a objetos para o controle de um estacionamento pago de centros comerciais, com funcionamento baseado em cancelas.

O projeto busca consolidar conceitos de sistemas cliente-servidor, serviços web, orientação a objetos e arquitetura multicamada.

## Funcionalidades exigidas

### Cancela de entrada

- Emitir um ticket de estacionamento contendo:
  - Código único, passível de conversão em código de barras ou QR Code.
  - Placa do automóvel.
  - Data e horário de entrada.

### Cancela de saída

- Receber o código do ticket ou a placa do veículo.
- Verificar se o ticket está liberado.
- Autorizar a abertura da cancela quando a saída estiver permitida.

### Caixa de cobrança

Disponibilizar uma interface gráfica para:

- Consultar o valor devido pelo ticket.
- Liberar o ticket após o recebimento do pagamento.

#### Regras de cobrança

| Tempo de permanência | Regra |
| --- | --- |
| Até 15 minutos, inclusive | Cortesia: saída liberada sem pagamento |
| Acima de 15 minutos e até 1 hora, inclusive | Valor fixo de R$ 15,00 |
| Acima de 1 hora | R$ 15,00 acrescidos de R$ 4,50 por hora extra ou fração |

A cortesia deve ser verificada no momento da utilização do ticket na cancela de saída.

### Módulo gerencial

Disponibilizar uma interface gráfica para consultar:

- Valor total recebido pelos pagamentos de estadia.
- Número de tickets utilizados como cortesia.

Ambas as consultas devem permitir filtros por **dia** e por **mês**.

## Serviço web

As funções de negócio utilizadas pelas cancelas devem ser disponibilizadas por meio de endpoints de um serviço web, incluindo:

- Emissão de tickets.
- Validação de tickets para saída.

A implementação das demais funcionalidades fica a critério do grupo.

## Requisitos técnicos

- Arquitetura com separação de responsabilidades.
- Aplicação dos padrões:
  - **MVC** na camada de apresentação, com CSR ou SSR.
  - **Domain Model** na camada de domínio.
  - **Repository** na camada de persistência.
- Persistência em banco de dados relacional.
- Uso de mapeador objeto-relacional (ORM).
- Tratamento e encapsulamento adequados de exceções entre as camadas.
- Modelagem orientada a objetos, com encapsulamento e relações adequadas entre as classes.
- Banco de dados previamente populado para a apresentação.
- Script de carga dos dados entregue com o código-fonte.

Outros padrões de projeto podem ser utilizados conforme a necessidade da aplicação.

## Documentação obrigatória

### Diagrama de classes

- Classes agrupadas em pacotes conforme a arquitetura do sistema.
- Documentação textual indicando onde os padrões de projeto foram aplicados.

### Diagrama do banco de dados

- Representação da estrutura relacional utilizada pelo sistema.

Os diagramas devem ser entregues como imagens legíveis, com resolução suficiente. Não serão aceitos apenas os arquivos originais das ferramentas de modelagem.

## Desenvolvimento e apresentação

- Trabalho individual ou em grupo de até **3 alunos**.
- Apresentação realizada no laboratório.
- Todos os integrantes devem estar presentes e aptos a responder às perguntas.
- O código apresentado deve ser o mesmo entregue ao professor.
- A configuração da máquina, do ambiente e do banco de dados é responsabilidade do grupo.
- O sistema deve estar pronto para execução no dia da apresentação.

## Critérios de avaliação

Serão considerados:

- Atendimento às funcionalidades e aos requisitos do enunciado.
- Modelagem e implementação orientadas a objetos.
- Separação de responsabilidades e arquitetura multicamada.
- Aplicação dos padrões de projeto exigidos.
- Funcionamento correto do sistema.
- Conhecimento dos integrantes sobre a solução.

### Penalidades previstas

- Sistema que não possa ser executado ou apresentado: **nota zero**.
- Erros de sintaxe ou compilação: **nota zero**.
- Erros de semântica: redução da nota.
- Mensagens de erro durante a execução, mesmo sem interromper a aplicação: descontos na nota.
- Ausência ou respostas insatisfatórias de integrantes: descontos na nota.
- Trabalhos copiados: **nota zero para todos os envolvidos**.

## Entrega

Enviar pelo **Moodle**, até **30/11/2026**, um único arquivo `.zip` contendo:

- Código-fonte.
- Arquivos necessários à execução.
- Scripts do banco de dados, incluindo a carga inicial.
- Documentação textual.
- Diagrama de classes em imagem.
- Diagrama do banco de dados em imagem.

Não serão aceitas entregas por e-mail ou fora do prazo.
