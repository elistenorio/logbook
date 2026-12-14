package io.github.elistenorio.logbook.service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;

import io.github.elistenorio.logbook.dto.AjustesRequest;
import io.github.elistenorio.logbook.entity.IncrementoCarga;
import io.github.elistenorio.logbook.entity.MetaSeries;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import io.github.elistenorio.logbook.repository.IncrementoCargaRepository;
import io.github.elistenorio.logbook.repository.MetaSeriesRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AjustesService {

    private static final BigDecimal MINIMO = new BigDecimal("0.5");
    private static final BigDecimal MAXIMO = new BigDecimal("20");
    private static final int META_MINIMA = 1;
    private static final int META_MAXIMA = 40;

    private final IncrementoCargaRepository incrementoCargaRepository;
    private final MetaSeriesRepository metaSeriesRepository;

    public List<Equipamento> equipamentos() {
        return lista().stream().map(IncrementoCarga::getEquipamento).toList();
    }

    public Map<Equipamento, BigDecimal> incrementos() {
        Map<Equipamento, BigDecimal> incrementos = new EnumMap<>(Equipamento.class);
        incrementoCargaRepository.findAll().forEach(incremento -> incrementos.put(incremento.getEquipamento(), incremento.getValor()));
        return incrementos;
    }

    public AjustesRequest formulario() {
        return AjustesRequest.de(lista(), listaDeMetas());
    }

    public List<GrupoMuscular> grupos() {
        return listaDeMetas().stream().map(MetaSeries::getGrupoMuscular).toList();
    }

    public Map<GrupoMuscular, Integer> metas() {
        Map<GrupoMuscular, Integer> metas = new EnumMap<>(GrupoMuscular.class);
        metaSeriesRepository.findAll().forEach(meta -> metas.put(meta.getGrupoMuscular(), meta.getSeries()));
        return metas;
    }

    public boolean temErroNasMetas(Errors erros) {
        return erros.getFieldErrors().stream().anyMatch(erro -> erro.getField().startsWith("metas["));
    }

    public void validar(AjustesRequest request, Errors erros) {
        for (Equipamento equipamento : equipamentos()) {
            String campo = "incrementos[" + equipamento + "]";
            if (erros.hasFieldErrors(campo)) {
                continue;
            }
            BigDecimal valor = request.getIncrementos().get(equipamento);
            if (valor == null) {
                erros.rejectValue(campo, "vazio", "Informe o incremento.");
            } else if (valor.compareTo(MINIMO) < 0 || valor.compareTo(MAXIMO) > 0) {
                erros.rejectValue(campo, "faixa", "Use de 0,5 a 20 kg.");
            } else if (valor.stripTrailingZeros().scale() > 2) {
                erros.rejectValue(campo, "casas", "Use até 2 casas decimais.");
            }
        }
        validarMetas(request, erros);
    }

    private void validarMetas(AjustesRequest request, Errors erros) {
        for (GrupoMuscular grupo : grupos()) {
            String campo = "metas[" + grupo + "]";
            if (erros.hasFieldErrors(campo)) {
                continue;
            }
            Integer valor = request.getMetas().get(grupo);
            if (valor == null) {
                erros.rejectValue(campo, "vazio", "Informe a meta.");
            } else if (valor < META_MINIMA || valor > META_MAXIMA) {
                erros.rejectValue(campo, "faixa", "Use de 1 a 40 séries.");
            }
        }
    }

    @Transactional
    public void salvar(AjustesRequest request) {
        incrementoCargaRepository.findAll().forEach(incremento -> {
            BigDecimal valor = request.getIncrementos().get(incremento.getEquipamento());
            if (valor != null) {
                incremento.setValor(valor);
            }
        });
        metaSeriesRepository.findAll().forEach(meta -> {
            Integer valor = request.getMetas().get(meta.getGrupoMuscular());
            if (valor != null) {
                meta.setSeries(valor);
            }
        });
    }

    private List<IncrementoCarga> lista() {
        return incrementoCargaRepository.findAll().stream()
                .sorted(Comparator.comparing(IncrementoCarga::getEquipamento))
                .toList();
    }

    private List<MetaSeries> listaDeMetas() {
        return metaSeriesRepository.findAll().stream()
                .sorted(Comparator.comparing(MetaSeries::getGrupoMuscular))
                .toList();
    }
}
