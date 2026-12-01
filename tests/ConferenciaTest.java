import java.util.List;

public class ConferenciaTest {
    public static void main(String[] args) {
        verificar(50, 48, "Entrega parcial", -2, Main.Situacao.FALTA, "faltam 2 unidades.", false);
        verificar(50, 49, "A apurar", -1, Main.Situacao.FALTA, "falta 1 unidade.", true);
        verificar(50, 50, "", 0, Main.Situacao.CORRETO, "quantidade correta.", false);
        verificar(50, 51, "A apurar", 1, Main.Situacao.SOBRA, "sobra 1 unidade.", true);
        verificar(50, 53, "Remessa adicional", 3, Main.Situacao.SOBRA, "sobram 3 unidades.", false);
        verificar(0, 0, "", 0, Main.Situacao.CORRETO, "quantidade correta.", false);
        verificar(1, 0, "A apurar", -1, Main.Situacao.FALTA, "falta 1 unidade.", true);
        verificar(0, 1, "A apurar", 1, Main.Situacao.SOBRA, "sobra 1 unidade.", true);
        Main.Conferencia correto = new Main.Conferencia("Produto A", 50, 50, "");
        Main.Conferencia justificado = new Main.Conferencia("Produto B", 50, 49, "Entrega parcial");
        Main.Conferencia pendente = new Main.Conferencia("Produto C", 50, 51, "A apurar");

        verificarResumo(List.of(correto), new Main.Resumo(1, 0, 0, 0), "Concluída");
        verificarResumo(List.of(correto, justificado), new Main.Resumo(1, 1, 0, 0), "Concluída");
        verificarResumo(List.of(correto, justificado, pendente),
                new Main.Resumo(1, 1, 1, 1), "Concluída com pendências");
        System.out.println("11 cenários de conferência aprovados.");
    }

    private static void verificarResumo(
            List<Main.Conferencia> conferencias, Main.Resumo esperado, String status) {
        Main.Resumo resumo = Main.calcularResumo(conferencias);
        if (!resumo.equals(esperado) || !resumo.status().equals(status)) {
            throw new AssertionError("Resumo inesperado: " + resumo + " (" + resumo.status() + ")");
        }
    }

    private static void verificar(
            int esperada, int recebida, String justificativa, int diferenca,
            Main.Situacao situacao, String resultado, boolean pendente) {
        Main.Conferencia conferencia = new Main.Conferencia("Produto", esperada, recebida, justificativa);
        if (conferencia.diferenca() != diferenca
                || conferencia.situacao() != situacao
                || !conferencia.resultado().equals(resultado)
                || conferencia.pendenteDeApuracao() != pendente) {
            throw new AssertionError("Resultado inesperado para " + esperada + " esperadas e "
                    + recebida + " recebidas: " + conferencia.resultado());
        }
    }
}
