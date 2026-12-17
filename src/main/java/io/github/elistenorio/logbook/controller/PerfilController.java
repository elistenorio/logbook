package io.github.elistenorio.logbook.controller;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import io.github.elistenorio.logbook.dto.PerfilResponse;
import io.github.elistenorio.logbook.service.MedidaService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PerfilController {

    private final MedidaService medidaService;

    @GetMapping("/perfil")
    public String pagina(Model model) {
        model.addAttribute("perfil", PerfilResponse.de(medidaService.pagina(null, null)));
        return "perfil/pagina";
    }
}
