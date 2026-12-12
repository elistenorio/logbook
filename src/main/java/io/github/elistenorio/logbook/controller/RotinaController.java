package io.github.elistenorio.logbook.controller;

import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.util.UriComponentsBuilder;

import io.github.elistenorio.logbook.dto.RotinaRequest;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import io.github.elistenorio.logbook.service.ExercicioService;
import io.github.elistenorio.logbook.service.RotinaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class RotinaController {

    private final RotinaService rotinaService;
    private final ExercicioService exercicioService;

    @GetMapping("/rotinas")
    public String lista(Model model) {
        model.addAttribute("rotinas", rotinaService.listar());
        return "rotinas/lista";
    }

    @GetMapping("/rotinas/series")
    public String series(Model model) {
        model.addAttribute("series", rotinaService.seriesPorSemana());
        return "rotinas/series";
    }

    @PostMapping("/rotinas")
    public String criar() {
        return "redirect:/rotinas/" + rotinaService.criar();
    }

    @GetMapping("/rotinas/{id}")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", rotinaService.formulario(id));
        return editor(model, id);
    }

    @PostMapping("/rotinas/{id}")
    public String salvar(@PathVariable Long id,
                         @Valid @ModelAttribute("form") RotinaRequest request, BindingResult resultado,
                         @RequestParam(required = false) String acao, Model model) {
        rotinaService.validar(request, id, resultado);
        if (resultado.hasErrors()) {
            return editor(model, id);
        }
        rotinaService.salvar(id, request);
        return "adicionar".equals(acao) ? "redirect:/rotinas/" + id + "/adicionar" : "redirect:/rotinas/" + id;
    }

    @GetMapping("/rotinas/{id}/adicionar")
    public String adicionar(@PathVariable Long id,
                            @RequestParam(required = false) String q,
                            @RequestParam(required = false) GrupoMuscular grupo,
                            Model model) {
        String busca = q == null ? "" : q.strip();
        model.addAttribute("base", "/rotinas/" + id);
        model.addAttribute("jaAdicionados", rotinaService.idsDosExercicios(id));
        model.addAttribute("jaAdicionadoTexto", "Já está na rotina");
        model.addAttribute("q", busca);
        model.addAttribute("grupo", grupo);
        model.addAttribute("grupos", exercicioService.gruposEmUso());
        model.addAttribute("exercicios", exercicioService.buscar(busca, grupo));
        return "escolher-exercicio";
    }

    @PostMapping("/rotinas/{id}/exercicios")
    public String adicionarExercicio(@PathVariable Long id, @RequestParam Long exercicioId,
                                     @RequestParam(required = false) String q,
                                     @RequestParam(required = false) GrupoMuscular grupo) {
        rotinaService.adicionarExercicio(id, exercicioId);
        String volta = UriComponentsBuilder.fromPath("/rotinas/{id}/adicionar")
                .queryParamIfPresent("q", Optional.ofNullable(q).filter(texto -> !texto.isBlank()))
                .queryParamIfPresent("grupo", Optional.ofNullable(grupo))
                .fragment("exercicio-" + exercicioId)
                .encode()
                .buildAndExpand(id)
                .toUriString();
        return "redirect:" + volta;
    }

    @PostMapping("/rotinas/{id}/exercicios/{rotinaExercicioId}/mover")
    public String mover(@PathVariable Long id, @PathVariable Long rotinaExercicioId, @RequestParam String direcao,
                        @Valid @ModelAttribute("form") RotinaRequest request, BindingResult resultado,
                        Model model) {
        rotinaService.validar(request, id, resultado);
        if (resultado.hasErrors()) {
            return editor(model, id);
        }
        rotinaService.mover(id, rotinaExercicioId, "cima".equals(direcao), request);
        return "redirect:/rotinas/" + id;
    }

    @PostMapping("/rotinas/{id}/exercicios/{rotinaExercicioId}/remover")
    public String remover(@PathVariable Long id, @PathVariable Long rotinaExercicioId,
                          @Valid @ModelAttribute("form") RotinaRequest request, BindingResult resultado,
                          Model model) {
        rotinaService.validar(request, id, resultado);
        if (resultado.hasErrors()) {
            return editor(model, id);
        }
        rotinaService.remover(id, rotinaExercicioId, request);
        return "redirect:/rotinas/" + id;
    }

    @PostMapping("/rotinas/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        rotinaService.excluir(id);
        return "redirect:/rotinas";
    }

    private String editor(Model model, Long id) {
        model.addAttribute("rotinaId", id);
        model.addAttribute("exerciciosDaRotina", rotinaService.exercicios(id));
        return "rotinas/editor";
    }
}
