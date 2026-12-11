package io.github.elistenorio.logbook.entity;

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
@Table(name = "rotina_exercicios")
@Getter
@Setter
@NoArgsConstructor
public class RotinaExercicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "rotina_id", nullable = false)
    private Rotina rotina;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "exercicio_id", nullable = false)
    private Exercicio exercicio;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false)
    private Integer ordem;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "series_alvo", nullable = false)
    private Integer seriesAlvo = 2;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "reps_min")
    private Integer repsMin;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "reps_max")
    private Integer repsMax;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "descanso_seg", nullable = false)
    private Integer descansoSeg = 120;

    @Column(columnDefinition = "text")
    private String notas;
}
