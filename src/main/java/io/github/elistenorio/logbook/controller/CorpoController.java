package io.github.elistenorio.logbook.controller;

import java.time.LocalDate;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import io.github.elistenorio.logbook.dto.MedidasRequest;
import io.github.elistenorio.logbook.entity.enums.TipoMedida;
import io.github.elistenorio.logbook.service.MedidaService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class CorpoController {

    private final MedidaService medidaService;

    @GetMapping("/corpo")
    public String pagina(@RequestParam(required = false) String tipo,
                         @RequestParam(required = false) String periodo, Model model) {
        model.addAttribute("corpo", medidaService.pagina(tipo, periodo));
        model.addAttribute("periodo", periodo);
        return "corpo/pagina";
    }

    @GetMapping("/corpo/registrar")
    public String registrar(Model model) {
        MedidasRequest form = medidaService.novo();
        model.addAttribute("form", form);
        return formulario(model, null, form.temMedidaEmCm());
    }

    @PostMapping("/corpo/medidas")
    public String criar(@Valid @ModelAttribute("form") MedidasRequest request, BindingResult resultado, Model model) {
        medidaService.validar(request, resultado);
        if (resultado.hasErrors()) {
            return formulario(model, null, request.temMedidaEmCm() || medidaService.temErroEmCm(resultado));
        }
        medidaService.registrar(request);
        return "redirect:/corpo";
    }

    @GetMapping("/corpo/dias/{data}")
    public String editar(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data, Model model) {
        MedidasRequest form = medidaService.dia(data);
        model.addAttribute("form", form);
        return formulario(model, data, form.temMedidaEmCm());
    }

    @PostMapping("/corpo/dias/{data}")
    public String atualizar(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
                            @Valid @ModelAttribute("form") MedidasRequest request, BindingResult resultado,
                            Model model) {
        medidaService.dia(data);
        medidaService.validar(request, resultado);
        if (resultado.hasErrors()) {
            return formulario(model, data, request.temMedidaEmCm() || medidaService.temErroEmCm(resultado));
        }
        medidaService.salvarDia(data, request);
        return "redirect:/corpo";
    }

    @PostMapping("/corpo/dias/{data}/excluir")
    public String excluir(@PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data) {
        medidaService.excluirDia(data);
        return "redirect:/corpo";
    }

    private String formulario(Model model, LocalDate dataOriginal, boolean abrirCm) {
        model.addAttribute("dataOriginal", dataOriginal);
        model.addAttribute("abrirCm", abrirCm);
        model.addAttribute("hoje", medidaService.hoje());
        model.addAttribute("principais", TipoMedida.foraDeCm());
        model.addAttribute("emCm", TipoMedida.emCm());
        return "corpo/formulario";
    }
}
