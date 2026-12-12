package io.github.elistenorio.logbook.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import io.github.elistenorio.logbook.entity.IncrementoCarga;
import io.github.elistenorio.logbook.entity.enums.Equipamento;

public interface IncrementoCargaRepository extends JpaRepository<IncrementoCarga, Equipamento> {
}
