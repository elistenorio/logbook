package io.github.elistenorio.logbook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.elistenorio.logbook.entity.enums.GrupoMuscular;
import io.github.elistenorio.logbook.service.ExercicioService;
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
}
