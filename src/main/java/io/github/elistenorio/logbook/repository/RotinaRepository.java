package io.github.elistenorio.logbook.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import io.github.elistenorio.logbook.entity.Rotina;

public interface RotinaRepository extends JpaRepository<Rotina, Long> {

    @EntityGraph(attributePaths = {"exercicios", "exercicios.exercicio"})
    List<Rotina> findAllByOrderByCriadoEmAscIdAsc();

    @EntityGraph(attributePaths = {"exercicios", "exercicios.exercicio"})
    Optional<Rotina> findComExerciciosById(Long id);

    boolean existsByNomeIgnoreCase(String nome);

    boolean existsByNomeIgnoreCaseAndIdNot(String nome, Long id);
}
