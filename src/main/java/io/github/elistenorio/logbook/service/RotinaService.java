package io.github.elistenorio.logbook.service;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;
import org.springframework.web.server.ResponseStatusException;

import io.github.elistenorio.logbook.dto.ExercicioResponse;
import io.github.elistenorio.logbook.dto.RotinaExercicioRequest;
import io.github.elistenorio.logbook.dto.RotinaRequest;
import io.github.elistenorio.logbook.dto.RotinaResponse;
import io.github.elistenorio.logbook.dto.SeriesPorSemanaResponse;
import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.Rotina;
import io.github.elistenorio.logbook.entity.RotinaExercicio;
import io.github.elistenorio.logbook.repository.ExercicioRepository;
import io.github.elistenorio.logbook.repository.RotinaRepository;
import io.github.elistenorio.logbook.repository.TreinoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RotinaService {

    private static final String NOME_NOVA_ROTINA = "Nova rotina";

    private final RotinaRepository rotinaRepository;
    private final ExercicioRepository exercicioRepository;
    private final TreinoRepository treinoRepository;
    private final AjustesService ajustesService;

    public List<RotinaResponse> listar() {
        Map<Long, Instant> ultimos = treinoRepository.findUltimosPorRotina().stream()
                .collect(Collectors.toMap(TreinoRepository.UltimoTreino::getRotinaId, TreinoRepository.UltimoTreino::getFinalizadoEm));
        return rotinaRepository.findAllByOrderByCriadoEmAscIdAsc().stream()
                .map(rotina -> RotinaResponse.de(rotina, ultimos.get(rotina.getId())))
                .toList();
    }

    public SeriesPorSemanaResponse seriesPorSemana() {
        List<Rotina> principais = rotinaRepository.findAllByOrderByCriadoEmAscIdAsc().stream()
                .filter(Rotina::isPrincipal)
                .toList();
        return SeriesPorSemanaResponse.de(principais, ajustesService.metas());
    }

    public RotinaRequest formulario(Long id) {
        return RotinaRequest.de(buscar(id));
    }

    public Map<Long, ExercicioResponse> exercicios(Long id) {
        Map<Long, ExercicioResponse> exercicios = new LinkedHashMap<>();
        buscar(id).getExercicios().forEach(item -> exercicios.put(item.getId(), ExercicioResponse.de(item.getExercicio())));
        return exercicios;
    }

    public Set<Long> idsDosExercicios(Long id) {
        return buscar(id).getExercicios().stream()
                .map(item -> item.getExercicio().getId())
                .collect(Collectors.toSet());
    }

    public void validar(RotinaRequest request, Long id, Errors erros) {
        if (!erros.hasFieldErrors("nome") && rotinaRepository.existsByNomeIgnoreCaseAndIdNot(normalizar(request.getNome()), id)) {
            erros.rejectValue("nome", "repetido", "Já existe uma rotina com esse nome.");
        }
        List<RotinaExercicioRequest> metas = request.getExercicios();
        for (int i = 0; i < metas.size(); i++) {
            RotinaExercicioRequest meta = metas.get(i);
            String campo = "exercicios[" + i + "].repsMax";
            if (meta.getRepsMin() != null && meta.getRepsMax() != null
                    && meta.getRepsMin() > meta.getRepsMax() && !erros.hasFieldErrors(campo)) {
                erros.rejectValue(campo, "menorQueMinima", "A máxima não pode ser menor que a mínima.");
            }
        }
    }

    @Transactional
    public Long criar() {
        Rotina rotina = new Rotina();
        rotina.setNome(nomeLivre());
        return rotinaRepository.save(rotina).getId();
    }

    @Transactional
    public void salvar(Long id, RotinaRequest request) {
        preencher(buscar(id), request);
    }

    @Transactional
    public void adicionarExercicio(Long id, Long exercicioId) {
        Rotina rotina = buscar(id);
        if (rotina.getExercicios().stream().anyMatch(item -> item.getExercicio().getId().equals(exercicioId))) {
            return;
        }
        Exercicio exercicio = exercicioRepository.findById(exercicioId)
                .orElseThrow(() -> naoEncontrado("Exercício não encontrado."));
        RotinaExercicio item = new RotinaExercicio();
        item.setRotina(rotina);
        item.setExercicio(exercicio);
        item.setOrdem(rotina.getExercicios().size() + 1);
        rotina.getExercicios().add(item);
    }

    @Transactional
    public void mover(Long id, Long rotinaExercicioId, boolean paraCima, RotinaRequest request) {
        Rotina rotina = buscar(id);
        preencher(rotina, request);
        List<RotinaExercicio> itens = rotina.getExercicios();
        int posicao = posicao(itens, rotinaExercicioId);
        int destino = paraCima ? posicao - 1 : posicao + 1;
        if (posicao < 0 || destino < 0 || destino >= itens.size()) {
            return;
        }
        RotinaExercicio atual = itens.get(posicao);
        RotinaExercicio vizinho = itens.get(destino);
        Integer ordem = atual.getOrdem();
        atual.setOrdem(vizinho.getOrdem());
        vizinho.setOrdem(ordem);
    }

    @Transactional
    public void remover(Long id, Long rotinaExercicioId, RotinaRequest request) {
        Rotina rotina = buscar(id);
        preencher(rotina, request);
        List<RotinaExercicio> itens = rotina.getExercicios();
        if (itens.removeIf(item -> item.getId().equals(rotinaExercicioId))) {
            for (int i = 0; i < itens.size(); i++) {
                itens.get(i).setOrdem(i + 1);
            }
        }
    }

    @Transactional
    public void excluir(Long id) {
        rotinaRepository.delete(buscar(id));
    }

    private Rotina buscar(Long id) {
        return rotinaRepository.findComExerciciosById(id).orElseThrow(() -> naoEncontrado("Rotina não encontrada."));
    }

    private String nomeLivre() {
        String nome = NOME_NOVA_ROTINA;
        for (int numero = 2; rotinaRepository.existsByNomeIgnoreCase(nome); numero++) {
            nome = NOME_NOVA_ROTINA + " " + numero;
        }
        return nome;
    }

    private void preencher(Rotina rotina, RotinaRequest request) {
        rotina.setNome(normalizar(request.getNome()));
        rotina.setNotas(request.getNotas() == null || request.getNotas().isBlank() ? null : request.getNotas().strip());
        rotina.setPrincipal(request.isPrincipal());
        Map<Long, RotinaExercicioRequest> metas = request.getExercicios().stream()
                .filter(meta -> meta.getId() != null)
                .collect(Collectors.toMap(RotinaExercicioRequest::getId, Function.identity(), (primeira, outra) -> primeira));
        for (RotinaExercicio item : rotina.getExercicios()) {
            RotinaExercicioRequest meta = metas.get(item.getId());
            if (meta != null) {
                item.setSeriesAlvo(meta.getSeriesAlvo());
                item.setRepsMin(meta.getRepsMin());
                item.setRepsMax(meta.getRepsMax());
                item.setDescansoSeg(meta.getDescansoSeg());
            }
        }
    }

    private static int posicao(List<RotinaExercicio> itens, Long rotinaExercicioId) {
        for (int i = 0; i < itens.size(); i++) {
            if (itens.get(i).getId().equals(rotinaExercicioId)) {
                return i;
            }
        }
        return -1;
    }

    private static String normalizar(String nome) {
        return nome.strip().replaceAll("\\s+", " ");
    }

    private static ResponseStatusException naoEncontrado(String mensagem) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
    }
}
