package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

public record PerfilResponse(Corpo corpo) {

    public static PerfilResponse de(CorpoResponse corpo) {
        return new PerfilResponse(corpo.vazio() ? null : Corpo.de(corpo));
    }

    public record Corpo(String valor, CorpoResponse.Variacao variacao, Grafico grafico) {

        static Corpo de(CorpoResponse corpo) {
            CorpoResponse.Resumo principal = corpo.resumo().getFirst();
            return new Corpo(principal.valor(), principal.variacao(), Grafico.de(corpo.linha()));
        }
    }

    // Linha pequena do Corpo, desenhada aqui para o Perfil não carregar o Chart.js.
    public record Grafico(String caminho, String ultimoX, String ultimoY) {

        private static final double LARGURA = 114;
        private static final double ALTURA = 44;
        private static final double MARGEM_X = 4;
        private static final double MARGEM_Y = 6;

        static Grafico de(List<CorpoResponse.Ponto> pontos) {
            if (pontos.size() < 2) {
                return null;
            }
            long primeiroDia = pontos.getFirst().data().toEpochDay();
            long dias = Math.max(1, pontos.getLast().data().toEpochDay() - primeiroDia);
            BigDecimal minimo = pontos.stream().map(CorpoResponse.Ponto::valor).min(BigDecimal::compareTo).orElseThrow();
            BigDecimal maximo = pontos.stream().map(CorpoResponse.Ponto::valor).max(BigDecimal::compareTo).orElseThrow();
            double faixa = maximo.subtract(minimo).doubleValue();

            StringBuilder caminho = new StringBuilder();
            String x = "";
            String y = "";
            for (CorpoResponse.Ponto ponto : pontos) {
                double px = MARGEM_X + (ponto.data().toEpochDay() - primeiroDia) * (LARGURA - 2 * MARGEM_X) / dias;
                double py = faixa == 0 ? ALTURA / 2
                        : MARGEM_Y + maximo.subtract(ponto.valor()).doubleValue() * (ALTURA - 2 * MARGEM_Y) / faixa;
                x = numero(px);
                y = numero(py);
                caminho.append(caminho.isEmpty() ? "M" : "L").append(x).append(' ').append(y);
            }
            return new Grafico(caminho.toString(), x, y);
        }

        private static String numero(double valor) {
            return String.format(Locale.ROOT, "%.1f", valor);
        }
    }
}
