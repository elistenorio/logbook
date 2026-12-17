package io.github.elistenorio.logbook.controller;

import java.time.LocalDate;
import java.time.YearMonth;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import io.github.elistenorio.logbook.dto.PerfilResponse;
import io.github.elistenorio.logbook.service.MedidaService;
import io.github.elistenorio.logbook.service.TreinoService;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class PerfilController {

    private final MedidaService medidaService;
    private final TreinoService treinoService;

    @GetMapping("/perfil")
    public String pagina(Model model) {
        LocalDate hoje = medidaService.hoje();
        model.addAttribute("perfil", PerfilResponse.de(hoje, treinoService.doMes(YearMonth.from(hoje)),
                medidaService.pagina(null, null)));
        return "perfil/pagina";
    }
}
