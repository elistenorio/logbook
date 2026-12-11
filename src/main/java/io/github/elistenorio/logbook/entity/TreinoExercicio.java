package io.github.elistenorio.logbook.entity;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.annotations.BatchSize;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import io.github.elistenorio.logbook.entity.enums.TipoExercicio;
import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "treino_exercicios")
@Getter
@Setter
@NoArgsConstructor
public class TreinoExercicio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "treino_id", nullable = false)
    private Treino treino;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "exercicio_id")
    private Exercicio exercicio;

    @Column(nullable = false, length = 100)
    private String nome;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoExercicio tipo;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(nullable = false)
    private Integer ordem;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "reps_min")
    private Integer repsMin;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "reps_max")
    private Integer repsMax;

    @JdbcTypeCode(SqlTypes.SMALLINT)
    @Column(name = "descanso_seg")
    private Integer descansoSeg;

    @Column(columnDefinition = "text")
    private String notas;

    @OneToMany(mappedBy = "treinoExercicio", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem")
    @BatchSize(size = 50)
    private List<Serie> series = new ArrayList<>();
}
