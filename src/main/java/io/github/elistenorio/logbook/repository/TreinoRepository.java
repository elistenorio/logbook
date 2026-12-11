package io.github.elistenorio.logbook.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import io.github.elistenorio.logbook.entity.Treino;

public interface TreinoRepository extends JpaRepository<Treino, Long> {

    Optional<Treino> findFirstByFinalizadoEmIsNullOrderByIniciadoEmDesc();

    @EntityGraph(attributePaths = "exercicios")
    Optional<Treino> findComExerciciosById(Long id);
}
