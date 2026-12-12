package io.github.elistenorio.logbook.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Equipamento {

    BARRA("Barra", true),
    HALTER("Halteres", true),
    MAQUINA("Máquina", true),
    CABO("Polia", true),
    PESO_CORPORAL("Peso corporal", true),
    KETTLEBELL("Kettlebell", false),
    ELASTICO("Elástico", false),
    OUTRO("Outro", false);

    private final String nome;
    private final boolean frequente;
}
