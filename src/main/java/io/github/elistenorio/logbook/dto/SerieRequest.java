package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class SerieRequest {

    @DecimalMin(value = "0", message = "Use de 0 a 999,99 kg.")
    @DecimalMax(value = "999.99", message = "Use de 0 a 999,99 kg.")
    @Digits(integer = 4, fraction = 2, message = "Use até 2 casas decimais.")
    private BigDecimal peso;

    @Min(value = 0, message = "Use de 0 a 999 repetições.")
    @Max(value = 999, message = "Use de 0 a 999 repetições.")
    private Integer reps;

    @DecimalMin(value = "0", message = "Use de 0 a 999,99 km.")
    @DecimalMax(value = "999.99", message = "Use de 0 a 999,99 km.")
    @Digits(integer = 4, fraction = 2, message = "Use até 2 casas decimais.")
    private BigDecimal distanciaKm;

    @Min(value = 0, message = "Use de 0 a 999 minutos.")
    @Max(value = 999, message = "Use de 0 a 999 minutos.")
    private Integer duracaoMin;
}
