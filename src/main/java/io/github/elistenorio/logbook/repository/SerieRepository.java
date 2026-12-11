package io.github.elistenorio.logbook.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.elistenorio.logbook.entity.Serie;

public interface SerieRepository extends JpaRepository<Serie, Long> {

    boolean existsByTreinoExercicioExercicioIdAndConcluidaTrue(Long exercicioId);
}
