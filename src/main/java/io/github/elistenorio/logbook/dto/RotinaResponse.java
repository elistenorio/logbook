package io.github.elistenorio.logbook.dto;

import java.util.List;
import java.util.stream.Collectors;

import io.github.elistenorio.logbook.entity.Rotina;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;

public record RotinaResponse(Long id, String nome, boolean principal, List<GrupoMuscular> grupos) {

    private static final int MAXIMO_DE_GRUPOS = 3;

    public static RotinaResponse de(Rotina rotina) {
        List<GrupoMuscular> grupos = rotina.getExercicios().stream()
                .map(item -> item.getExercicio().getGrupoMuscular())
                .distinct()
                .toList();
        return new RotinaResponse(rotina.getId(), rotina.getNome(), rotina.isPrincipal(), grupos);
    }

    public String resumoDosGrupos() {
        if (grupos.isEmpty()) {
            return "Sem exercícios";
        }
        int visiveis = grupos.size() > MAXIMO_DE_GRUPOS ? MAXIMO_DE_GRUPOS - 1 : grupos.size();
        String nomes = grupos.stream().limit(visiveis).map(GrupoMuscular::getNome).collect(Collectors.joining(" · "));
        return grupos.size() > visiveis ? nomes + " +" + (grupos.size() - visiveis) : nomes;
    }
}
