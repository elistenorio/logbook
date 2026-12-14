package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.Rotina;
import io.github.elistenorio.logbook.entity.RotinaExercicio;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;

public record SeriesPorSemanaResponse(List<Grupo> grupos) {

    private static final BigDecimal METADE = new BigDecimal("0.5");

    private static final int META_PADRAO = 10;

    public record Grupo(String nome, String series, int meta, int largura, boolean zerado, List<RotinaDoGrupo> rotinas) {
    }

    public record RotinaDoGrupo(String nome, String series, List<Contribuicao> exercicios) {
    }

    public record Contribuicao(String nome, boolean secundario, String series) {
    }

    private record Parcela(String nome, Long rotinaId, String rotina, boolean secundario, BigDecimal series) {
    }

    private record Subtotal(BigDecimal series, RotinaDoGrupo rotina) {
    }

    public static SeriesPorSemanaResponse de(List<Rotina> principais, Map<GrupoMuscular, Integer> metas) {
        Map<GrupoMuscular, List<Parcela>> porGrupo = new EnumMap<>(GrupoMuscular.class);
        for (Rotina rotina : principais) {
            for (RotinaExercicio item : rotina.getExercicios()) {
                Exercicio exercicio = item.getExercicio();
                BigDecimal series = BigDecimal.valueOf(item.getSeriesAlvo());
                porGrupo.computeIfAbsent(exercicio.getGrupoMuscular(), g -> new ArrayList<>())
                        .add(new Parcela(exercicio.getNome(), rotina.getId(), rotina.getNome(), false, series));
                for (GrupoMuscular secundario : exercicio.getGruposSecundarios()) {
                    if (secundario != exercicio.getGrupoMuscular()) {
                        porGrupo.computeIfAbsent(secundario, g -> new ArrayList<>())
                                .add(new Parcela(exercicio.getNome(), rotina.getId(), rotina.getNome(), true, series.multiply(METADE)));
                    }
                }
            }
        }

        Map<GrupoMuscular, BigDecimal> totais = new EnumMap<>(GrupoMuscular.class);
        Arrays.stream(GrupoMuscular.values())
                .filter(grupo -> grupo != GrupoMuscular.CARDIO)
                .forEach(grupo -> totais.put(grupo, porGrupo.getOrDefault(grupo, List.of()).stream()
                        .map(Parcela::series).reduce(BigDecimal.ZERO, BigDecimal::add)));

        List<Grupo> grupos = totais.entrySet().stream()
                .sorted(Map.Entry.<GrupoMuscular, BigDecimal>comparingByValue().reversed()
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(entrada -> {
                    BigDecimal total = entrada.getValue();
                    int meta = metas.getOrDefault(entrada.getKey(), META_PADRAO);
                    int largura = total.multiply(BigDecimal.valueOf(100))
                            .divide(BigDecimal.valueOf(meta), 0, RoundingMode.HALF_UP).min(BigDecimal.valueOf(100)).intValue();
                    return new Grupo(entrada.getKey().getNome(), numero(total), meta, largura, total.signum() == 0,
                            porRotina(porGrupo.getOrDefault(entrada.getKey(), List.of())));
                })
                .toList();
        return new SeriesPorSemanaResponse(grupos);
    }

    private static List<RotinaDoGrupo> porRotina(List<Parcela> parcelas) {
        Map<Long, List<Parcela>> porRotina = new LinkedHashMap<>();
        parcelas.forEach(parcela -> porRotina.computeIfAbsent(parcela.rotinaId(), id -> new ArrayList<>()).add(parcela));
        return porRotina.values().stream()
                .map(daRotina -> {
                    BigDecimal soma = daRotina.stream().map(Parcela::series).reduce(BigDecimal.ZERO, BigDecimal::add);
                    List<Contribuicao> exercicios = daRotina.stream()
                            .sorted(Comparator.comparing(Parcela::series).reversed())
                            .map(parcela -> new Contribuicao(parcela.nome(), parcela.secundario(), numero(parcela.series())))
                            .toList();
                    return new Subtotal(soma, new RotinaDoGrupo(daRotina.getFirst().rotina(), numero(soma), exercicios));
                })
                .sorted(Comparator.comparing(Subtotal::series).reversed())
                .map(Subtotal::rotina)
                .toList();
    }

    private static String numero(BigDecimal valor) {
        return new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.of("pt", "BR"))).format(valor);
    }
}
