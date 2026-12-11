package io.github.elistenorio.logbook.entity;

import java.math.BigDecimal;
import java.time.Instant;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "series")
@Getter
@Setter
@NoArgsConstructor
public class Serie {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "treino_exercicio_id", nullable = false)
    private TreinoExercicio treinoExercicio;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false)
    private Integer ordem;

    @Column(precision = 6, scale = 2)
    private BigDecimal peso;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    private Integer reps;

    @Column(name = "duracao_seg")
    private Integer duracaoSeg;

    @Column(name = "distancia_m")
    private Integer distanciaM;

    @Column(nullable = false)
    private boolean concluida;

    @Column(name = "concluida_em")
    private Instant concluidaEm;
}
