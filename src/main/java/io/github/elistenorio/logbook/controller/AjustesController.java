package io.github.elistenorio.logbook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.elistenorio.logbook.dto.AjustesRequest;
import io.github.elistenorio.logbook.service.AjustesService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class AjustesController {

    private final AjustesService ajustesService;

    private static final String DE_SERIES = "series";

    @GetMapping("/ajustes")
    public String formulario(@RequestParam(required = false) String de, Model model) {
        model.addAttribute("form", ajustesService.formulario());
        return pagina(model, de, DE_SERIES.equals(de));
    }

    @PostMapping("/ajustes")
    public String salvar(@ModelAttribute("form") AjustesRequest request, BindingResult resultado,
                         @RequestParam(required = false) String de, Model model) {
        ajustesService.validar(request, resultado);
        if (resultado.hasErrors()) {
            return pagina(model, de, ajustesService.temErroNasMetas(resultado));
        }
        ajustesService.salvar(request);
        return "redirect:" + volta(de);
    }

    private String pagina(Model model, String de, boolean metasAbertas) {
        model.addAttribute("equipamentos", ajustesService.equipamentos());
        model.addAttribute("grupos", ajustesService.grupos());
        model.addAttribute("metasAbertas", metasAbertas);
        model.addAttribute("de", DE_SERIES.equals(de) ? DE_SERIES : null);
        model.addAttribute("volta", volta(de));
        return "ajustes/formulario";
    }

    private static String volta(String de) {
        return DE_SERIES.equals(de) ? "/rotinas/series" : "/perfil";
    }
}
