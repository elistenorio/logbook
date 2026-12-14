package io.github.elistenorio.logbook.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class FinalizarRequest {

    @NotNull(message = "Informe a data.")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate data;

    @NotNull(message = "Informe o início.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime inicio;

    @NotNull(message = "Informe o fim.")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime fim;

    @Size(max = 2000, message = "Use até 2.000 caracteres.")
    private String notas;

    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    public String dataCurta() {
        return data == null ? "" : ResumoTreinoResponse.dataCurta(data.atStartOfDay(ResumoTreinoResponse.FUSO));
    }

    public String horario() {
        return inicio == null || fim == null ? "" : inicio.format(HORA) + " – " + fim.format(HORA);
    }
}
