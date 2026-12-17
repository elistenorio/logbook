package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public record PerfilResponse(Mes mes, Corpo corpo) {

    public static PerfilResponse de(LocalDate hoje, List<ResumoTreinoResponse> treinosDoMes, CorpoResponse corpo) {
        return new PerfilResponse(Mes.de(hoje, treinosDoMes), corpo.vazio() ? null : Corpo.de(corpo));
    }

    public record Mes(String nome, String treinos, String tempo, String series, List<Dia> dias) {

        private static final DateTimeFormatter DIA_E_MES = DateTimeFormatter.ofPattern("d 'de' MMMM", Locale.of("pt", "BR"));

        public boolean vazio() {
            return treinos == null;
        }

        static Mes de(LocalDate hoje, List<ResumoTreinoResponse> treinos) {
            YearMonth mes = YearMonth.from(hoje);
            Map<Integer, Long> primeiroDoDia = new LinkedHashMap<>();
            long minutos = 0;
            long series = 0;
            for (ResumoTreinoResponse treino : treinos) {
                primeiroDoDia.putIfAbsent(treino.inicio().getDayOfMonth(), treino.id());
                minutos += Math.max(0, Duration.between(treino.inicio(), treino.fim()).toMinutes());
                series += treino.seriesConcluidas();
            }

            List<Dia> dias = new ArrayList<>();
            int vazios = mes.atDay(1).getDayOfWeek().getValue() - 1;
            for (int i = 0; i < vazios; i++) {
                dias.add(Dia.VAZIO);
            }
            for (int numero = 1; numero <= mes.lengthOfMonth(); numero++) {
                LocalDate data = mes.atDay(numero);
                Long treinoId = primeiroDoDia.get(numero);
                String rotulo = treinoId == null ? null : data.format(DIA_E_MES) + ", treino feito";
                dias.add(new Dia(numero, data.isAfter(hoje), treinoId, rotulo));
            }

            String nome = HistoricoResponse.nomeDoMes(mes);
            if (treinos.isEmpty()) {
                return new Mes(nome, null, null, null, List.copyOf(dias));
            }
            return new Mes(nome, plural(treinos.size(), "treino", "treinos"), tempo(minutos),
                    plural(series, "série", "séries"), List.copyOf(dias));
        }

        private static String plural(long quantidade, String um, String varios) {
            return quantidade + " " + (quantidade == 1 ? um : varios);
        }

        private static String tempo(long minutos) {
            if (minutos < 60) {
                return minutos + " min";
            }
            return minutos % 60 == 0 ? minutos / 60 + " h" : minutos / 60 + " h " + minutos % 60 + " min";
        }
    }

    public record Dia(int numero, boolean futuro, Long treinoId, String rotulo) {

        static final Dia VAZIO = new Dia(0, false, null, null);

        public boolean vazio() {
            return numero == 0;
        }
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
