package io.github.elistenorio.logbook.entity;

import java.math.BigDecimal;

import io.github.elistenorio.logbook.entity.enums.Equipamento;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "incrementos_carga")
@Getter
@Setter
@NoArgsConstructor
public class IncrementoCarga {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private Equipamento equipamento;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal valor;
}
