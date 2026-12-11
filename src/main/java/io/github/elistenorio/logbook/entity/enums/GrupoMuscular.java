package io.github.elistenorio.logbook.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum GrupoMuscular {

    PEITO("Peito", true),
    COSTAS("Costas", true),
    OMBROS("Ombros", true),
    BICEPS("Bíceps", true),
    TRICEPS("Tríceps", true),
    ANTEBRACO("Antebraço", false),
    QUADRICEPS("Quadríceps", true),
    POSTERIORES("Posteriores", false),
    GLUTEOS("Glúteos", false),
    ADUTORES("Adutores", false),
    PANTURRILHAS("Panturrilhas", false),
    ABDOMEN("Abdômen", false),
    CARDIO("Cardio", false);

    private final String nome;
    private final boolean frequente;
}
