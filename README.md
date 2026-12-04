# Confere

**Conferência de mercadorias com Java.**

O Confere é um projeto de estudo que compara a quantidade recebida de um produto com a quantidade esperada e identifica faltas, sobras ou recebimentos corretos.

A ideia nasce da experiência de Jefferson Andrade Coelho em produção, conferência e logística. O objetivo é transformar uma situação dessa rotina em um programa simples, desenvolvido em etapas para praticar e compreender os fundamentos de Java.

## Estado atual

Versão executada no IntelliJ IDEA. O programa recebe pelo teclado o nome de um produto e as quantidades esperada e recebida, utilizando `Scanner`.

- Recebe pelo teclado e exibe o produto e as quantidades esperada e recebida.
- Calcula a diferença entre as quantidades.
- Informa quantas unidades faltam ou sobram.
- Solicita uma justificativa quando há falta ou sobra e registra `A apurar` se o campo ficar em branco.
- Indica quando a quantidade recebida está correta.
- Impede nome de produto vazio ou composto apenas por espaços.
- Aceita somente quantidades inteiras entre 0 e 2147483647.
- Solicita novamente apenas o campo inválido, sem encerrar com erro.
- Permite conferir outro produto sem reiniciar o programa, com a opção `s/n`.
- Registra opcionalmente o número da nota fiscal ou do pedido para toda a sessão.
- Exibe os itens na ordem da conferência e conta os corretos, as faltas, as sobras e as divergências a apurar.
- Indica se a conferência foi concluída ou concluída com pendências no resumo e no CSV.
- Permite exportar o resumo da sessão para um arquivo CSV.

## Exemplo de execução

```text
=== CONFERE ===
Número da nota fiscal ou do pedido (Enter para deixar em branco): NF-123
Nome do produto: Fertilizante A
Quantidade esperada: 50
Quantidade recebida: 48
Justificativa da divergência (Enter para registrar A apurar): Entrega parcial do fornecedor.

Produto: Fertilizante A
Quantidade esperada: 50
Quantidade recebida: 48
Diferença: -2
Resultado: faltam 2 unidades.
Outro produto (s), revisar item (r) ou encerrar (n)? n

=== RESUMO DA CONFERÊNCIA ===
Nota fiscal ou pedido: NF-123
Status da conferência: Concluída
Total de itens conferidos: 1
Corretos: 0
Com falta: 1
Com sobra: 0
Divergências a apurar: 0
Fertilizante A | Esperada: 50 | Recebida: 48 | faltam 2 unidades.
  Justificativa: Entrega parcial do fornecedor.
Total de unidades esperadas: 50
Total de unidades recebidas: 48
Conferência salva no histórico: .../historico/conferencia-....csv
Deseja exportar o resumo para CSV? (s/n): n
Programa encerrado.
```

## Regra de comparação

```java
int diferenca = quantidadeRecebida - quantidadeEsperada;
```

| Diferença | Significado | Exemplo |
| --- | --- | --- |
| Menor que zero | Falta de mercadoria | 48 recebidas − 50 esperadas = −2 |
| Igual a zero | Quantidade correta | 50 recebidas − 50 esperadas = 0 |
| Maior que zero | Sobra de mercadoria | 53 recebidas − 50 esperadas = 3 |

O programa classifica a diferença como `FALTA`, `SOBRA` ou `CORRETO` e usa essa situação no resumo e na mensagem de cada item.

## Tecnologias e conceitos

- Java 21.
- IntelliJ IDEA.
- Git para versionamento.
- Variáveis `String` e `int`, subtração, comparações e condições.
- Entrada pelo teclado com `Scanner` e saída no console.
- Repetição com `while` e `do/while`, métodos `lerQuantidade` e `lerOpcao` e conversão com `Integer.parseInt`.
- Tratamento de entrada inválida com `try/catch` e `NumberFormatException`.
- `ArrayList` para guardar os itens da sessão e um `record` para reunir o nome, as quantidades e a justificativa de cada item.

Não há bibliotecas externas. Esta versão não precisa de Docker, Spring Boot ou banco de dados.

## Como executar no terminal

Abra um terminal na pasta do projeto e inicie uma sessão com o JDK 21:

```sh
java src/Main.java
```

## Como executar no IntelliJ IDEA

**Requisito:** JDK 21 instalado.

1. Abra o IntelliJ IDEA e selecione **File → Open**.
2. Selecione a pasta `Confere`, que contém este README e a pasta `src`.
3. Confira em **File → Project Structure → Project** se o SDK é o JDK 21.
4. Abra [`src/Main.java`](src/Main.java).
5. Clique no triângulo verde ao lado do método `main` e selecione **Run**. Também é possível executar a configuração `Confere`.
6. Na janela **Run**, informe o número da nota fiscal ou do pedido, ou pressione Enter para deixar a referência em branco. Em seguida, informe o nome do produto e as quantidades, pressionando Enter após cada campo.
7. Se houver divergência, digite a justificativa ou pressione Enter para registrar `A apurar`.
8. Após o resultado, digite `s` para conferir outro produto, `r` para revisar um item ou `n` para encerrar e ver o resumo. Letras maiúsculas e espaços nas extremidades também são aceitos; outras respostas fazem o programa repetir a pergunta.
9. Ao responder `n` à pergunta sobre outro produto, o programa encerra a conferência e salva o CSV em `historico/`. No resumo, digite `s` para gerar também uma cópia na pasta de execução ou `n` para sair.

### Exportar o resumo para o Excel

Ao confirmar a exportação, o programa exibe o caminho do arquivo `conferencia-*.csv` na pasta de execução. Cada exportação cria um arquivo com nome único.

