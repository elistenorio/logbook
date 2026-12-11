package io.github.elistenorio.logbook.dto;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import io.github.elistenorio.logbook.entity.Treino;

public record HistoricoResponse(String mes, List<TreinoDoHistorico> treinos) {

    private static final Locale PORTUGUES = Locale.of("pt", "BR");
    private static final DateTimeFormatter MES = DateTimeFormatter.ofPattern("MMMM", PORTUGUES);
    private static final DateTimeFormatter MES_E_ANO = DateTimeFormatter.ofPattern("MMMM 'de' yyyy", PORTUGUES);
    private static final DateTimeFormatter DIA_DA_SEMANA = DateTimeFormatter.ofPattern("EEE", PORTUGUES);

    public static List<HistoricoResponse> de(List<Treino> treinos) {
        Map<YearMonth, List<TreinoDoHistorico>> porMes = new LinkedHashMap<>();
        for (Treino treino : treinos) {
            ResumoTreinoResponse resumo = ResumoTreinoResponse.de(treino, treino.getFinalizadoEm());
            porMes.computeIfAbsent(YearMonth.from(resumo.inicio()), mes -> new ArrayList<>()).add(TreinoDoHistorico.de(resumo));
        }
        return porMes.entrySet().stream()
                .map(entrada -> new HistoricoResponse(nomeDoMes(entrada.getKey()), List.copyOf(entrada.getValue())))
                .toList();
    }

    public static String nomeDoMes(YearMonth mes) {
        int anoAtual = LocalDate.now(ResumoTreinoResponse.FUSO).getYear();
        String nome = mes.atDay(1).format(mes.getYear() == anoAtual ? MES : MES_E_ANO);
        return Character.toUpperCase(nome.charAt(0)) + nome.substring(1);
    }

    public static String diaDaSemana(LocalDate data) {
        return data.format(DIA_DA_SEMANA).replace(".", "").toUpperCase(PORTUGUES);
    }

    public record TreinoDoHistorico(Long id, int dia, String diaDaSemana, String nome, String resumo) {

        static TreinoDoHistorico de(ResumoTreinoResponse resumo) {
            ZonedDateTime inicio = resumo.inicio();
            long series = resumo.seriesConcluidas();
            List<String> partes = new ArrayList<>(List.of(resumo.duracao(), series + (series == 1 ? " série" : " séries")));
            if (resumo.volumeTotal().signum() > 0) {
                partes.add(resumo.volume());
            }
            return new TreinoDoHistorico(resumo.id(), inicio.getDayOfMonth(), HistoricoResponse.diaDaSemana(inicio.toLocalDate()), resumo.nome(), String.join(" · ", partes));
        }
    }
}
