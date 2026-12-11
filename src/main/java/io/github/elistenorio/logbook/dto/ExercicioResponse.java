package io.github.elistenorio.logbook.dto;

import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;

public record ExercicioResponse(Long id, String nome, GrupoMuscular grupoMuscular, Equipamento equipamento) {

    public static ExercicioResponse de(Exercicio exercicio) {
        return new ExercicioResponse(exercicio.getId(), exercicio.getNome(),
                exercicio.getGrupoMuscular(), exercicio.getEquipamento());
    }
}
