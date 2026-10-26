# Sistema de Controle de Estacionamento

Trabalho Final da disciplina de **Programação de Software Aplicado — 2026/2**.

**Data de entrega e apresentação:** 30/11/2026.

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
