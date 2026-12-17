package io.github.elistenorio.logbook.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.time.ZonedDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;
import org.springframework.web.server.ResponseStatusException;

import io.github.elistenorio.logbook.dto.ConcluirEdicaoRequest;
import io.github.elistenorio.logbook.dto.FinalizarRequest;
import io.github.elistenorio.logbook.dto.HistoricoResponse;
import io.github.elistenorio.logbook.dto.HorarioRequest;
import io.github.elistenorio.logbook.dto.ResumoTreinoResponse;
import io.github.elistenorio.logbook.dto.SerieRequest;
import io.github.elistenorio.logbook.dto.TreinoResponse;
import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.Rotina;
import io.github.elistenorio.logbook.entity.RotinaExercicio;
import io.github.elistenorio.logbook.entity.Serie;
import io.github.elistenorio.logbook.entity.Treino;
import io.github.elistenorio.logbook.entity.TreinoExercicio;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.entity.enums.TipoExercicio;
import io.github.elistenorio.logbook.repository.ExercicioRepository;
import io.github.elistenorio.logbook.repository.RotinaRepository;
import io.github.elistenorio.logbook.repository.SerieRepository;
import io.github.elistenorio.logbook.repository.TreinoExercicioRepository;
import io.github.elistenorio.logbook.repository.TreinoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class TreinoService {

    private static final String NOME_TREINO_LIVRE = "Treino livre";
    private static final Set<Equipamento> PESO_LIVRE = Set.of(Equipamento.BARRA, Equipamento.HALTER);

    private final TreinoRepository treinoRepository;
    private final SerieRepository serieRepository;
    private final RotinaRepository rotinaRepository;
    private final ExercicioRepository exercicioRepository;
    private final TreinoExercicioRepository treinoExercicioRepository;
    private final AjustesService ajustesService;

    public record LocalDaSerie(Long treinoId, Long treinoExercicioId) {
    }

    private record Progressao(BigDecimal peso, int reps) {
    }

    @Transactional
    public Long iniciar(Long rotinaId) {
        return treinoRepository.findFirstByFinalizadoEmIsNullOrderByIniciadoEmDesc()
                .map(Treino::getId)
                .orElseGet(() -> treinoRepository.save(novoTreino(rotinaId)).getId());
    }

    public TreinoResponse detalhe(Long id) {
        Treino treino = buscar(id);
        Map<Equipamento, BigDecimal> incrementos = ajustesService.incrementos();
        Map<Long, List<Serie>> anteriores = new HashMap<>();
        Map<Long, TreinoResponse.Sugestao> sugestoes = new HashMap<>();
        treino.getExercicios().forEach(item -> {
            List<Serie> anterior = anterior(item);
            anteriores.put(item.getId(), anterior);
            progressao(item, anterior, incrementos)
                    .ifPresent(progressao -> sugestoes.put(item.getId(), TreinoResponse.Sugestao.de(progressao.peso(), progressao.reps())));
        });
        return TreinoResponse.de(treino, Instant.now(), anteriores, sugestoes);
    }

    public Set<Long> idsDosExercicios(Long id) {
        return buscar(id).getExercicios().stream()
                .filter(item -> item.getExercicio() != null)
                .map(item -> item.getExercicio().getId())
                .collect(Collectors.toSet());
    }

    @Transactional
    public void adicionarExercicio(Long id, Long exercicioId) {
        Treino treino = buscar(id);
        if (treino.getExercicios().stream()
                .anyMatch(item -> item.getExercicio() != null && item.getExercicio().getId().equals(exercicioId))) {
            return;
        }
        Exercicio exercicio = exercicioRepository.findById(exercicioId)
                .orElseThrow(() -> naoEncontrado("Exercício não encontrado."));
        TreinoExercicio item = novoItem(treino, exercicio);
        int series = Math.max(1, anterior(item).size());
        for (int i = 0; i < series; i++) {
            novaSerie(item);
        }
        treino.getExercicios().add(item);
    }

    @Transactional
    public void reordenar(Long id, List<Long> ordem) {
        List<TreinoExercicio> itens = buscar(id).getExercicios();
        boolean mesmosItens = ordem != null && ordem.size() == itens.size()
                && Set.copyOf(ordem).equals(itens.stream().map(TreinoExercicio::getId).collect(Collectors.toSet()));
        if (!mesmosItens) {
            return;
        }
        for (TreinoExercicio item : itens) {
            item.setOrdem(ordem.indexOf(item.getId()) + 1);
        }
        itens.sort(Comparator.comparing(TreinoExercicio::getOrdem));
    }

    @Transactional
    public void removerExercicio(Long id, Long treinoExercicioId) {
        List<TreinoExercicio> itens = buscar(id).getExercicios();
        if (itens.removeIf(item -> item.getId().equals(treinoExercicioId))) {
            for (int i = 0; i < itens.size(); i++) {
                itens.get(i).setOrdem(i + 1);
            }
        }
    }

    @Transactional
    public void adicionarSerie(Long id, Long treinoExercicioId) {
        TreinoExercicio item = buscar(id).getExercicios().stream()
                .filter(exercicio -> exercicio.getId().equals(treinoExercicioId))
                .findFirst()
                .orElseThrow(() -> naoEncontrado("Exercício do treino não encontrado."));
        novaSerie(item);
    }

    public LocalDaSerie local(Long serieId) {
        return local(buscarSerie(serieId));
    }

    public void completar(Long serieId, SerieRequest request) {
        Serie serie = buscarSerie(serieId);
        if (emEdicao(serie)) {
            return;
        }
        List<Serie> anterior = anterior(serie.getTreinoExercicio());
        if (request.getPeso() == null && request.getReps() == null) {
            Optional<Progressao> progressao = progressao(serie.getTreinoExercicio(), anterior, ajustesService.incrementos());
            if (progressao.isPresent()) {
                request.setPeso(progressao.get().peso());
                request.setReps(progressao.get().reps());
                return;
            }
        }
        if (serie.getOrdem() > anterior.size()) {
            return;
        }
        Serie referencia = anterior.get(serie.getOrdem() - 1);
        if (serie.getTreinoExercicio().getTipo() == TipoExercicio.DISTANCIA_TEMPO) {
            if (request.getDistanciaKm() == null && request.getDuracaoMin() == null) {
                request.setDistanciaKm(referencia.getDistanciaM() == null ? null
                        : BigDecimal.valueOf(referencia.getDistanciaM()).divide(BigDecimal.valueOf(1000), 2, RoundingMode.HALF_UP));
                request.setDuracaoMin(referencia.getDuracaoSeg() == null ? null : referencia.getDuracaoSeg() / 60);
            }
        } else if (request.getPeso() == null && request.getReps() == null) {
            request.setPeso(referencia.getPeso());
            request.setReps(referencia.getReps());
        }
    }

    public void validarSerie(Long serieId, SerieRequest request, Errors erros) {
        Serie serie = buscarSerie(serieId);
        if (emEdicao(serie) && vazia(request) && !erros.hasErrors()) {
            return;
        }
        if (serie.getTreinoExercicio().getTipo() == TipoExercicio.DISTANCIA_TEMPO) {
            if (request.getDistanciaKm() == null && request.getDuracaoMin() == null && !erros.hasErrors()) {
                erros.rejectValue("duracaoMin", "vazia", "Informe a distância ou o tempo.");
            }
        } else if (request.getReps() == null && !erros.hasFieldErrors("reps")) {
            erros.rejectValue("reps", "vazia", "Informe as repetições.");
        }
    }

    @Transactional
    public LocalDaSerie salvarSerie(Long serieId, SerieRequest request) {
        Serie serie = buscarSerie(serieId);
        if (serie.getTreinoExercicio().getTipo() == TipoExercicio.DISTANCIA_TEMPO) {
            serie.setDistanciaM(request.getDistanciaKm() == null ? null
                    : request.getDistanciaKm().multiply(BigDecimal.valueOf(1000)).setScale(0, RoundingMode.HALF_UP).intValueExact());
            serie.setDuracaoSeg(request.getDuracaoMin() == null ? null : request.getDuracaoMin() * 60);
        } else {
            serie.setPeso(request.getPeso());
            serie.setReps(request.getReps());
        }
        boolean feita = !emEdicao(serie) || preenchida(serie);
        serie.setConcluida(feita);
        serie.setConcluidaEm(feita ? Instant.now() : null);
        return local(serie);
    }

    /** No treino em edição não há check: a série preenchida conta como feita e a vazia sai ao concluir. */
    private static boolean emEdicao(Serie serie) {
        return serie.getTreinoExercicio().getTreino().getFinalizadoEm() != null;
    }

    private static boolean vazia(SerieRequest request) {
        return request.getPeso() == null && request.getReps() == null
                && request.getDistanciaKm() == null && request.getDuracaoMin() == null;
    }

    private static boolean preenchida(Serie serie) {
        return serie.getTreinoExercicio().getTipo() == TipoExercicio.DISTANCIA_TEMPO
                ? serie.getDistanciaM() != null || serie.getDuracaoSeg() != null
                : serie.getReps() != null;
    }

    @Transactional
    public LocalDaSerie desfazerSerie(Long serieId) {
        Serie serie = buscarSerie(serieId);
        serie.setConcluida(false);
        serie.setConcluidaEm(null);
        return local(serie);
    }

    @Transactional
    public LocalDaSerie removerSerie(Long serieId) {
        Serie serie = buscarSerie(serieId);
        LocalDaSerie local = local(serie);
        List<Serie> series = serie.getTreinoExercicio().getSeries();
        series.remove(serie);
        for (int i = 0; i < series.size(); i++) {
            series.get(i).setOrdem(i + 1);
        }
        return local;
    }

    @Transactional
    public void descartar(Long id) {
        treinoRepository.delete(buscarEmAndamento(id));
    }

    public List<HistoricoResponse> historico() {
        return HistoricoResponse.de(treinoRepository.findTop30ByFinalizadoEmIsNotNullOrderByIniciadoEmDesc());
    }

    public List<ResumoTreinoResponse> doMes(YearMonth mes) {
        Instant inicio = mes.atDay(1).atStartOfDay(ResumoTreinoResponse.FUSO).toInstant();
        Instant fim = mes.plusMonths(1).atDay(1).atStartOfDay(ResumoTreinoResponse.FUSO).toInstant();
        return treinoRepository.findFinalizadosEntre(inicio, fim).stream()
                .map(treino -> ResumoTreinoResponse.de(treino, treino.getFinalizadoEm()))
                .toList();
    }

    public boolean temSeriePreenchida(Long id) {
        return buscar(id).getExercicios().stream()
                .flatMap(item -> item.getSeries().stream())
                .anyMatch(TreinoService::preenchida);
    }

    public boolean finalizado(Long id) {
        return treinoRepository.findById(id)
                .map(treino -> treino.getFinalizadoEm() != null)
                .orElseThrow(() -> naoEncontrado("Treino não encontrado."));
    }

    public ResumoTreinoResponse resumo(Long id) {
        Treino treino = buscar(id);
        return ResumoTreinoResponse.de(treino, treino.getFinalizadoEm() != null ? treino.getFinalizadoEm() : Instant.now());
    }

    public FinalizarRequest formulario(Long id) {
        Treino treino = buscar(id);
        ZonedDateTime inicio = treino.getIniciadoEm().atZone(ResumoTreinoResponse.FUSO);
        ZonedDateTime fim = (treino.getFinalizadoEm() != null ? treino.getFinalizadoEm() : Instant.now())
                .atZone(ResumoTreinoResponse.FUSO);
        FinalizarRequest formulario = new FinalizarRequest();
        formulario.setData(inicio.toLocalDate());
        formulario.setInicio(inicio.toLocalTime().truncatedTo(ChronoUnit.MINUTES));
        formulario.setFim(fim.toLocalTime().truncatedTo(ChronoUnit.MINUTES));
        formulario.setNotas(treino.getNotas());
        return formulario;
    }

    public void validarHorario(HorarioRequest request, Errors erros) {
        if (erros.hasFieldErrors("data") || erros.hasFieldErrors("inicio") || erros.hasFieldErrors("fim")) {
            return;
        }
        if (request.getFim().isBefore(request.getInicio())) {
            erros.rejectValue("fim", "antesDoInicio", "O fim não pode ser antes do início.");
        } else if (momento(request.getData(), request.getFim()).isAfter(Instant.now())) {
            erros.rejectValue("fim", "noFuturo", "O fim não pode ser no futuro.");
        }
    }

    public ResumoTreinoResponse feito(Long id) {
        Treino treino = buscarFinalizado(id);
        return ResumoTreinoResponse.de(treino, treino.getFinalizadoEm());
    }

    public ConcluirEdicaoRequest edicao(Long id) {
        return ConcluirEdicaoRequest.de(buscar(id));
    }

    @Transactional
    public void finalizar(Long id, FinalizarRequest request) {
        Treino treino = buscar(id);
        tirarSeriesNaoConcluidas(treino);
        treino.setNotas(limparNotas(request.getNotas()));
        mudarHorario(treino, request);
    }

    @Transactional
    public void concluirEdicao(Long id, ConcluirEdicaoRequest request) {
        Treino treino = buscarFinalizado(id);
        treino.getExercicios().forEach(item -> item.getSeries().forEach(serie -> serie.setConcluida(preenchida(serie))));
        tirarSeriesNaoConcluidas(treino);
        treino.setNotas(limparNotas(request.getNotas()));
    }

    private static void tirarSeriesNaoConcluidas(Treino treino) {
        List<TreinoExercicio> itens = treino.getExercicios();
        for (TreinoExercicio item : itens) {
            item.getSeries().removeIf(serie -> !serie.isConcluida());
            for (int i = 0; i < item.getSeries().size(); i++) {
                item.getSeries().get(i).setOrdem(i + 1);
            }
        }
        itens.removeIf(item -> item.getSeries().isEmpty());
        if (itens.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Conclua pelo menos uma série para finalizar o treino.");
        }
        for (int i = 0; i < itens.size(); i++) {
            itens.get(i).setOrdem(i + 1);
        }
    }

    private static String limparNotas(String notas) {
        return notas == null || notas.isBlank() ? null : notas.strip();
    }

    @Transactional
    public void mudarHorario(Long id, HorarioRequest request) {
        mudarHorario(buscarFinalizado(id), request);
    }

    private static void mudarHorario(Treino treino, HorarioRequest request) {
        treino.setIniciadoEm(momento(request.getData(), request.getInicio()));
        treino.setFinalizadoEm(momento(request.getData(), request.getFim()));
    }

    private static Instant momento(LocalDate data, LocalTime hora) {
        return ZonedDateTime.of(data, hora, ResumoTreinoResponse.FUSO).toInstant();
    }

    @Transactional
    public void excluir(Long id) {
        treinoRepository.delete(buscarFinalizado(id));
    }

    private Optional<Progressao> progressao(TreinoExercicio item, List<Serie> anterior, Map<Equipamento, BigDecimal> incrementos) {
        Exercicio exercicio = item.getExercicio();
        if (exercicio == null || item.getTipo() == TipoExercicio.DISTANCIA_TEMPO || anterior.isEmpty()) {
            return Optional.empty();
        }
        BigDecimal incremento = incrementos.get(exercicio.getEquipamento());
        Integer topo = item.getRepsMax() != null ? item.getRepsMax() : item.getRepsMin();
        Integer base = item.getRepsMin() != null ? item.getRepsMin() : item.getRepsMax();
        if (incremento == null || topo == null) {
            return Optional.empty();
        }
        boolean bateuAMeta = anterior.stream().allMatch(serie -> serie.getReps() != null && serie.getReps() >= topo);
        Optional<BigDecimal> maiorPeso = anterior.stream()
                .map(Serie::getPeso)
                .filter(peso -> peso != null && peso.signum() > 0)
                .max(BigDecimal::compareTo);
        if (!bateuAMeta || maiorPeso.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(new Progressao(maiorPeso.get().add(incremento), base));
    }

    private List<Serie> anterior(TreinoExercicio item) {
        Exercicio exercicio = item.getExercicio();
        if (exercicio == null) {
            return List.of();
        }
        Rotina rotina = item.getTreino().getRotina();
        Instant inicio = item.getTreino().getIniciadoEm();
        Optional<TreinoExercicio> anterior;
        if (rotina != null) {
            anterior = treinoExercicioRepository
                    .findFirstByExercicioIdAndTreinoRotinaIdAndTreinoFinalizadoEmIsNotNullAndTreinoIniciadoEmBeforeAndSeriesConcluidaTrueOrderByTreinoIniciadoEmDesc(
                            exercicio.getId(), rotina.getId(), inicio);
        } else if (PESO_LIVRE.contains(exercicio.getEquipamento())) {
            anterior = treinoExercicioRepository
                    .findFirstByExercicioIdAndTreinoFinalizadoEmIsNotNullAndTreinoIniciadoEmBeforeAndSeriesConcluidaTrueOrderByTreinoIniciadoEmDesc(
                            exercicio.getId(), inicio);
        } else {
            anterior = Optional.empty();
        }
        return anterior.map(TreinoExercicio::getSeries).orElse(List.of()).stream()
                .filter(Serie::isConcluida)
                .toList();
    }

    private Treino novoTreino(Long rotinaId) {
        Treino treino = new Treino();
        if (rotinaId == null) {
            treino.setNome(NOME_TREINO_LIVRE);
            return treino;
        }
        Rotina rotina = rotinaRepository.findComExerciciosById(rotinaId)
                .orElseThrow(() -> naoEncontrado("Rotina não encontrada."));
        treino.setRotina(rotina);
        treino.setNome(rotina.getNome());
        for (RotinaExercicio meta : rotina.getExercicios()) {
            TreinoExercicio item = novoItem(treino, meta.getExercicio());
            item.setRepsMin(meta.getRepsMin());
            item.setRepsMax(meta.getRepsMax());
            item.setDescansoSeg(meta.getDescansoSeg());
            for (int i = 0; i < meta.getSeriesAlvo(); i++) {
                novaSerie(item);
            }
            treino.getExercicios().add(item);
        }
        return treino;
    }

    private static TreinoExercicio novoItem(Treino treino, Exercicio exercicio) {
        TreinoExercicio item = new TreinoExercicio();
        item.setTreino(treino);
        item.setExercicio(exercicio);
        item.setNome(exercicio.getNome());
        item.setTipo(exercicio.getTipo());
        item.setOrdem(treino.getExercicios().size() + 1);
        return item;
    }

    private static void novaSerie(TreinoExercicio item) {
        Serie serie = new Serie();
        serie.setTreinoExercicio(item);
        serie.setOrdem(item.getSeries().size() + 1);
        item.getSeries().add(serie);
    }

    private Treino buscar(Long id) {
        return treinoRepository.findComExerciciosById(id)
                .orElseThrow(() -> naoEncontrado("Treino não encontrado."));
    }

    private Treino buscarEmAndamento(Long id) {
        return treinoRepository.findComExerciciosById(id)
                .filter(treino -> treino.getFinalizadoEm() == null)
                .orElseThrow(() -> naoEncontrado("Treino não encontrado."));
    }

    private Treino buscarFinalizado(Long id) {
        return treinoRepository.findComExerciciosById(id)
                .filter(treino -> treino.getFinalizadoEm() != null)
                .orElseThrow(() -> naoEncontrado("Treino não encontrado."));
    }

    private Serie buscarSerie(Long serieId) {
        return serieRepository.findById(serieId)
                .orElseThrow(() -> naoEncontrado("Série não encontrada."));
    }

    private static LocalDaSerie local(Serie serie) {
        TreinoExercicio item = serie.getTreinoExercicio();
        return new LocalDaSerie(item.getTreino().getId(), item.getId());
    }

    private static ResponseStatusException naoEncontrado(String mensagem) {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, mensagem);
    }
}
