package io.github.elistenorio.logbook.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.elistenorio.logbook.entity.Exercicio;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import io.github.elistenorio.logbook.repository.ExercicioRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ExercicioService {

    private final ExercicioRepository exercicioRepository;

    public List<Exercicio> buscar(String texto, GrupoMuscular grupo) {
        String nome = texto == null ? "" : texto.strip();
        if (grupo == null) {
            return exercicioRepository.findByNomeContainingIgnoreCaseOrderByNomeAsc(nome);
        }
        return exercicioRepository.findByGrupoMuscularAndNomeContainingIgnoreCaseOrderByNomeAsc(grupo, nome);
    }

    public List<GrupoMuscular> gruposEmUso() {
        return exercicioRepository.findGruposMuscularesEmUso().stream().sorted().toList();
    }
}
