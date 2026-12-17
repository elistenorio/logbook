package io.github.elistenorio.logbook.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import io.github.elistenorio.logbook.entity.Treino;

public interface TreinoRepository extends JpaRepository<Treino, Long> {

    Optional<Treino> findFirstByFinalizadoEmIsNullOrderByIniciadoEmDesc();

    @EntityGraph(attributePaths = "exercicios")
    Optional<Treino> findComExerciciosById(Long id);

    @EntityGraph(attributePaths = "exercicios")
    List<Treino> findTop30ByFinalizadoEmIsNotNullOrderByIniciadoEmDesc();

    @EntityGraph(attributePaths = "exercicios")
    @Query("""
            select t from Treino t
            where t.finalizadoEm is not null and t.iniciadoEm >= :inicio and t.iniciadoEm < :fim
            order by t.iniciadoEm
            """)
    List<Treino> findFinalizadosEntre(Instant inicio, Instant fim);

    @Query("""
            select t.rotina.id as rotinaId, max(t.finalizadoEm) as finalizadoEm
            from Treino t
            where t.finalizadoEm is not null and t.rotina is not null
            group by t.rotina.id
            """)
    List<UltimoTreino> findUltimosPorRotina();

    interface UltimoTreino {

        Long getRotinaId();

        Instant getFinalizadoEm();
    }
}
