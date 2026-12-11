package io.github.elistenorio.logbook.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.Errors;
import org.springframework.web.server.ResponseStatusException;

import io.github.elistenorio.logbook.dto.ExercicioRequest;
import io.github.elistenorio.logbook.dto.ExercicioResponse;
import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import io.github.elistenorio.logbook.repository.ExercicioRepository;
import io.github.elistenorio.logbook.repository.SerieRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExercicioService {

    private final ExercicioRepository exercicioRepository;
    private final SerieRepository serieRepository;

    public List<ExercicioResponse> buscar(String texto, GrupoMuscular grupo) {
        String nome = texto == null ? "" : texto.strip();
        List<Exercicio> exercicios = grupo == null
                ? exercicioRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome)
                : exercicioRepository.findByGrupoMuscularAndNomeContainingIgnoreCaseOrderByNomeAsc(grupo, nome);
        return exercicios.stream().map(ExercicioResponse::de).toList();
    }

    public List<GrupoMuscular> gruposEmUso() {
        return exercicioRepository.findGruposMuscularesEmUso().stream().sorted().toList();
    }

    public ExercicioRequest formulario(Long id) {
        return exercicioRepository.findComSecundariosById(id)
                .map(ExercicioRequest::de)
                .orElseThrow(ExercicioService::naoEncontrado);
    }

    public void validar(ExercicioRequest request, Long id, Errors erros) {
        if (!erros.hasFieldErrors("nome") && nomeRepetido(normalizar(request.getNome()), id)) {
            erros.rejectValue("nome", "repetido", "Já existe um exercício com esse nome.");
        }
        if (request.getGrupoMuscular() != null && request.getGruposSecundarios() != null
                && request.getGruposSecundarios().contains(request.getGrupoMuscular())) {
            erros.rejectValue("gruposSecundarios", "igualAoPrincipal", "O grupo principal não pode ser secundário também.");
        }
        if (id != null && request.getTipo() != null && tipoTravado(id, request)) {
            erros.rejectValue("tipo", "comSeries", "Este exercício já tem séries registradas, então o tipo não pode mudar.");
        }
    }

    @Transactional
    public void criar(ExercicioRequest request) {
        Exercicio exercicio = new Exercicio();
        preencher(exercicio, request);
        exercicioRepository.save(exercicio);
    }

    @Transactional
    public void atualizar(Long id, ExercicioRequest request) {
        preencher(exercicioRepository.findById(id).orElseThrow(ExercicioService::naoEncontrado), request);
    }

    @Transactional
    public void excluir(Long id) {
        exercicioRepository.delete(exercicioRepository.findById(id).orElseThrow(ExercicioService::naoEncontrado));
    }

    private boolean tipoTravado(Long id, ExercicioRequest request) {
        return exercicioRepository.findById(id)
                .filter(exercicio -> exercicio.getTipo() != request.getTipo())
                .map(exercicio -> serieRepository.existsByTreinoExercicioExercicioIdAndConcluidaTrue(id))
                .orElse(false);
    }

    private boolean nomeRepetido(String nome, Long id) {
        return id == null
                ? exercicioRepository.existsByNomeIgnoreCase(nome)
                : exercicioRepository.existsByNomeIgnoreCaseAndIdNot(nome, id);
    }

    private void preencher(Exercicio exercicio, ExercicioRequest request) {
        exercicio.setNome(normalizar(request.getNome()));
        exercicio.setGrupoMuscular(request.getGrupoMuscular());
        exercicio.getGruposSecundarios().clear();
        exercicio.getGruposSecundarios().addAll(request.getGruposSecundarios());
        exercicio.setEquipamento(request.getEquipamento());
        exercicio.setTipo(request.getTipo());
    }

    private static String normalizar(String nome) {
        return nome.strip().replaceAll("\\s+", " ");
    }

    private static ResponseStatusException naoEncontrado() {
        return new ResponseStatusException(HttpStatus.NOT_FOUND, "Exercício não encontrado.");
    }
}
