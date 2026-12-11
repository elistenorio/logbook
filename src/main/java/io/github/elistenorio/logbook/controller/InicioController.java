package io.github.elistenorio.logbook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import io.github.elistenorio.logbook.service.InicioService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class InicioController {

    private final InicioService inicioService;

    @GetMapping("/")
    public String inicio(Model model) {
        model.addAttribute("inicio", inicioService.inicio());
        return "inicio/inicio";
    }
}