O CSV inclui uma linha por item, na ordem da conferência, com produto, quantidade esperada, quantidade recebida, diferença, resultado, justificativa, referência da nota fiscal ou do pedido e status da conferência. O status é o mesmo em todas as linhas da sessão. Para manter zeros à esquerda na referência no Excel, importe essa coluna como texto. O arquivo usa UTF-8 com BOM e ponto e vírgula. Se o Excel mostrar tudo em uma única coluna, importe o arquivo pela opção **Dados → De Texto/CSV** e selecione **ponto e vírgula** como delimitador.

### Revisar uma contagem

Após registrar um produto, digite `r`. A lista numera os itens na ordem de entrada, inclusive quando dois produtos têm o mesmo nome. Selecione o número do item e informe a quantidade recebida após a recontagem. Digite `0` na seleção para voltar.

Por exemplo, se eram esperadas 12 caixas e você digitou 10, escolha o item e informe 12. Ele passa a constar como correto. O resumo e os dois CSVs usam a contagem revisada. Se a quantidade mudar e ainda houver divergência, digite uma nova justificativa ou pressione Enter para registrar `A apurar`. Se apenas a justificativa precisar de revisão, repita a quantidade e digite o novo motivo.

O resumo apresenta o total de unidades esperadas e recebidas. As contagens de itens com falta e com sobra continuam separadas, mesmo quando os totais de unidades coincidem.

### Consultar o histórico

Na pasta do projeto, execute com o JDK 21:

```text
java src/Main.java --historico
```

O console lista os caminhos dos relatórios mais recentes primeiro. Abra o CSV desejado no Excel para consultar os itens, a nota ou pedido, as justificativas e o status. Use a mesma pasta de execução nas consultas. Os CSVs exportados por versões anteriores continuam disponíveis na pasta onde foram salvos.

Uma sessão encerrada com `n` é arquivada mesmo quando há pendências. Se a entrada for interrompida, o console apresenta os itens completos com o status **Interrompida**, sem arquivar a sessão. Se a gravação do histórico falhar, o console informa o erro e ainda oferece a cópia na pasta de execução.

### Experimentar outros resultados

Digite `s` após cada resultado e informe um novo produto e suas quantidades para experimentar:

| Quantidade esperada | Quantidade recebida | Resultado esperado |
| --- | --- | --- |
| 50 | 48 | Faltam 2 unidades |
| 50 | 50 | Quantidade correta |
| 50 | 53 | Sobram 3 unidades |

As quantidades devem ser números inteiros entre 0 e 2147483647, inclusive. Zero é permitido. Números negativos, letras, decimais, campos vazios e números acima desse limite são recusados; o programa pede novamente o mesmo campo. O nome do produto também não pode ficar vazio. Espaços no início e no fim dos campos são removidos.

Por exemplo, ao digitar `-2` ou `abc` em uma quantidade, aparece a mensagem `Informe um número inteiro entre 0 e 2147483647.`. Digite um valor válido para continuar. A conferência só é calculada depois que todos os campos forem aceitos. Se a entrada terminar durante a digitação das quantidades, o item em andamento fica fora do resumo. Se já houver itens completos, o programa os exibe com o status `Interrompida`.

O status é **Concluída com pendências** quando pelo menos um item fica `A apurar`. Quando todos os itens estão corretos ou as divergências estão justificadas, o status é **Concluída**.

O resumo mostra o total de itens, quantos estão corretos, quantos têm falta ou sobra e quantas divergências ficaram com a justificativa `A apurar`. Cada item aparece com nome, quantidades e resultado. A justificativa aparece logo abaixo do item com divergência. Produtos com o mesmo nome aparecem separadamente. Se a entrada terminar antes de todas as quantidades serem aceitas, o resumo inclui apenas os itens já concluídos. Se terminar ao solicitar a justificativa, o item é registrado com `A apurar`. A lista é mantida em memória durante a execução.

## Testes automatizados

Na pasta do projeto, execute com o JDK 21:

```text
javac -encoding UTF-8 -d out src/Main.java tests/ConferenciaTest.java
java -cp out ConferenciaTest
```

Os testes verificam diferença, situação e mensagem para falta, sobra e quantidade correta, incluindo zero, singular e divergências pendentes de apuração. Também verificam os contadores e o status da sessão com e sem pendências.

## Estrutura principal

| Arquivo | Responsabilidade |
| --- | --- |
| `src/Main.java` | Entrada pelo teclado, cálculo, resumo da sessão e exportação em CSV |
| `tests/ConferenciaTest.java` | Testes automatizados da regra de conferência |
| `README.md` | Objetivo, funcionamento e instruções de execução |
| `Confere.iml` e `.idea/` | Configuração do projeto e da execução no IntelliJ |
| `.gitignore` | Exclusão de arquivos compilados e configurações locais do versionamento |

## Etapas concluídas

- [x] Receber o nome do produto e as quantidades pelo teclado com `Scanner`.
- [x] Validar os dados informados.
- [x] Permitir realizar uma nova conferência sem reiniciar o programa.
- [x] Conferir vários itens na mesma sessão e exibir um resumo ao encerrar.
- [x] Registrar justificativas para divergências.
- [x] Exportar o resumo da sessão para CSV.
- [x] Controlar o encerramento da conferência.
- [x] Arquivar as conferências encerradas e consultar o histórico pelo terminal.

## Autor e aprendizado

**Jefferson Andrade Coelho** — estudante de Análise e Desenvolvimento de Sistemas, em transição para desenvolvimento Java.

O foco do projeto é estudar cada parte do código, compreender as regras e ganhar autonomia nas próximas implementações.
