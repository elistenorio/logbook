package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import io.github.elistenorio.logbook.entity.IncrementoCarga;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AjustesRequest {

    private Map<Equipamento, BigDecimal> incrementos = new EnumMap<>(Equipamento.class);

    public static AjustesRequest de(List<IncrementoCarga> incrementos) {
        AjustesRequest request = new AjustesRequest();
        incrementos.forEach(incremento -> request.incrementos.put(incremento.getEquipamento(),
                incremento.getValor().stripTrailingZeros()));
        return request;
    }
}
