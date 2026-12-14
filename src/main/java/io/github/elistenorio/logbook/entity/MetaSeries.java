package io.github.elistenorio.logbook.entity;

import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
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
@Table(name = "metas_series")
@Getter
@Setter
@NoArgsConstructor
public class MetaSeries {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "grupo_muscular", length = 30)
    private GrupoMuscular grupoMuscular;

    @Column(nullable = false)
    private Integer series;
}
