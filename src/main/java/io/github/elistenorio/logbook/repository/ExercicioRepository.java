package io.github.elistenorio.logbook.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;

public interface ExercicioRepository extends JpaRepository<Exercicio, Long> {

    List<Exercicio> findByNomeContainingIgnoreCaseOrderByNomeAsc(String nome);

    List<Exercicio> findByGrupoMuscularAndNomeContainingIgnoreCaseOrderByNomeAsc(GrupoMuscular grupoMuscular, String nome);

    @Query("select distinct e.grupoMuscular from Exercicio e")
    List<GrupoMuscular> findGruposMuscularesEmUso();
}
