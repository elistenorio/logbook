package io.github.elistenorio.logbook.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.elistenorio.logbook.entity.MetaSeries;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;

public interface MetaSeriesRepository extends JpaRepository<MetaSeries, GrupoMuscular> {
}
