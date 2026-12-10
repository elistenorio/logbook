package io.github.elistenorio.logbook.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TipoExercicio {

    PESO_REPS("Peso e repetições"),
    DISTANCIA_TEMPO("Distância e tempo");

    private final String nome;
}
