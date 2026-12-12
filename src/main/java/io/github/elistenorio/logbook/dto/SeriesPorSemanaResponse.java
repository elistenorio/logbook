package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.Rotina;
import io.github.elistenorio.logbook.entity.RotinaExercicio;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;

public record SeriesPorSemanaResponse(List<Grupo> grupos) {

    private static final BigDecimal METADE = new BigDecimal("0.5");

    public record Grupo(String nome, String series, int largura, boolean zerado, List<Contribuicao> exercicios) {
    }

    public record Contribuicao(String nome, String rotina, boolean secundario, String series) {
    }

    private record Parcela(String nome, String rotina, boolean secundario, BigDecimal series) {
    }

    public static SeriesPorSemanaResponse de(List<Rotina> principais) {
        Map<GrupoMuscular, List<Parcela>> porGrupo = new EnumMap<>(GrupoMuscular.class);
        for (Rotina rotina : principais) {
            for (RotinaExercicio item : rotina.getExercicios()) {
                Exercicio exercicio = item.getExercicio();
                BigDecimal series = BigDecimal.valueOf(item.getSeriesAlvo());
                porGrupo.computeIfAbsent(exercicio.getGrupoMuscular(), g -> new ArrayList<>())
                        .add(new Parcela(exercicio.getNome(), rotina.getNome(), false, series));
                for (GrupoMuscular secundario : exercicio.getGruposSecundarios()) {
                    if (secundario != exercicio.getGrupoMuscular()) {
                        porGrupo.computeIfAbsent(secundario, g -> new ArrayList<>())
                                .add(new Parcela(exercicio.getNome(), rotina.getNome(), true, series.multiply(METADE)));
                    }
                }
            }
        }

        Map<GrupoMuscular, BigDecimal> totais = new EnumMap<>(GrupoMuscular.class);
        Arrays.stream(GrupoMuscular.values())
                .filter(grupo -> grupo != GrupoMuscular.CARDIO)
                .forEach(grupo -> totais.put(grupo, porGrupo.getOrDefault(grupo, List.of()).stream()
                        .map(Parcela::series).reduce(BigDecimal.ZERO, BigDecimal::add)));
        BigDecimal maior = totais.values().stream().max(Comparator.naturalOrder()).orElse(BigDecimal.ZERO);

        List<Grupo> grupos = totais.entrySet().stream()
                .sorted(Map.Entry.<GrupoMuscular, BigDecimal>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(entrada -> {
                    BigDecimal total = entrada.getValue();
                    int largura = maior.signum() == 0 ? 0
                            : total.multiply(BigDecimal.valueOf(100)).divide(maior, 0, RoundingMode.HALF_UP).intValue();
                    List<Contribuicao> exercicios = porGrupo.getOrDefault(entrada.getKey(), List.of()).stream()
                            .sorted(Comparator.comparing(Parcela::series).reversed())
                            .map(p -> new Contribuicao(p.nome(), p.rotina(), p.secundario(), numero(p.series())))
                            .toList();
                    return new Grupo(entrada.getKey().getNome(), numero(total), largura, total.signum() == 0, exercicios);
                })
                .toList();
        return new SeriesPorSemanaResponse(grupos);
    }

    private static String numero(BigDecimal valor) {
        return new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.of("pt", "BR"))).format(valor);
    }
}
