package io.github.elistenorio.logbook.repository;

import java.time.Instant;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.elistenorio.logbook.entity.TreinoExercicio;

public interface TreinoExercicioRepository extends JpaRepository<TreinoExercicio, Long> {

    Optional<TreinoExercicio> findFirstByExercicioIdAndTreinoRotinaIdAndTreinoFinalizadoEmIsNotNullAndTreinoIniciadoEmBeforeAndSeriesConcluidaTrueOrderByTreinoIniciadoEmDesc(
            Long exercicioId, Long rotinaId, Instant antesDe);

    Optional<TreinoExercicio> findFirstByExercicioIdAndTreinoFinalizadoEmIsNotNullAndTreinoIniciadoEmBeforeAndSeriesConcluidaTrueOrderByTreinoIniciadoEmDesc(
            Long exercicioId, Instant antesDe);
}
