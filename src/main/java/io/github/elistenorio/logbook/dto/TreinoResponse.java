package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import io.github.elistenorio.logbook.entity.Serie;
import io.github.elistenorio.logbook.entity.Treino;
import io.github.elistenorio.logbook.entity.TreinoExercicio;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.entity.enums.TipoExercicio;

public record TreinoResponse(Long id, String nome, long minutos, boolean emEdicao, String data, String horario,
                             List<ExercicioDoTreino> exercicios) {

    public static TreinoResponse de(Treino treino, Instant agora, Map<Long, List<Serie>> anteriores,
                                    Map<Long, Sugestao> sugestoes) {
        long minutos = Math.max(0, Duration.between(treino.getIniciadoEm(), agora).toMinutes());
        String data = ResumoTreinoResponse.dataCurta(treino.getIniciadoEm().atZone(ResumoTreinoResponse.FUSO));
        String horario = treino.getFinalizadoEm() == null ? null
                : hora(treino.getIniciadoEm()) + " – " + hora(treino.getFinalizadoEm());
        return new TreinoResponse(treino.getId(), treino.getNome(), minutos, treino.getFinalizadoEm() != null, data, horario,
                treino.getExercicios().stream()
                        .map(item -> ExercicioDoTreino.de(item, anteriores.getOrDefault(item.getId(), List.of()),
                                sugestoes.get(item.getId())))
                        .toList());
    }

    private static String hora(Instant momento) {
        return momento.atZone(ResumoTreinoResponse.FUSO).format(DateTimeFormatter.ofPattern("HH:mm"));
    }

    public long seriesConcluidas() {
        return exercicios.stream().flatMap(exercicio -> exercicio.series().stream()).filter(SerieDoTreino::concluida).count();
    }

    public long totalDeSeries() {
        return exercicios.stream().mapToLong(exercicio -> exercicio.series().size()).sum();
    }

    public record ExercicioDoTreino(Long id, Long exercicioId, String nome, TipoExercicio tipo, String meta,
                                    Integer descansoSeg, Sugestao sugestao, List<SerieDoTreino> series) {

        private static final int DESCANSO_PADRAO_SEG = 120;

        static ExercicioDoTreino de(TreinoExercicio item, List<Serie> anterior, Sugestao sugestao) {
            Long exercicioId = item.getExercicio() == null ? null : item.getExercicio().getId();
            boolean pesoCorporal = item.getExercicio() != null && item.getExercicio().getEquipamento() == Equipamento.PESO_CORPORAL;
            List<SerieDoTreino> series = item.getSeries().stream()
                    .map(serie -> SerieDoTreino.de(serie, serie.getOrdem() <= anterior.size()
                            ? Anterior.de(anterior.get(serie.getOrdem() - 1), item.getTipo(), pesoCorporal) : null))
                    .toList();
            return new ExercicioDoTreino(item.getId(), exercicioId, item.getNome(), item.getTipo(), meta(item),
                    descanso(item), sugestao, series);
        }

        private static Integer descanso(TreinoExercicio item) {
            if (item.getTipo() == TipoExercicio.DISTANCIA_TEMPO) {
                return null;
            }
            if (item.getDescansoSeg() == null) {
                return DESCANSO_PADRAO_SEG;
            }
            return item.getDescansoSeg() > 0 ? item.getDescansoSeg() : null;
        }

        private static String meta(TreinoExercicio item) {
            List<String> partes = new ArrayList<>();
            Integer min = item.getRepsMin();
            Integer max = item.getRepsMax();
            if (min != null && max != null && !min.equals(max)) {
                partes.add(min + "–" + max + " reps");
            } else if (min != null || max != null) {
                partes.add((min != null ? min : max) + " reps");
            }
            if (item.getDescansoSeg() != null) {
                partes.add("descanso " + item.getDescansoSeg() + " s");
            }
            return partes.isEmpty() ? null : String.join(" · ", partes);
        }

        public boolean porDistancia() {
            return tipo == TipoExercicio.DISTANCIA_TEMPO;
        }
    }

    public record SerieDoTreino(Long id, int ordem, String peso, Integer reps, String distanciaKm, Integer duracaoMin,
                                boolean concluida, Anterior anterior) {

        static SerieDoTreino de(Serie serie, Anterior anterior) {
            return new SerieDoTreino(serie.getId(), serie.getOrdem(), semZeros(serie.getPeso()), serie.getReps(),
                    km(serie.getDistanciaM()), minutos(serie.getDuracaoSeg()), serie.isConcluida(), anterior);
        }
    }

    public record Anterior(String texto, String peso, Integer reps, String distanciaKm, Integer duracaoMin) {

        static Anterior de(Serie serie, TipoExercicio tipo, boolean pesoCorporal) {
            String peso = virgula(semZeros(serie.getPeso()));
            String distancia = virgula(km(serie.getDistanciaM()));
            String texto;
            if (tipo == TipoExercicio.DISTANCIA_TEMPO) {
                List<String> partes = new ArrayList<>();
                if (distancia != null) {
                    partes.add(distancia + " km");
                }
                if (serie.getDuracaoSeg() != null) {
                    partes.add(String.format("%d:%02d", serie.getDuracaoSeg() / 60, serie.getDuracaoSeg() % 60));
                }
                texto = partes.isEmpty() ? "—" : String.join(" · ", partes);
            } else if (serie.getPeso() == null || serie.getPeso().signum() == 0) {
                texto = serie.getReps() + " reps";
            } else {
                texto = (pesoCorporal ? "+" : "") + peso + " kg × " + serie.getReps();
            }
            return new Anterior(texto, peso, serie.getReps(), distancia, minutos(serie.getDuracaoSeg()));
        }
    }

    public record Sugestao(String texto, String peso, Integer reps) {

        public static Sugestao de(BigDecimal peso, int reps) {
            String texto = virgula(semZeros(peso));
            return new Sugestao("Suba para " + texto + " kg e volte a " + reps + " reps", texto, reps);
        }
    }

    private static String semZeros(BigDecimal valor) {
        return valor == null ? null : valor.stripTrailingZeros().toPlainString();
    }

    private static String km(Integer metros) {
        return metros == null ? null : semZeros(BigDecimal.valueOf(metros).divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP));
    }

    private static Integer minutos(Integer segundos) {
        return segundos == null ? null : segundos / 60;
    }

    private static String virgula(String valor) {
        return valor == null ? null : valor.replace('.', ',');
    }
}
