package io.github.elistenorio.logbook.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.context.MessageSource;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import io.github.elistenorio.logbook.dto.ConcluirEdicaoRequest;
import io.github.elistenorio.logbook.dto.FinalizarRequest;
import io.github.elistenorio.logbook.dto.HorarioRequest;
import io.github.elistenorio.logbook.dto.ResumoTreinoResponse;
import io.github.elistenorio.logbook.dto.SerieRequest;
import io.github.elistenorio.logbook.dto.TreinoResponse;
import io.github.elistenorio.logbook.dto.TreinoResponse.ExercicioDoTreino;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import io.github.elistenorio.logbook.service.ExercicioService;
import io.github.elistenorio.logbook.service.TreinoService;
import io.github.elistenorio.logbook.service.TreinoService.LocalDaSerie;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class TreinoController {

    private final TreinoService treinoService;
    private final ExercicioService exercicioService;
    private final MessageSource mensagens;

    private static final String HTMX = "HX-Request";

    @GetMapping("/treinos")
    public String historico(Model model) {
        model.addAttribute("meses", treinoService.historico());
        return "treinos/historico";
    }

    @PostMapping("/treinos")
    public String iniciar(@RequestParam(required = false) Long rotinaId) {
        return "redirect:/treinos/" + treinoService.iniciar(rotinaId);
    }

    @GetMapping("/treinos/{id}")
    public String treino(@PathVariable Long id, @RequestParam(required = false) String de, Model model) {
        if (treinoService.finalizado(id)) {
            model.addAttribute("treino", treinoService.feito(id));
            model.addAttribute("volta", "perfil".equals(de) ? "/perfil" : "/treinos");
            return "treinos/detalhe";
        }
        return pagina(model, id);
    }

    @GetMapping("/treinos/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        if (!treinoService.finalizado(id)) {
            return "redirect:/treinos/" + id;
        }
        return pagina(model, id);
    }

    @GetMapping("/treinos/{id}/finalizar")
    public String resumo(@PathVariable Long id, Model model) {
        model.addAttribute("form", treinoService.formulario(id));
        return paginaResumo(model, id);
    }

    @PostMapping("/treinos/{id}/finalizar")
    public String finalizar(@PathVariable Long id, @Valid @ModelAttribute("form") FinalizarRequest request,
                            BindingResult resultado, Model model) {
        treinoService.validarHorario(request, resultado);
        if (resultado.hasErrors()) {
            return paginaResumo(model, id);
        }
        treinoService.finalizar(id, request);
        return "redirect:/treinos/" + id;
    }

    @PostMapping("/treinos/{id}/horario")
    public String mudarHorario(@PathVariable Long id, @Valid @ModelAttribute("form") HorarioRequest request,
                               BindingResult resultado,
                               @RequestHeader(value = HTMX, required = false) String htmx, Model model) {
        treinoService.validarHorario(request, resultado);
        if (!resultado.hasErrors()) {
            treinoService.mudarHorario(id, request);
        }
        if (htmx != null) {
            return respostaHorario(model, id);
        }
        return resultado.hasErrors() ? pagina(model, id) : "redirect:/treinos/" + id + "/editar";
    }

    @PostMapping("/treinos/{id}/concluir-edicao")
    public String concluirEdicao(@PathVariable Long id, @Valid @ModelAttribute("edicao") ConcluirEdicaoRequest request,
                                 BindingResult resultado, Model model) {
        if (resultado.hasErrors()) {
            return pagina(model, id);
        }
        if (!treinoService.resumo(id).temSeries()) {
            return "redirect:/treinos/" + id + "/finalizar";
        }
        treinoService.concluirEdicao(id, request);
        return "redirect:/treinos/" + id;
    }

    @PostMapping("/treinos/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        treinoService.excluir(id);
        return "redirect:/treinos";
    }

    @GetMapping("/treinos/{id}/adicionar")
    public String adicionar(@PathVariable Long id,
                            @RequestParam(required = false) String q,
                            @RequestParam(required = false) GrupoMuscular grupo,
                            @RequestHeader(value = HTMX, required = false) String htmx,
                            Model model) {
        escolha(model, id, q, grupo);
        if (htmx != null) {
            model.addAttribute("painel", true);
            return "escolher-exercicio :: conteudo";
        }
        return "escolher-exercicio";
    }

    @PostMapping("/treinos/{id}/exercicios")
    public String adicionarExercicio(@PathVariable Long id, @RequestParam Long exercicioId,
                                     @RequestParam(required = false) String q,
                                     @RequestParam(required = false) GrupoMuscular grupo,
                                     @RequestHeader(value = HTMX, required = false) String htmx,
                                     Model model) {
        treinoService.adicionarExercicio(id, exercicioId);
        if (htmx != null) {
            escolha(model, id, q, grupo);
            model.addAttribute("painel", true);
            model.addAttribute("treino", treinoService.detalhe(id));
            return "escolher-exercicio :: resposta-adicionar";
        }
        String volta = UriComponentsBuilder.fromPath("/treinos/{id}/adicionar")
                .queryParamIfPresent("q", Optional.ofNullable(q).filter(texto -> !texto.isBlank()))
                .queryParamIfPresent("grupo", Optional.ofNullable(grupo))
                .fragment("exercicio-" + exercicioId)
                .encode()
                .buildAndExpand(id)
                .toUriString();
        return "redirect:" + volta;
    }

    @PostMapping("/treinos/{id}/exercicios/ordem")
    public String reordenar(@PathVariable Long id, @RequestParam(required = false) List<Long> ordem,
                            @RequestHeader(value = HTMX, required = false) String htmx, Model model) {
        treinoService.reordenar(id, ordem);
        return htmx != null ? respostaLista(model, id) : "redirect:" + caminho(id);
    }

    @PostMapping("/treinos/{id}/exercicios/{treinoExercicioId}/remover")
    public String removerExercicio(@PathVariable Long id, @PathVariable Long treinoExercicioId,
                                   @RequestHeader(value = HTMX, required = false) String htmx, Model model) {
        treinoService.removerExercicio(id, treinoExercicioId);
        return htmx != null ? respostaLista(model, id) : "redirect:" + caminho(id);
    }

    @PostMapping("/treinos/{id}/exercicios/{treinoExercicioId}/series")
    public String adicionarSerie(@PathVariable Long id, @PathVariable Long treinoExercicioId,
                                 @RequestHeader(value = HTMX, required = false) String htmx, Model model) {
        treinoService.adicionarSerie(id, treinoExercicioId);
        return htmx != null ? respostaExercicio(model, new LocalDaSerie(id, treinoExercicioId)) : noExercicio(id, treinoExercicioId);
    }

    @PostMapping("/series/{id}")
    public String salvarSerie(@PathVariable Long id,
                              @Valid @ModelAttribute("serieEnviada") SerieRequest request, BindingResult resultado,
                              @RequestHeader(value = HTMX, required = false) String htmx,
                              Model model, Locale locale) {
        treinoService.completar(id, request);
        treinoService.validarSerie(id, request, resultado);
        if (resultado.hasErrors()) {
            model.addAttribute("erroSerieId", id);
            model.addAttribute("errosSerie", resultado.getAllErrors().stream()
                    .map(erro -> mensagens.getMessage(erro, locale))
                    .distinct()
                    .toList());
            model.addAttribute("camposComErro", resultado.getFieldErrors().stream().map(FieldError::getField).toList());
            LocalDaSerie local = treinoService.local(id);
            return htmx != null ? respostaSerie(model, local, id) : pagina(model, local.treinoId());
        }
        LocalDaSerie local = treinoService.salvarSerie(id, request);
        return htmx != null ? respostaSerie(model, local, id) : noExercicio(local.treinoId(), local.treinoExercicioId());
    }

    @PostMapping("/series/{id}/desfazer")
    public String desfazerSerie(@PathVariable Long id, @RequestHeader(value = HTMX, required = false) String htmx,
                                Model model) {
        LocalDaSerie local = treinoService.desfazerSerie(id);
        return htmx != null ? respostaSerie(model, local, id) : noExercicio(local.treinoId(), local.treinoExercicioId());
    }

    @PostMapping("/series/{id}/remover")
    public String removerSerie(@PathVariable Long id, @RequestHeader(value = HTMX, required = false) String htmx,
                               Model model) {
        LocalDaSerie local = treinoService.removerSerie(id);
        return htmx != null ? respostaExercicio(model, local) : noExercicio(local.treinoId(), local.treinoExercicioId());
    }

    @PostMapping("/treinos/{id}/descartar")
    public String descartar(@PathVariable Long id) {
        treinoService.descartar(id);
        return "redirect:/";
    }

    private String pagina(Model model, Long id) {
        TreinoResponse treino = treinoService.detalhe(id);
        model.addAttribute("treino", treino);
        if (treino.emEdicao() && !model.containsAttribute("form")) {
            model.addAttribute("form", treinoService.formulario(id));
        }
        if (treino.emEdicao() && !model.containsAttribute("edicao")) {
            model.addAttribute("edicao", treinoService.edicao(id));
        }
        model.addAttribute("hoje", LocalDate.now(ResumoTreinoResponse.FUSO));
        return "treinos/andamento";
    }

    private String respostaHorario(Model model, Long treinoId) {
        model.addAttribute("treino", treinoService.detalhe(treinoId));
        model.addAttribute("hoje", LocalDate.now(ResumoTreinoResponse.FUSO));
        return "treinos/andamento :: horario";
    }

    private String paginaResumo(Model model, Long id) {
        model.addAttribute("resumo", treinoService.resumo(id));
        model.addAttribute("emEdicao", treinoService.finalizado(id));
        model.addAttribute("hoje", LocalDate.now(ResumoTreinoResponse.FUSO));
        return "treinos/finalizar";
    }

    private String caminho(Long treinoId) {
        return treinoService.finalizado(treinoId) ? "/treinos/" + treinoId + "/editar" : "/treinos/" + treinoId;
    }

    private String respostaSerie(Model model, LocalDaSerie local, Long serieId) {
        ExercicioDoTreino exercicio = noModelo(model, local);
        model.addAttribute("serie", exercicio.series().stream()
                .filter(serie -> serie.id().equals(serieId))
                .findFirst()
                .orElseThrow());
        return "treinos/andamento :: resposta-serie";
    }

    private void escolha(Model model, Long id, String q, GrupoMuscular grupo) {
        String busca = q == null ? "" : q.strip();
        model.addAttribute("base", "/treinos/" + id);
        model.addAttribute("saida", caminho(id));
        model.addAttribute("jaAdicionados", treinoService.idsDosExercicios(id));
        model.addAttribute("jaAdicionadoTexto", "Já está no treino");
        model.addAttribute("q", busca);
        model.addAttribute("grupo", grupo);
        model.addAttribute("grupos", exercicioService.gruposEmUso());
        model.addAttribute("exercicios", exercicioService.buscar(busca, grupo));
    }

    private String respostaLista(Model model, Long treinoId) {
        model.addAttribute("treino", treinoService.detalhe(treinoId));
        return "treinos/andamento :: resposta-lista";
    }

    private String respostaExercicio(Model model, LocalDaSerie local) {
        ExercicioDoTreino exercicio = noModelo(model, local);
        List<ExercicioDoTreino> exercicios = ((TreinoResponse) model.getAttribute("treino")).exercicios();
        model.addAttribute("primeiro", exercicios.getFirst().equals(exercicio));
        model.addAttribute("ultimo", exercicios.getLast().equals(exercicio));
        return "treinos/andamento :: resposta-exercicio";
    }

    private ExercicioDoTreino noModelo(Model model, LocalDaSerie local) {
        TreinoResponse treino = treinoService.detalhe(local.treinoId());
        model.addAttribute("treino", treino);
        ExercicioDoTreino exercicio = treino.exercicios().stream()
                .filter(item -> item.id().equals(local.treinoExercicioId()))
                .findFirst()
                .orElseThrow();
        model.addAttribute("exercicio", exercicio);
        return exercicio;
    }

    private String noExercicio(Long treinoId, Long treinoExercicioId) {
        return "redirect:" + caminho(treinoId) + "#exercicio-" + treinoExercicioId;
    }
}
