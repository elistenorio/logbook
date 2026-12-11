package io.github.elistenorio.logbook.repository;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import io.github.elistenorio.logbook.entity.MedidaCorporal;
import io.github.elistenorio.logbook.entity.enums.TipoMedida;

public interface MedidaCorporalRepository extends JpaRepository<MedidaCorporal, Long> {

    List<MedidaCorporal> findByData(LocalDate data);

    Optional<MedidaCorporal> findByDataAndTipo(LocalDate data, TipoMedida tipo);

    List<MedidaCorporal> findByTipoInOrderByDataAsc(Collection<TipoMedida> tipos);

    @Query("select distinct m.tipo from MedidaCorporal m")
    List<TipoMedida> findTiposRegistrados();
}
