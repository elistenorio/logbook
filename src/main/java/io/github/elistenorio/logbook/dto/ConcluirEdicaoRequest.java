package io.github.elistenorio.logbook.dto;

import io.github.elistenorio.logbook.entity.Treino;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ConcluirEdicaoRequest {

    @Size(max = 2000, message = "Use até 2.000 caracteres.")
    private String notas;

    public static ConcluirEdicaoRequest de(Treino treino) {
        ConcluirEdicaoRequest request = new ConcluirEdicaoRequest();
        request.setNotas(treino.getNotas());
        return request;
    }
}
