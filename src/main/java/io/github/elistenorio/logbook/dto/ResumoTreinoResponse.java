package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.Serie;
import io.github.elistenorio.logbook.entity.Treino;
import io.github.elistenorio.logbook.entity.TreinoExercicio;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.entity.enums.TipoExercicio;

public record ResumoTreinoResponse(Long id, String nome, ZonedDateTime inicio, ZonedDateTime fim, String notas,
                                   BigDecimal volumeTotal, List<ExercicioFeito> exercicios) {

    public static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");
    private static final Locale PORTUGUES = Locale.of("pt", "BR");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");
    private static final DateTimeFormatter DIA = DateTimeFormatter.ofPattern("EEEE, d 'de' MMMM", PORTUGUES);
    private static final DateTimeFormatter DIA_DA_SEMANA = DateTimeFormatter.ofPattern("EEEE", PORTUGUES);
    private static final DateTimeFormatter DIA_CURTO = DateTimeFormatter.ofPattern("EEE, d 'de' MMM", PORTUGUES);

    public static ResumoTreinoResponse de(Treino treino, Instant fim) {
        BigDecimal volume = BigDecimal.ZERO;
        List<ExercicioFeito> exercicios = new ArrayList<>();
        for (TreinoExercicio item : treino.getExercicios()) {
            List<Serie> concluidas = item.getSeries().stream().filter(Serie::isConcluida).toList();
            if (concluidas.isEmpty()) {
                continue;
            }
            boolean pesoCorporal = item.getExercicio() != null && item.getExercicio().getEquipamento() == Equipamento.PESO_CORPORAL;
            if (item.getTipo() == TipoExercicio.PESO_REPS) {
                for (Serie serie : concluidas) {
                    if (serie.getPeso() != null && serie.getReps() != null) {
                        volume = volume.add(serie.getPeso().multiply(BigDecimal.valueOf(serie.getReps())));
                    }
                }
            }
            exercicios.add(new ExercicioFeito(exercicios.size() + 1, item.getNome(), detalhe(item),
                    item.getTipo() == TipoExercicio.DISTANCIA_TEMPO, concluidas.stream()
                    .map(serie -> TreinoResponse.Anterior.de(serie, item.getTipo(), pesoCorporal).texto())
                    .toList(), melhor(concluidas, item.getTipo())));
        }
        return new ResumoTreinoResponse(treino.getId(), treino.getNome(), treino.getIniciadoEm().atZone(FUSO),
                fim.atZone(FUSO), treino.getNotas(), volume, List.copyOf(exercicios));
    }

    /** Posição da melhor série: maior peso e depois mais reps, ou maior distância e depois mais tempo; no empate, a primeira. */
    private static int melhor(List<Serie> series, TipoExercicio tipo) {
        Comparator<Serie> criterio = tipo == TipoExercicio.DISTANCIA_TEMPO
                ? Comparator.<Serie>comparingInt(serie -> zeroSeNulo(serie.getDistanciaM()))
                        .thenComparingInt(serie -> zeroSeNulo(serie.getDuracaoSeg()))
                : Comparator.<Serie, BigDecimal>comparing(serie -> serie.getPeso() == null ? BigDecimal.ZERO : serie.getPeso())
                        .thenComparingInt(serie -> zeroSeNulo(serie.getReps()));
        int melhor = 0;
        for (int i = 1; i < series.size(); i++) {
            if (criterio.compare(series.get(i), series.get(melhor)) > 0) {
                melhor = i;
            }
        }
        return melhor;
    }

    private static int zeroSeNulo(Integer valor) {
        return valor == null ? 0 : valor;
    }


    /** "Peito · Barra"; só o músculo quando o equipamento é Outro; null se o exercício saiu do catálogo. */
    private static String detalhe(TreinoExercicio item) {
        Exercicio exercicio = item.getExercicio();
        if (exercicio == null) {
            return null;
        }
        String musculo = exercicio.getGrupoMuscular().getNome();
        Equipamento equipamento = exercicio.getEquipamento();
        return equipamento == null || equipamento == Equipamento.OUTRO ? musculo : musculo + " · " + equipamento.getNome();
    }

    public record ExercicioFeito(int numero, String nome, String detalhe, boolean porDistancia, List<String> series,
                                 int melhor) {
    }

    public long seriesConcluidas() {
        return exercicios.stream().mapToLong(exercicio -> exercicio.series().size()).sum();
    }

    public boolean temSeries() {
        return seriesConcluidas() > 0;
    }

    public String duracao() {
        long minutos = Math.max(0, Duration.between(inicio, fim).toMinutes());
        return minutos < 60 ? minutos + " min" : minutos / 60 + " h " + minutos % 60 + " min";
    }

    public String volume() {
        DecimalFormat formato = new DecimalFormat("#,##0.#", DecimalFormatSymbols.getInstance(PORTUGUES));
        return formato.format(volumeTotal) + " kg";
    }

    public String data() {
        return dataPorExtenso(inicio);
    }

    public static String dataPorExtenso(ZonedDateTime momento) {
        return semFeira(momento.format(DIA));
    }

    public static String dataCurta(ZonedDateTime momento) {
        return semFeira(momento.format(DIA_CURTO).replace(".", ""));
    }

    public String horario() {
        return inicio.format(HORA) + " – " + fim.format(HORA);
    }

    public String quando() {
        LocalDate hoje = LocalDate.now(FUSO);
        String dia = inicio.toLocalDate().equals(hoje) ? "Hoje"
                : inicio.toLocalDate().equals(hoje.minusDays(1)) ? "Ontem" : semFeira(inicio.format(DIA_DA_SEMANA));
        return dia + ", " + horario();
    }

    private static String semFeira(String texto) {
        String limpo = texto.replace("-feira", "");
        return Character.toUpperCase(limpo.charAt(0)) + limpo.substring(1);
    }
}
