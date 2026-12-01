import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String A_APURAR = "A apurar";

    public static void main(String[] args) {
        Scanner entrada = new Scanner(System.in);
        List<Conferencia> conferencias = new ArrayList<>();

        System.out.println("=== CONFERE ===");
        System.out.print("Número da nota fiscal ou do pedido (Enter para deixar em branco): ");
        String referencia = entrada.hasNextLine() ? entrada.nextLine().strip() : "";

        do {
            String produto = lerProduto(entrada);
            if (produto == null) {
                break;
            }

            int quantidadeEsperada = lerQuantidade(entrada, "Quantidade esperada: ");
            if (quantidadeEsperada < 0) {
                break;
            }

            int quantidadeRecebida = lerQuantidade(entrada, "Quantidade recebida: ");
            if (quantidadeRecebida < 0) {
                break;
            }

            String justificativa = "";
            if (quantidadeEsperada != quantidadeRecebida) {
                justificativa = lerJustificativa(entrada);
            }
            Conferencia conferencia = new Conferencia(
                    produto, quantidadeEsperada, quantidadeRecebida, justificativa);
            conferencias.add(conferencia);

            System.out.println();
            System.out.println("Produto: " + produto);
            System.out.println("Quantidade esperada: " + quantidadeEsperada);
            System.out.println("Quantidade recebida: " + quantidadeRecebida);
            System.out.println("Diferença: " + conferencia.diferenca());
            System.out.println("Resultado: " + conferencia.resultado());

        } while (lerConfirmacao(entrada, "Deseja conferir outro produto? (s/n): "));

        if (!conferencias.isEmpty()) {
            Resumo resumo = calcularResumo(conferencias);
            exibirResumo(referencia, conferencias, resumo);
            if (lerConfirmacao(entrada, "Deseja exportar o resumo para CSV? (s/n): ")) {
                try {
                    Path arquivo = exportarCsv(referencia, conferencias, resumo.status());
                    System.out.println("CSV salvo em: " + arquivo);
                } catch (IOException erro) {
                    System.out.println("Não foi possível salvar o CSV: " + erro.getMessage());
                }
            }
            System.out.println("Programa encerrado.");
        }
        entrada.close();
    }

    private static String lerProduto(Scanner entrada) {
        while (true) {
            System.out.print("Nome do produto: ");
            if (!entrada.hasNextLine()) {
                return null;
            }
            String produto = entrada.nextLine().trim();
            if (!produto.isEmpty()) {
                return produto;
            }
            System.out.println("Informe o nome do produto.");
        }
    }

    static Resumo calcularResumo(List<Conferencia> conferencias) {
        int corretos = 0;
        int faltas = 0;
        int sobras = 0;
        int aApurar = 0;

        for (Conferencia conferencia : conferencias) {
            switch (conferencia.situacao()) {
                case CORRETO -> corretos++;
                case FALTA -> faltas++;
                case SOBRA -> sobras++;
            }
            if (conferencia.pendenteDeApuracao()) {
                aApurar++;
            }
        }

        return new Resumo(corretos, faltas, sobras, aApurar);
    }

    private static void exibirResumo(String referencia, List<Conferencia> conferencias, Resumo resumo) {
        System.out.println();
        System.out.println("=== RESUMO DA CONFERÊNCIA ===");
        if (!referencia.isEmpty()) {
            System.out.println("Nota fiscal ou pedido: " + referencia);
        }
        System.out.println("Status da conferência: " + resumo.status());
        System.out.println("Total de itens conferidos: " + conferencias.size());
        System.out.println("Corretos: " + resumo.corretos());
        System.out.println("Com falta: " + resumo.faltas());
        System.out.println("Com sobra: " + resumo.sobras());
        System.out.println("Divergências a apurar: " + resumo.aApurar());
        for (Conferencia conferencia : conferencias) {
            System.out.println(conferencia.produto()
                    + " | Esperada: " + conferencia.quantidadeEsperada()
                    + " | Recebida: " + conferencia.quantidadeRecebida()
                    + " | " + conferencia.resultado());
            if (!conferencia.justificativa().isEmpty()) {
                System.out.println("  Justificativa: " + conferencia.justificativa());
            }
        }
    }

    private static Path exportarCsv(String referencia, List<Conferencia> conferencias, String status)
            throws IOException {
        Path arquivo = Files.createTempFile(Path.of(".").toAbsolutePath().normalize(),
                "conferencia-", ".csv");

        try (BufferedWriter csv = Files.newBufferedWriter(arquivo, StandardCharsets.UTF_8)) {
            // O BOM ajuda o Excel a identificar a codificação UTF-8.
            csv.write('\uFEFF');
            csv.write("Produto;Quantidade esperada;Quantidade recebida;Diferença;Resultado;Justificativa;"
                    + "Nota fiscal ou pedido;Status da conferência\r\n");
            String referenciaCsv = campoCsv(referencia);
            String statusCsv = campoCsv(status);
            for (Conferencia conferencia : conferencias) {
                csv.write(String.join(";",
                        campoCsv(conferencia.produto()),
                        Integer.toString(conferencia.quantidadeEsperada()),
                        Integer.toString(conferencia.quantidadeRecebida()),
                        Integer.toString(conferencia.diferenca()),
                        campoCsv(conferencia.resultado()),
                        campoCsv(conferencia.justificativa()),
                        referenciaCsv,
                        statusCsv));
                csv.write("\r\n");
            }
        } catch (IOException erro) {
            try {
                Files.deleteIfExists(arquivo);
            } catch (IOException falhaNaLimpeza) {
                erro.addSuppressed(falhaNaLimpeza);
            }
            throw erro;
        }

        return arquivo;
    }

    private static String campoCsv(String texto) {
        // Mantém texto digitado como texto ao abrir a planilha.
        String inicio = texto.stripLeading();
        if (!inicio.isEmpty() && "=+-@".indexOf(inicio.charAt(0)) >= 0) {
            texto = "'" + texto;
        }
        return "\"" + texto.replace("\"", "\"\"") + "\"";
    }

    private static String lerJustificativa(Scanner entrada) {
        System.out.print("Justificativa da divergência (Enter para registrar A apurar): ");
        String justificativa = entrada.hasNextLine() ? entrada.nextLine().strip() : "";
        return justificativa.isEmpty() ? A_APURAR : justificativa;
    }

    private static boolean lerConfirmacao(Scanner entrada, String pergunta) {
        while (true) {
            System.out.print(pergunta);
            if (!entrada.hasNextLine()) {
                return false;
            }

            String resposta = entrada.nextLine().trim();
            if (resposta.equalsIgnoreCase("s")) {
                System.out.println();
                return true;
            }
            if (resposta.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Opção inválida. Digite s para continuar ou n para sair.");
        }
    }

    private static int lerQuantidade(Scanner entrada, String mensagem) {
        while (true) {
            System.out.print(mensagem);
            // -1 sinaliza o fim da entrada; nunca é uma quantidade válida.
            if (!entrada.hasNextLine()) {
                return -1;
            }

            String texto = entrada.nextLine().trim();
            try {
                int quantidade = Integer.parseInt(texto);
                if (quantidade >= 0) {
                    return quantidade;
                }
            } catch (NumberFormatException erro) {
                // Letras, decimais e números fora do limite de int são inválidos.
            }
            System.out.println("Informe um número inteiro entre 0 e 2147483647.");
        }
    }

    record Resumo(int corretos, int faltas, int sobras, int aApurar) {
        String status() {
            return aApurar > 0 ? "Concluída com pendências" : "Concluída";
        }
    }

    enum Situacao {
        CORRETO, FALTA, SOBRA
    }

    record Conferencia(
            String produto, int quantidadeEsperada, int quantidadeRecebida, String justificativa) {
        int diferenca() {
            return quantidadeRecebida - quantidadeEsperada;
        }

        Situacao situacao() {
            int diferenca = diferenca();
            if (diferenca < 0) {
                return Situacao.FALTA;
            }
            if (diferenca > 0) {
                return Situacao.SOBRA;
            }
            return Situacao.CORRETO;
        }

        boolean pendenteDeApuracao() {
            return situacao() != Situacao.CORRETO && A_APURAR.equalsIgnoreCase(justificativa);
        }

        String resultado() {
            int diferenca = diferenca();
            return switch (situacao()) {
                case FALTA -> diferenca == -1 ? "falta 1 unidade." : "faltam " + (-diferenca) + " unidades.";
                case SOBRA -> diferenca == 1 ? "sobra 1 unidade." : "sobram " + diferenca + " unidades.";
                case CORRETO -> "quantidade correta.";
            };
        }
    }
}
