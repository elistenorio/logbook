package io.github.elistenorio.logbook.dto;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import io.github.elistenorio.logbook.entity.Rotina;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RotinaRequest {

    @NotBlank(message = "Informe o nome.")
    @Size(max = 100, message = "Use no máximo 100 caracteres.")
    private String nome;

    private String notas;

    private boolean principal = true;

    @Valid
    private List<RotinaExercicioRequest> exercicios = new ArrayList<>();

    public int totalDeSeries() {
        return exercicios.stream().map(RotinaExercicioRequest::getSeriesAlvo).filter(Objects::nonNull).mapToInt(Integer::intValue).sum();
    }

    public static RotinaRequest de(Rotina rotina) {
        RotinaRequest request = new RotinaRequest();
        request.setNome(rotina.getNome());
        request.setNotas(rotina.getNotas());
        request.setPrincipal(rotina.isPrincipal());
        request.setExercicios(new ArrayList<>(rotina.getExercicios().stream().map(RotinaExercicioRequest::de).toList()));
        return request;
    }
}
