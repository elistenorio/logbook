package io.github.elistenorio.logbook.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Equipamento {

    BARRA("Barra"),
    HALTER("Halteres"),
    MAQUINA("Máquina"),
    CABO("Cabo"),
    PESO_CORPORAL("Peso corporal"),
    KETTLEBELL("Kettlebell"),
    ELASTICO("Elástico"),
    OUTRO("Outro");

    private final String nome;
}
