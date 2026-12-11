package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.Instant;
import java.util.List;

import io.github.elistenorio.logbook.entity.Serie;
import io.github.elistenorio.logbook.entity.Treino;
import io.github.elistenorio.logbook.entity.TreinoExercicio;
import io.github.elistenorio.logbook.entity.enums.TipoExercicio;

public record TreinoResponse(Long id, String nome, long minutos, List<ExercicioDoTreino> exercicios) {

    public static TreinoResponse de(Treino treino, Instant agora) {
        long minutos = Math.max(0, Duration.between(treino.getIniciadoEm(), agora).toMinutes());
        return new TreinoResponse(treino.getId(), treino.getNome(), minutos,
                treino.getExercicios().stream().map(ExercicioDoTreino::de).toList());
    }

    public long seriesConcluidas() {
        return exercicios.stream().flatMap(exercicio -> exercicio.series().stream()).filter(SerieDoTreino::concluida).count();
    }

    public long totalDeSeries() {
        return exercicios.stream().mapToLong(exercicio -> exercicio.series().size()).sum();
    }

    public record ExercicioDoTreino(Long id, Long exercicioId, String nome, TipoExercicio tipo, List<SerieDoTreino> series) {

        static ExercicioDoTreino de(TreinoExercicio item) {
            Long exercicioId = item.getExercicio() == null ? null : item.getExercicio().getId();
            return new ExercicioDoTreino(item.getId(), exercicioId, item.getNome(), item.getTipo(),
                    item.getSeries().stream().map(SerieDoTreino::de).toList());
        }

        public boolean porDistancia() {
            return tipo == TipoExercicio.DISTANCIA_TEMPO;
        }
    }

    public record SerieDoTreino(Long id, int ordem, String peso, Integer reps, String distanciaKm, Integer duracaoMin,
                                boolean concluida) {

        static SerieDoTreino de(Serie serie) {
            String distancia = serie.getDistanciaM() == null ? null
                    : texto(BigDecimal.valueOf(serie.getDistanciaM()).divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP));
            Integer duracao = serie.getDuracaoSeg() == null ? null : serie.getDuracaoSeg() / 60;
            return new SerieDoTreino(serie.getId(), serie.getOrdem(), texto(serie.getPeso()), serie.getReps(),
                    distancia, duracao, serie.isConcluida());
        }

        private static String texto(BigDecimal valor) {
            return valor == null ? null : valor.stripTrailingZeros().toPlainString();
        }
    }
}
