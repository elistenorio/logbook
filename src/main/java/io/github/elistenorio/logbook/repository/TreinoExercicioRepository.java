package io.github.elistenorio.logbook.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.elistenorio.logbook.entity.TreinoExercicio;

public interface TreinoExercicioRepository extends JpaRepository<TreinoExercicio, Long> {

    Optional<TreinoExercicio> findFirstByExercicioIdAndTreinoRotinaIdAndTreinoFinalizadoEmIsNotNullAndSeriesConcluidaTrueOrderByTreinoFinalizadoEmDesc(
            Long exercicioId, Long rotinaId);

    Optional<TreinoExercicio> findFirstByExercicioIdAndTreinoFinalizadoEmIsNotNullAndSeriesConcluidaTrueOrderByTreinoFinalizadoEmDesc(Long exercicioId);
}
