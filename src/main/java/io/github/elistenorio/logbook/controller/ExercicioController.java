package io.github.elistenorio.logbook.controller;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.elistenorio.logbook.dto.ExercicioRequest;
import io.github.elistenorio.logbook.entity.enums.Equipamento;
import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import io.github.elistenorio.logbook.entity.enums.TipoExercicio;
import io.github.elistenorio.logbook.service.ExercicioService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ExercicioController {

    private final ExercicioService exercicioService;

    @GetMapping("/exercicios")
    public String lista(@RequestParam(required = false) String q,
                        @RequestParam(required = false) GrupoMuscular grupo,
                        Model model) {
        String busca = q == null ? "" : q.strip();
        model.addAttribute("q", busca);
        model.addAttribute("grupo", grupo);
        model.addAttribute("grupos", exercicioService.gruposEmUso());
        model.addAttribute("exercicios", exercicioService.buscar(busca, grupo));
        return "exercicios/lista";
    }

    @GetMapping("/exercicios/novo")
    public String novo(@RequestParam(required = false) String nome,
                       @RequestParam(required = false) String volta, Model model) {
        model.addAttribute("form", ExercicioRequest.novo(nome));
        model.addAttribute("volta", voltaSegura(volta));
        return formulario(model, null);
    }

    @PostMapping("/exercicios")
    public String criar(@Valid @ModelAttribute("form") ExercicioRequest request, BindingResult resultado,
                        @RequestParam(required = false) String volta, Model model) {
        String destino = voltaSegura(volta);
        exercicioService.validar(request, null, resultado);
        if (resultado.hasErrors()) {
            model.addAttribute("volta", destino);
            return formulario(model, null);
        }
        exercicioService.criar(request);
        return "redirect:" + (destino == null ? "/exercicios" : destino);
    }

    @GetMapping("/exercicios/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", exercicioService.formulario(id));
        return formulario(model, id);
    }

    @PostMapping("/exercicios/{id}")
    public String atualizar(@PathVariable Long id,
                            @Valid @ModelAttribute("form") ExercicioRequest request, BindingResult resultado,
                            Model model) {
        exercicioService.validar(request, id, resultado);
        if (resultado.hasErrors()) {
            return formulario(model, id);
        }
        exercicioService.atualizar(id, request);
        return "redirect:/exercicios";
    }

    @PostMapping("/exercicios/{id}/excluir")
    public String excluir(@PathVariable Long id) {
        exercicioService.excluir(id);
        return "redirect:/exercicios";
    }

    private String formulario(Model model, Long id) {
        model.addAttribute("exercicioId", id);
        model.addAttribute("grupos", List.of(GrupoMuscular.values()));
        model.addAttribute("equipamentos", List.of(Equipamento.values()));
        model.addAttribute("tipos", List.of(TipoExercicio.values()));
        return "exercicios/formulario";
    }

    private static String voltaSegura(String volta) {
        boolean segura = volta != null && volta.startsWith("/") && !volta.startsWith("//")
                && !volta.contains("\\") && volta.chars().noneMatch(Character::isISOControl);
        return segura ? volta : null;
    }
}
