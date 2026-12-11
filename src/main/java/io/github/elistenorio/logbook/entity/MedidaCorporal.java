package io.github.elistenorio.logbook.entity;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;

import io.github.elistenorio.logbook.entity.enums.TipoMedida;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "medidas_corporais")
@Getter
@Setter
@NoArgsConstructor
public class MedidaCorporal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate data;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoMedida tipo;

    @Column(nullable = false, precision = 6, scale = 2)
    private BigDecimal valor;

    @Column(name = "criado_em", nullable = false)
    private Instant criadoEm = Instant.now();

    public MedidaCorporal(LocalDate data, TipoMedida tipo) {
        this.data = data;
        this.tipo = tipo;
    }
}
