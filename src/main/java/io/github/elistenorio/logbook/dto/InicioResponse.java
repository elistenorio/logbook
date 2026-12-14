package io.github.elistenorio.logbook.dto;

import java.util.List;

public record InicioResponse(String hoje, EmAndamento emAndamento, List<RotinaResponse> rotinas, boolean temRotinas) {

    public record EmAndamento(Long id, String nome, String tempo, Long rotinaId) {
    }
}
