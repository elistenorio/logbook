package io.github.elistenorio.logbook.dto;

import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinalizarRequest extends HorarioRequest {

    @Size(max = 2000, message = "Use até 2.000 caracteres.")
    private String notas;
}
