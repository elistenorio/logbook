package io.github.elistenorio.logbook.service;

import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.elistenorio.logbook.dto.InicioResponse;
import io.github.elistenorio.logbook.dto.ResumoTreinoResponse;
import io.github.elistenorio.logbook.dto.RotinaResponse;
import io.github.elistenorio.logbook.repository.TreinoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class InicioService {

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private final TreinoRepository treinoRepository;
    private final RotinaService rotinaService;

    public InicioResponse inicio() {
        InicioResponse.EmAndamento emAndamento = treinoRepository.findFirstByFinalizadoEmIsNullOrderByIniciadoEmDesc()
                .map(treino -> {
                    ResumoTreinoResponse resumo = ResumoTreinoResponse.de(treino, Instant.now());
                    String tempo = "Iniciado às " + resumo.inicio().format(HORA) + " · " + resumo.duracao();
                    Long rotinaId = treino.getRotina() == null ? null : treino.getRotina().getId();
                    return new InicioResponse.EmAndamento(treino.getId(), treino.getNome(), tempo, rotinaId);
                })
                .orElse(null);
        List<RotinaResponse> rotinas = rotinaService.listar();
        String hoje = ResumoTreinoResponse.dataPorExtenso(ZonedDateTime.now(ResumoTreinoResponse.FUSO));
        return new InicioResponse(hoje, emAndamento, rotinas.stream().filter(RotinaResponse::principal).toList(),
                !rotinas.isEmpty());
    }
}
