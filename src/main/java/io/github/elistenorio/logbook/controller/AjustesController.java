package io.github.elistenorio.logbook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import io.github.elistenorio.logbook.dto.AjustesRequest;
import io.github.elistenorio.logbook.service.AjustesService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AjustesController {

    private final AjustesService ajustesService;

    @GetMapping("/ajustes")
    public String formulario(Model model) {
        model.addAttribute("form", ajustesService.formulario());
        return pagina(model);
    }

    @PostMapping("/ajustes")
    public String salvar(@ModelAttribute("form") AjustesRequest request, BindingResult resultado, Model model) {
        ajustesService.validar(request, resultado);
        if (resultado.hasErrors()) {
            return pagina(model);
        }
        ajustesService.salvar(request);
        return "redirect:/";
    }

    private String pagina(Model model) {
        model.addAttribute("equipamentos", ajustesService.equipamentos());
        return "ajustes/formulario";
    }
}
