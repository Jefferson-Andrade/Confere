import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.UUID;
import java.util.stream.Stream;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final String A_APURAR = "A apurar";

    public static void main(String[] args) {
        Path historico = Path.of("historico");
        if (args.length > 0 && args[0].equals("--historico")) {
            mostrarHistorico(historico);
            return;
        }
        Scanner entrada = new Scanner(System.in);
        List<Conferencia> conferencias = new ArrayList<>();

        System.out.println("=== CONFERE ===");
        System.out.print("Número da nota fiscal ou do pedido (Enter para deixar em branco): ");
        String referencia = entrada.hasNextLine() ? entrada.nextLine().strip() : "";

        boolean encerrada = false;
        while (true) {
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

            String resposta;
            do {
                resposta = lerOpcao(entrada,
                        "Outro produto (s), revisar item (r) ou encerrar (n)? ", "srn");
                if (resposta.equals("r")) {
                    revisarItem(entrada, conferencias);
                }
            } while (resposta.equals("r"));
            if (!resposta.equals("s")) {
                encerrada = resposta.equals("n");
                break;
            }
        }

        if (!conferencias.isEmpty()) {
            Resumo resumo = calcularResumo(conferencias);
            String status = encerrada ? resumo.status() : "Interrompida";
            exibirResumo(referencia, conferencias, resumo, status);
            if (encerrada) {
                try {
                    Files.createDirectories(historico);
                    Path arquivo = exportarCsv(historico, referencia, conferencias, status);
                    System.out.println("Conferência salva no histórico: " + arquivo);
                } catch (IOException erro) {
                    System.out.println("Falha ao salvar no histórico: " + erro.getMessage());
                }
            }
            if (encerrada && lerOpcao(entrada, "Deseja exportar o resumo para CSV? (s/n): ", "sn").equals("s")) {
                try {
                    Path arquivo = exportarCsv(Path.of("."), referencia, conferencias, status);
                    System.out.println("CSV salvo em: " + arquivo);
                } catch (IOException erro) {
                    System.out.println("Não foi possível salvar o CSV: " + erro.getMessage());
                }
            }
            System.out.println("Programa encerrado.");
        }
        entrada.close();
    }

    private static void revisarItem(Scanner entrada, List<Conferencia> conferencias) {
        for (int i = 0; i < conferencias.size(); i++) {
            Conferencia item = conferencias.get(i);
            System.out.printf("%d. %s | Esperada: %d | Recebida: %d%n",
                    i + 1, item.produto(), item.quantidadeEsperada(), item.quantidadeRecebida());
        }
        int numero = lerQuantidade(entrada, "Número do item para revisar (0 para voltar): ");
        while (numero > conferencias.size()) {
            System.out.println("Escolha um dos itens da lista.");
            numero = lerQuantidade(entrada, "Número do item (0 para voltar): ");
        }
        if (numero <= 0) {
            return;
        }

        Conferencia anterior = conferencias.get(numero - 1);
        int recebida = lerQuantidade(entrada, "Quantidade recebida após a recontagem: ");
        if (recebida < 0) {
            return;
        }
        String justificativa = "";
        if (recebida != anterior.quantidadeEsperada()) {
            boolean mesmaQuantidade = recebida == anterior.quantidadeRecebida();
            System.out.print(mesmaQuantidade
                    ? "Justificativa (Enter para manter a anterior): "
                    : "Justificativa da nova divergência (Enter para registrar A apurar): ");
            if (!entrada.hasNextLine()) {
                return;
            }
            justificativa = entrada.nextLine().strip();
            if (justificativa.isEmpty()) {
                justificativa = mesmaQuantidade ? anterior.justificativa() : A_APURAR;
            }
        }
        Conferencia revisado = new Conferencia(anterior.produto(), anterior.quantidadeEsperada(),
                recebida, justificativa);
        conferencias.set(numero - 1, revisado);
        System.out.println("Item revisado: " + revisado.produto() + " | " + revisado.resultado());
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

    private static void exibirResumo(String referencia, List<Conferencia> conferencias, Resumo resumo, String status) {
        System.out.println();
        System.out.println("=== RESUMO DA CONFERÊNCIA ===");
        if (!referencia.isEmpty()) {
            System.out.println("Nota fiscal ou pedido: " + referencia);
        }
        System.out.println("Status da conferência: " + status);
        System.out.println("Total de itens conferidos: " + conferencias.size());
        System.out.println("Corretos: " + resumo.corretos());
        System.out.println("Com falta: " + resumo.faltas());
        System.out.println("Com sobra: " + resumo.sobras());
        System.out.println("Divergências a apurar: " + resumo.aApurar());
        long unidadesEsperadas = 0;
        long unidadesRecebidas = 0;
        for (Conferencia conferencia : conferencias) {
            unidadesEsperadas += conferencia.quantidadeEsperada();
            unidadesRecebidas += conferencia.quantidadeRecebida();
            System.out.println(conferencia.produto()
                    + " | Esperada: " + conferencia.quantidadeEsperada()
                    + " | Recebida: " + conferencia.quantidadeRecebida()
                    + " | " + conferencia.resultado());
            if (!conferencia.justificativa().isEmpty()) {
                System.out.println("  Justificativa: " + conferencia.justificativa());
            }
        }
        System.out.println("Total de unidades esperadas: " + unidadesEsperadas);
        System.out.println("Total de unidades recebidas: " + unidadesRecebidas);
    }

    private static Path exportarCsv(Path pasta, String referencia, List<Conferencia> conferencias, String status)
            throws IOException {
        String data = LocalDateTime.now().format(DateTimeFormatter.ofPattern("uuuu-MM-dd_HH-mm-ss"));
        Path destino = pasta.toAbsolutePath().normalize().resolve(
                "conferencia-" + data + "-" + UUID.randomUUID() + ".csv");
        Path arquivo = Files.createTempFile(pasta, "confere-", ".tmp");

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

        try {
            return Files.move(arquivo, destino);
        } finally {
            Files.deleteIfExists(arquivo);
        }
    }

    private static void mostrarHistorico(Path pasta) {
        System.out.println("=== HISTÓRICO DE CONFERÊNCIAS ===");
        try (Stream<Path> arquivos = Files.list(pasta)) {
            List<Path> sessoes = arquivos.filter(Files::isRegularFile)
                    .filter(p -> p.getFileName().toString().startsWith("conferencia-"))
                    .filter(p -> p.getFileName().toString().endsWith(".csv"))
                    .sorted(Comparator.reverseOrder())
                    .toList();
            if (sessoes.isEmpty()) {
                System.out.println("Nenhuma conferência arquivada.");
            }
            for (Path sessao : sessoes) {
                System.out.println(sessao.toAbsolutePath().normalize());
            }
        } catch (java.nio.file.NoSuchFileException erro) {
            System.out.println("Nenhuma conferência arquivada.");
        } catch (IOException erro) {
            System.out.println("Falha ao consultar o histórico: " + erro.getMessage());
        }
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

    private static String lerOpcao(Scanner entrada, String pergunta, String opcoes) {
        while (true) {
            System.out.print(pergunta);
            if (!entrada.hasNextLine()) {
                return "";
            }

            String resposta = entrada.nextLine().strip().toLowerCase(java.util.Locale.ROOT);
            if (resposta.length() == 1 && opcoes.contains(resposta)) {
                return resposta;
            }
            System.out.println("Opção inválida. Escolha uma das letras indicadas.");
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

