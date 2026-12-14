package io.github.elistenorio.logbook.dto;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import io.github.elistenorio.logbook.entity.IncrementoCarga;
import io.github.elistenorio.logbook.entity.MetaSeries;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AjustesRequest {

    private Map<Equipamento, BigDecimal> incrementos = new EnumMap<>(Equipamento.class);

    private Map<GrupoMuscular, Integer> metas = new EnumMap<>(GrupoMuscular.class);

    public static AjustesRequest de(List<IncrementoCarga> incrementos, List<MetaSeries> metas) {
        AjustesRequest request = new AjustesRequest();
        incrementos.forEach(incremento -> request.incrementos.put(incremento.getEquipamento(),
                incremento.getValor().stripTrailingZeros()));
        metas.forEach(meta -> request.metas.put(meta.getGrupoMuscular(), meta.getSeries()));
        return request;
    }

    public String resumoDasMetas() {
        int menor = metas.values().stream().filter(valor -> valor != null).mapToInt(Integer::intValue).min().orElse(0);
        int maior = metas.values().stream().filter(valor -> valor != null).mapToInt(Integer::intValue).max().orElse(0);
        String musculos = metas.size() + (metas.size() == 1 ? " músculo" : " músculos");
        return menor == maior
                ? "Meta de " + menor + " séries em " + musculos
                : "Metas de " + menor + " a " + maior + " séries em " + musculos;
    }
}
