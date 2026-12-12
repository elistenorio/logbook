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
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.repository.IncrementoCargaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AjustesService {

    private static final BigDecimal MINIMO = new BigDecimal("0.5");
    private static final BigDecimal MAXIMO = new BigDecimal("20");

    private final IncrementoCargaRepository incrementoCargaRepository;

    public List<Equipamento> equipamentos() {
        return lista().stream().map(IncrementoCarga::getEquipamento).toList();
    }

    public Map<Equipamento, BigDecimal> incrementos() {
        Map<Equipamento, BigDecimal> incrementos = new EnumMap<>(Equipamento.class);
        incrementoCargaRepository.findAll().forEach(incremento -> incrementos.put(incremento.getEquipamento(), incremento.getValor()));
        return incrementos;
    }

    public AjustesRequest formulario() {
        return AjustesRequest.de(lista());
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
    }

    @Transactional
    public void salvar(AjustesRequest request) {
        incrementoCargaRepository.findAll().forEach(incremento -> {
            BigDecimal valor = request.getIncrementos().get(incremento.getEquipamento());
            if (valor != null) {
                incremento.setValor(valor);
            }
        });
    }

    private List<IncrementoCarga> lista() {
        return incrementoCargaRepository.findAll().stream()
                .sorted(Comparator.comparing(IncrementoCarga::getEquipamento))
                .toList();
    }
}
