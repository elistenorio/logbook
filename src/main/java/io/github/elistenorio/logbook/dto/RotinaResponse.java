package io.github.elistenorio.logbook.dto;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

import io.github.elistenorio.logbook.entity.Rotina;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;

public record RotinaResponse(Long id, String nome, boolean principal, List<GrupoMuscular> grupos, Instant ultimoTreino) {

    private static final int MAXIMO_DE_GRUPOS = 3;

    private static final ZoneId FUSO = ZoneId.of("America/Sao_Paulo");

    public static RotinaResponse de(Rotina rotina, Instant ultimoTreino) {
        List<GrupoMuscular> grupos = rotina.getExercicios().stream()
                .map(item -> item.getExercicio().getGrupoMuscular())
                .distinct()
                .toList();
        return new RotinaResponse(rotina.getId(), rotina.getNome(), rotina.isPrincipal(), grupos, ultimoTreino);
    }

    public String haQuantoTempo() {
        if (ultimoTreino == null) {
            return null;
        }
        long dias = ChronoUnit.DAYS.between(ultimoTreino.atZone(FUSO).toLocalDate(), LocalDate.now(FUSO));
        if (dias <= 0) {
            return "hoje";
        }
        return dias == 1 ? "ontem" : "há " + dias + " dias";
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
