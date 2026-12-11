package io.github.elistenorio.logbook.dto;

import io.github.elistenorio.logbook.entity.RotinaExercicio;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RotinaExercicioRequest {

    private Long id;

    @NotNull(message = "Informe as séries.")
    @Min(value = 1, message = "Use de 1 a 10 séries.")
    @Max(value = 10, message = "Use de 1 a 10 séries.")
    private Integer seriesAlvo;

    @Min(value = 1, message = "Use de 1 a 999 repetições.")
    @Max(value = 999, message = "Use de 1 a 999 repetições.")
    private Integer repsMin;

    @Min(value = 1, message = "Use de 1 a 999 repetições.")
    @Max(value = 999, message = "Use de 1 a 999 repetições.")
    private Integer repsMax;

    @NotNull(message = "Informe o descanso.")
    @Min(value = 0, message = "Use de 0 a 600 segundos.")
    @Max(value = 600, message = "Use de 0 a 600 segundos.")
    private Integer descansoSeg;

    public static RotinaExercicioRequest de(RotinaExercicio item) {
        RotinaExercicioRequest request = new RotinaExercicioRequest();
        request.setId(item.getId());
        request.setSeriesAlvo(item.getSeriesAlvo());
        request.setRepsMin(item.getRepsMin());
        request.setRepsMax(item.getRepsMax());
        request.setDescansoSeg(item.getDescansoSeg());
        return request;
    }
}
