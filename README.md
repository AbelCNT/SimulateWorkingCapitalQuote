# Cotação PJ

API em Java 21 e Spring Boot para simular o custo de capital de giro e antecipação de recebíveis. Projeto autoral para o desafio de Padrões de Projeto da DIO. Os dados, as taxas e as regras são fictícios. O cálculo aplica uma taxa única sobre o valor solicitado.

## Executar localmente

Instale o JDK 21 e o Maven 3.6.3 ou superior. Abra o terminal na pasta `SimulateWorkingCapitalQuote` e execute:

```shell
mvn spring-boot:run
```

A API usa a porta 8080. O Maven baixa as dependências na primeira execução. A aplicação roda localmente, sem banco de dados ou serviços de nuvem.

## Demonstrar no Insomnia

1. Com a aplicação rodando, abra o Insomnia e escolha **Import > File**.
2. Selecione [Cotacao_PJ_Insomnia.json](Cotacao_PJ_Insomnia.json). A coleção usa o formato Postman 2.1, que o Insomnia importa.
3. Abra **Capital de giro — aprovada** e clique em **Send**.

O Insomnia envia um `POST` para `http://127.0.0.1:8080/api/cotacoes` com o cabeçalho `Content-Type: application/json` e este corpo:

```json
{
  "produto": "CAPITAL_GIRO",
  "valor": 10000,
  "mesesDeAtividade": 24,
  "inadimplente": false
}
```

| Requisição da coleção | Resultado esperado |
| --- | --- |
| Capital de giro — aprovada | HTTP 200, taxa de 2,10%, custo de R$ 210,00 e total de R$ 10.210,00 |
| Antecipação de recebíveis — aprovada | HTTP 200, taxa de 1,45%, custo de R$ 290,00 e total de R$ 20.290,00 |
| Inadimplência — recusada | HTTP 200, status `RECUSADA` e motivo `INADIMPLENCIA`. A cadeia registra só a primeira regra. |
| Valor zero — HTTP 400 | Erro de validação da entrada |

O endpoint recebe JSON pelo `POST` e também aceita a versão `GET` para [simular pelo navegador](http://127.0.0.1:8080/api/cotacoes?produto=CAPITAL_GIRO&valor=10000&mesesDeAtividade=24&inadimplente=false). A simulação não persiste dados.

## Onde entram os padrões

| Componente | Papel no projeto |
| --- | --- |
| [CotacaoController](src/main/java/br/com/cotacaopj/CotacaoController.java) | Recebe a requisição HTTP, aciona a validação do DTO e chama a fachada. |
| [CotacaoFacade](src/main/java/br/com/cotacaopj/CotacaoFacade.java) | **Facade.** Expõe `simular` e coordena elegibilidade, escolha da política e cálculo do total. |
| [RegraElegibilidade](src/main/java/br/com/cotacaopj/RegraElegibilidade.java) | **Chain of Responsibility.** Cada regra pode recusar a cotação ou delegar à próxima. |
| [PoliticaPreco](src/main/java/br/com/cotacaopj/PoliticaPreco.java) | **Strategy.** `PrecoCapitalGiro` e `PrecoAntecipacao` implementam o mesmo contrato com taxas específicas. |

```mermaid
flowchart TD
    I[Insomnia] -->|POST com JSON| C[CotacaoController]
    C --> F[CotacaoFacade]
    F --> R[Cadeia de elegibilidade]
    R -->|Aprovada| P[Política de preço do produto]
    R -->|Recusada| S[Motivo da recusa]
```

A cadeia verifica inadimplência, mínimo de seis meses de atividade e limite de R$ 100.000,00, nessa ordem. Capital de giro tem taxa de 2,50%, reduzida a 2,10% a partir de 24 meses de atividade. Antecipação tem taxa de 1,75%, reduzida a 1,45% a partir de R$ 20.000,00. O custo é arredondado para centavos com `BigDecimal` e `HALF_UP`.

- [Desafio da DIO](https://github.com/digitalinnovationone/lab-padroes-projeto-spring)
- [Requisitos do Spring Boot](https://docs.spring.io/spring-boot/3.5/system-requirements.html)
- [Importação de coleções no Insomnia](https://developer.konghq.com/insomnia/import-export/)
