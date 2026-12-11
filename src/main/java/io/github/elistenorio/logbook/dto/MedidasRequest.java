package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;

import io.github.elistenorio.logbook.entity.MedidaCorporal;
import io.github.elistenorio.logbook.entity.enums.TipoMedida;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class MedidasRequest {

    @NotNull(message = "Informe a data.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate data;

    private Map<TipoMedida, BigDecimal> valores = new EnumMap<>(TipoMedida.class);

    public static MedidasRequest de(LocalDate data, List<MedidaCorporal> medidas) {
        MedidasRequest request = new MedidasRequest();
        request.setData(data);
        medidas.forEach(medida -> request.getValores().put(medida.getTipo(), medida.getValor().stripTrailingZeros()));
        return request;
    }

    public Map<TipoMedida, BigDecimal> preenchidos() {
        Map<TipoMedida, BigDecimal> preenchidos = new EnumMap<>(TipoMedida.class);
        valores.forEach((tipo, valor) -> {
            if (valor != null) {
                preenchidos.put(tipo, valor);
            }
        });
        return preenchidos;
    }

    public boolean temMedidaEmCm() {
        return preenchidos().keySet().stream().anyMatch(TipoMedida::isEmCm);
    }
}
