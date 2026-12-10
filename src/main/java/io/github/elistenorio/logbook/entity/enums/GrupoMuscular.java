package io.github.elistenorio.logbook.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GrupoMuscular {

    PEITO("Peito"),
    COSTAS("Costas"),
    OMBROS("Ombros"),
    BICEPS("Bíceps"),
    TRICEPS("Tríceps"),
    ANTEBRACO("Antebraço"),
    QUADRICEPS("Quadríceps"),
    POSTERIORES("Posteriores"),
    GLUTEOS("Glúteos"),
    ADUTORES("Adutores"),
    PANTURRILHAS("Panturrilhas"),
    ABDOMEN("Abdômen"),
    CARDIO("Cardio");

    private final String nome;
}
