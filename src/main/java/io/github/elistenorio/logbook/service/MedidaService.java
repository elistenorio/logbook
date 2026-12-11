package io.github.elistenorio.logbook.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.BindingResult;
import org.springframework.web.server.ResponseStatusException;

import io.github.elistenorio.logbook.dto.CorpoResponse;
import io.github.elistenorio.logbook.dto.MedidasRequest;
import io.github.elistenorio.logbook.dto.ResumoTreinoResponse;
import io.github.elistenorio.logbook.entity.MedidaCorporal;
import io.github.elistenorio.logbook.entity.enums.TipoMedida;
import io.github.elistenorio.logbook.repository.MedidaCorporalRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MedidaService {

    private final MedidaCorporalRepository medidaRepository;

    public LocalDate hoje() {
        return LocalDate.now(ResumoTreinoResponse.FUSO);
    }

    public CorpoResponse pagina(String chave, String codigoPeriodo) {
        CorpoResponse.Periodo periodo = CorpoResponse.Periodo.doCodigo(codigoPeriodo);
        Set<TipoMedida> registrados = Set.copyOf(medidaRepository.findTiposRegistrados());
        List<String> chaves = Arrays.stream(TipoMedida.values())
                .filter(registrados::contains)
                .map(TipoMedida::getChave)
                .distinct()
                .toList();
        if (chaves.isEmpty()) {
            return CorpoResponse.semMedidas();
        }
        String escolhida = chaves.contains(chave) ? chave : chaves.getFirst();
        List<MedidaCorporal> medidas = medidaRepository.findByTipoInOrderByDataAsc(TipoMedida.daChave(escolhida));
        return CorpoResponse.de(chaves, escolhida, periodo, medidas, hoje());
    }

    public MedidasRequest novo() {
        LocalDate hoje = hoje();
        return MedidasRequest.de(hoje, medidaRepository.findByData(hoje));
    }

    public MedidasRequest dia(LocalDate data) {
        return MedidasRequest.de(data, buscarDia(data));
    }

    public void validar(MedidasRequest request, BindingResult resultado) {
        if (request.getData() != null && request.getData().isAfter(hoje())) {
            resultado.rejectValue("data", "futuro", "Use uma data até hoje.");
        }
        Map<TipoMedida, BigDecimal> preenchidos = request.preenchidos();
        preenchidos.forEach((tipo, valor) -> {
            String campo = "valores[" + tipo.name() + "]";
            if (resultado.hasFieldErrors(campo)) {
                return;
            }
            if (valor.compareTo(BigDecimal.valueOf(tipo.getMinimo())) < 0
                    || valor.compareTo(BigDecimal.valueOf(tipo.getMaximo())) > 0) {
                resultado.rejectValue(campo, "faixa", tipo.getFaixa());
            } else if (valor.stripTrailingZeros().scale() > 2) {
                resultado.rejectValue(campo, "casas", "Use até 2 casas decimais.");
            }
        });
        boolean temErroEmValor = resultado.getFieldErrors().stream().anyMatch(erro -> erro.getField().startsWith("valores"));
        if (preenchidos.isEmpty() && !temErroEmValor) {
            resultado.reject("vazio", "Preencha pelo menos uma medida.");
        }
    }

    @Transactional
    public void registrar(MedidasRequest request) {
        request.preenchidos().forEach((tipo, valor) -> gravar(request.getData(), tipo, valor));
    }

    @Transactional
    public void salvarDia(LocalDate original, MedidasRequest request) {
        List<MedidaCorporal> existentes = buscarDia(original);
        Map<TipoMedida, BigDecimal> preenchidos = request.preenchidos();
        boolean mudouDeDia = !original.equals(request.getData());
        List<MedidaCorporal> remover = existentes.stream()
                .filter(medida -> mudouDeDia || !preenchidos.containsKey(medida.getTipo()))
                .toList();
        medidaRepository.deleteAll(remover);
        medidaRepository.flush();
        preenchidos.forEach((tipo, valor) -> gravar(request.getData(), tipo, valor));
    }

    @Transactional
    public void excluirDia(LocalDate data) {
        medidaRepository.deleteAll(buscarDia(data));
    }

    public boolean temErroEmCm(BindingResult resultado) {
        Set<String> campos = TipoMedida.emCm().stream()
                .map(tipo -> "valores[" + tipo.name() + "]")
                .collect(Collectors.toSet());
        return resultado.getFieldErrors().stream().anyMatch(erro -> campos.contains(erro.getField()));
    }

    private void gravar(LocalDate data, TipoMedida tipo, BigDecimal valor) {
        MedidaCorporal medida = medidaRepository.findByDataAndTipo(data, tipo)
                .orElseGet(() -> new MedidaCorporal(data, tipo));
        medida.setValor(valor);
        medidaRepository.save(medida);
    }

    private List<MedidaCorporal> buscarDia(LocalDate data) {
        List<MedidaCorporal> medidas = medidaRepository.findByData(data);
        if (medidas.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return medidas;
    }
}
